package de.tum.cit.fop.mazeserver;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.tum.cit.fop.network.*;




public class Main {

    private final Map<String,User> users = new HashMap<>(); // ID -> User

    private ScoreContainer rootContainer;

    private static final Pattern emailPattern = Pattern.compile("^[a-z]{2}\\d{2}[a-z]{3}@((my)?tum.de)$");
    private static final Pattern tumIdentifierPattern = Pattern.compile("^[a-z]{2}\\d{2}[a-z]{3}$");
    private static final String secretKey = "Test123";
    private static final String usersPath = "users.bin";
    private static final String scoresPath = "scores.bin";

    private Date lastSave;
    private static final int saveIntervalSec = 60;
    private boolean modified = false;

    private ServerSocket serverSocket;

    private Thread thread;

    private boolean running = true;

    public User findUserWithMail(String mail) {
        for (User u :users.values()) {
            if (u.getEmail().equals(mail)) {
                return u;
            }
        }
        return null;
    }

    public User findUserWithName(String name) {
        for (User u :users.values()) {
            if (u.getUserName().equals(name)) {
                return u;
            }
        }
        return null;
    }

    public User findUserWithIdent(String ident) {
        for (User u: users.values()) {
            if (u.getEmail().substring(0,7).equals(ident)) {
                return u;
            }
        }
        return null;
    }


    private void handleSocket(Socket clientSocket) throws IOException {
        try {
            ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
            System.out.println("Created output stream");
            ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
            System.out.println("Created input stream");

            byte[] correctArr = secretKey.getBytes(StandardCharsets.UTF_8);
            byte[] arr = new byte[correctArr.length];
            int length = in.read(arr);

            if (length != correctArr.length || Arrays.compare(arr,correctArr)!=0) {
                System.err.println("Invalid secret key");
                clientSocket.close();
                return;
            }

            Object o = in.readObject();
            System.out.println("Received object: "+o);
            if (o instanceof LoginPackage login) {
                String enteredText = login.getEmailText();
                Matcher emailMatcher = emailPattern.matcher(enteredText);
                Matcher tumIdentMatcher = tumIdentifierPattern.matcher(enteredText);
                User user;
                if (emailMatcher.matches()) {
                    System.out.println("Matches mail pattern");
                    user = findUserWithMail(enteredText);
                } else if (tumIdentMatcher.matches()) {
                    System.out.println("Matches tum ident pattern");
                    user = findUserWithIdent(enteredText);
                } else {
                    user = findUserWithName(enteredText);
                    System.out.println("Trying to find by name: "+enteredText+" User: "+user);
                }
                LoginResponsePackage.LoginState lState;
                boolean login_ok = false;
                if (user != null) {
                    login_ok = user.passwordCorrect(login.getPassword());
                    lState = login_ok ? LoginResponsePackage.LoginState.SUCCESS : LoginResponsePackage.LoginState.INVALID_PASSWORD;
                } else {
                    lState = LoginResponsePackage.LoginState.UNKNOWN_USER;
                }
                LoginResponsePackage response = new LoginResponsePackage();
                response.setUid(user == null ? null : user.getId());
                response.setState(lState);
                if (login_ok) response.setToken(user.getToken());
                System.out.println("ResponsePackage:"+response);
                out.writeObject(response);
                out.flush();

            } else if (o instanceof AuthenticatedPackage authP) {
                User u = users.get(authP.getUid());
                boolean userExists = u!=null;
                boolean correctToken = userExists && u.getToken().equals(authP.getToken());
                if (authP instanceof TokenTestPackage testP) {
                    TokenTestResponsePackage response = new TokenTestResponsePackage();
                    response.valid = correctToken;
                    out.writeObject(response);
                    out.flush();
                } else if (!correctToken) {
                    TokenTestResponsePackage response = new TokenTestResponsePackage();
                    response.valid = false;
                    out.writeObject(response);
                    out.flush();
                } else if (authP instanceof ScorePackage sP) {
                    ScoreEntry entry = sP.getScore();
                    entry.playerName = u.getUserName();
                    ScoreRankingPackage response = new ScoreRankingPackage();
                    response.rank = rootContainer.addEntry(entry)+1;
                    setModified();
                    out.writeObject(response);
                    out.flush();
                } else if (authP instanceof ScoreRequestPackage srP) {
                    int page = srP.page;
                    ScoreEntry[] retArr = new ScoreEntry[10];
                    rootContainer.getScorePage(page*10,10,retArr);
                    ScoreDeliveryPackage response = new ScoreDeliveryPackage();
                    response.scores = retArr;
                    out.writeObject(response);
                    out.flush();
                }
            }


        } catch (ClassNotFoundException e) {
            System.err.println("Encountered unknown class: "+e.getMessage());
        } finally {
            clientSocket.close();
        }
        System.out.println("Ended handling of socket!");
    }

    public void setModified() {
        modified = true;
        lastSave = new Date();
    }

    private final class SocketAccepter implements Runnable {

        @Override
        public void run() {
            loop();
            if (modified) {
                saveScores();
                saveUsers();
            }
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    public void loop() {
        try {
            serverSocket.setSoTimeout(1000);
        } catch (Exception e) {
            e.printStackTrace();
        }
        while (running) {
            Date currDate = new Date();
            if (currDate.toInstant().getEpochSecond() - lastSave.toInstant().getEpochSecond() > saveIntervalSec && modified) {
                saveUsers();
                saveScores();
                modified = false;
            }
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New socket opened! "+clientSocket);
                handleSocket(clientSocket);

            } catch (SocketTimeoutException ignored) {

            } catch (IOException e){
                System.out.println("IO exception!");
                e.printStackTrace();
            }
        }
    }

    public void saveScores() {
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(scoresPath));
            ScoreContainer cont = rootContainer;
            while(cont != null) {
                ScoreEntry[] arr = cont.getScores();
                for (int i = 0; i<cont.getLength(); i++) {
                    out.writeObject(arr[i]);
                }
                cont = cont.getNext();
            }
            out.flush();
            out.close();
        } catch (IOException e) {
            System.err.println("Could not save scores");
        }
    }

    public void loadScores() {
        ScoreEntry[] arr = new ScoreEntry[ScoreContainer.SIZE*2];
        ScoreContainer prevCont = null;
        int c = 0;
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(scoresPath));
            Object o;
            while ((o = in.readObject()) != null) {

                if (o instanceof ScoreEntry entry) {
                    arr[c++] = entry;
                    if (c > ScoreContainer.SIZE) {
                        ScoreContainer cont = new ScoreContainer(prevCont,arr,c);
                        if (prevCont == null) {
                            rootContainer = cont;
                        } else {
                            prevCont.setNext(cont);
                        }
                        prevCont = cont;
                        c = 0;
                        arr = new ScoreEntry[ScoreContainer.SIZE*2];
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load scores: "+e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Could not load scores (ClassNotFound): "+e);
        } finally {
            ScoreContainer cont = new ScoreContainer(prevCont,arr,c);
            if (prevCont == null) {
                rootContainer = cont;
            } else {
                if (c>0)
                    prevCont.setNext(cont);
            }
        }
    }

    public void saveUsers() {
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(usersPath));
            for (User u : users.values()) {
                out.writeObject(u);
            }
            out.flush();
            out.close();
        } catch (IOException e) {
            System.err.println("Could not save users: "+e);
        }
    }

    public void loadUsers() {
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(usersPath));
            Object o;
            while (( o = in.readObject()) != null) {

                if (o instanceof User u) {
                    String id = u.getId();
                    users.put(id,u);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load users: "+e.getMessage());
        } catch (ClassNotFoundException ignored) {

        }
    }

    public SocketAccepter getSocketAccepter() {
        return new SocketAccepter();
    }



    public static void main(String[] args) throws Exception {
        Main m = new Main();
        m.serverSocket = new ServerSocket(9090);
        m.loadUsers();
        m.loadScores();
        System.out.println("Loaded score count: "+m.rootContainer.getLength());
        m.lastSave = new Date();
        m.thread = new Thread(m.getSocketAccepter());
        m.thread.start();

        BufferedReader inReader = new BufferedReader(new InputStreamReader(System.in));

        while (!inReader.readLine().equals("stop")) {
            Thread.sleep(500);
        }
        m.running = false;
    }
}