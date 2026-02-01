package de.tum.cit.fop.mazeserver;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.tum.cit.fop.network.*;

/**
 * Leaderboardserver
 */
public class Main {

    private final Map<String,User> users = new HashMap<>();
    private final Map<String,User> newPendingUsers = new HashMap<>();

    private ScoreContainer rootContainer;

    private static final Pattern emailPattern = Pattern.compile("^[a-z]{2}\\d{2}[a-z]{3}@((my)?tum.de)$");
    private static final Pattern tumIdentifierPattern = Pattern.compile("^[a-z]{2}\\d{2}[a-z]{3}$");
    private static final Pattern usernamePattern = Pattern.compile("^[a-zA-Z0-9_]{3,24}$");
    private static final String secretKey = "BBt95YhKE7YccE7jVzmDFHMFPwsHqGG6";
    private static final String usersPath = "users.csv";
    private static final String scoresPath = "scores.bin";
    private static final String validationOutput = "codes.txt";
    private static final String whitelist = "whitelist.txt";
    private static final Random rng = new Random();

    private final boolean automaticEmailRegistering = false;

    private Date lastSave;
    private static final int saveIntervalSec = 60;
    private boolean modified = false;

    private ServerSocket serverSocket;

    private Thread thread;

    private boolean running = true;

    private final Queue<String> validationQueue = new LinkedList<>();


    /**
     * Search in registered users for a mail address
     * @param email: Address to look for
     * @return The user with this email address if found
     */
    public User findUserWithMail(String email) {
        String mail = whiteListed(email) ? email : makeEmailEqual(email);
        for (User u :users.values()) {
            if (u.getEmail().equals(mail)) {
                return u;
            }
        }
        return null;
    }
    /**
     * Search in currently registering users for a mail address
     * @param email: Address to look for
     * @return The user with this email address if found
     */
    public User findMailInPendingUsers(String email) {
        String mail = makeEmailEqual(email);
        for (User u :newPendingUsers.values()) {
            if (u.getEmail().equals(mail)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Search in registered users for a username
     * @param name: Name to look for
     * @return The user with this name if found
     */
    public User findUserWithName(String name) {
        for (User u :users.values()) {
            if (u.getUserName().equals(name)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Search in registered users for a tum-identifier
     * @param ident: TUM id to look for
     * @return The user with this TUM id if found
     */
    public User findUserWithIdent(String ident) {
        for (User u: users.values()) {
            if (u.getEmail().substring(0,7).equals(ident)) {
                return u;
            }
        }
        return null;
    }

    public boolean whiteListed(String s) {
        try {
            String[] fileString = Files.readString(Paths.get(whitelist),StandardCharsets.UTF_8).split("\n");
            for (String str : fileString) {
                if (str.equals(s)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    public String makeEmailEqual(String email) {
        return email.substring(0,7)+"@tum.de";
    }


    /**
     * Called for an incoming connection, deciding how to proceed depending on package type and send date.
     * @param clientSocket: The socket over which the communication happens
     * @throws IOException if some network error happens
     */
    private void handleSocket(Socket clientSocket) throws IOException {
        try {
            ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());

            byte[] correctArr = secretKey.getBytes(StandardCharsets.UTF_8);
            byte[] arr = new byte[correctArr.length];
            int length = in.read(arr);

            if (length != correctArr.length || Arrays.compare(arr,correctArr)!=0) {
                System.err.println("Invalid secret key!!!");
                clientSocket.close();
                return;
            }

            Object o = in.readObject();
            if (o instanceof LoginPackage login) {
                if (o instanceof RegisterPackage register) {
                    String email = register.getEmailText();
                    boolean isWhiteListed = whiteListed(email);
                    Matcher emailMatcher = emailPattern.matcher(email);
                    RegisterResponsePackage response = new RegisterResponsePackage(register.getId());
                    if (!emailMatcher.matches() && !isWhiteListed) {
                        response.setState(RegisterResponsePackage.RegisterState.INVALID_MAIL);
                    } else if (findUserWithMail(email) != null || findMailInPendingUsers(email) != null) {
                        response.setState(RegisterResponsePackage.RegisterState.ALREADY_REGISTERED);
                    } else if (register.getPassword().length() < 6) {
                        response.setState(RegisterResponsePackage.RegisterState.INVALID_PASSWORD);
                    } else if (!usernamePattern.matcher(register.getUsername()).matches()) {
                        response.setState(RegisterResponsePackage.RegisterState.INVALID_USERNAME);
                    } else if (findUserWithName(register.getUsername()) != null) {
                        response.setState(RegisterResponsePackage.RegisterState.TAKEN_USERNAME);
                    } else {
                        response.setState(automaticEmailRegistering ? RegisterResponsePackage.RegisterState.SUCCESS :
                                RegisterResponsePackage.RegisterState.AUTOMATIC_DISABLED);
                        try {
                            String mailToUse = email;
                            if (!isWhiteListed) {
                                mailToUse = makeEmailEqual(email);
                            }
                            User u = new User(mailToUse, User.hash(register.getPassword()), UUID.randomUUID().toString(), register.getUsername());
                            byte[] random = new byte[4];
                            rng.nextBytes(random);
                            u.setActivationCode(User.bytesToHex(random));
                            newPendingUsers.put(u.getActivationCode(), u);
                            if (automaticEmailRegistering) {
                                System.err.println("Automatic email registering is not implemented yet!");
                            }
                            validationQueue.add(ScoreEntry.dateFormatter.format(new Date()) +
                                    ": " + u.getEmail() + " - '" + u.getUserName() + "': " + u.getActivationCode());
                        } catch (NoSuchAlgorithmException ignored) {
                        }
                    }
                    out.writeObject(response);
                    out.flush();

                } else {
                    String enteredText = login.getEmailText();
                    Matcher emailMatcher = emailPattern.matcher(enteredText);
                    Matcher tumIdentMatcher = tumIdentifierPattern.matcher(enteredText);
                    User user;
                    if (emailMatcher.matches() || whiteListed(enteredText)) {
                        user = findUserWithMail(enteredText);
                    } else if (tumIdentMatcher.matches()) {
                        user = findUserWithIdent(enteredText);
                    } else {
                        user = findUserWithName(enteredText);
                    }
                    LoginResponsePackage.LoginState lState;
                    boolean login_ok = false;
                    if (user != null) {
                        login_ok = user.passwordCorrect(login.getPassword());
                        lState = login_ok ? LoginResponsePackage.LoginState.SUCCESS : LoginResponsePackage.LoginState.INVALID_PASSWORD;
                    } else {
                        lState = LoginResponsePackage.LoginState.UNKNOWN_USER;
                    }
                    LoginResponsePackage response = new LoginResponsePackage(login.getId());
                    response.setUid(user == null ? null : user.getId());
                    response.setState(lState);
                    if (login_ok) response.setToken(user.getToken());
                    out.writeObject(response);
                    out.flush();
                }
            } else if (o instanceof AuthenticatedPackage authP) {
                User u = users.get(authP.getUid());
                boolean userExists = u!=null;
                boolean correctToken = userExists && u.getToken().equals(authP.getToken());
                if (authP instanceof TokenTestPackage testP) {
                    TokenTestResponsePackage response = new TokenTestResponsePackage(authP.getId());
                    response.valid = correctToken;
                    out.writeObject(response);
                    out.flush();
                } else if (!correctToken) {
                    TokenTestResponsePackage response = new TokenTestResponsePackage(authP.getId());
                    response.valid = false;
                    out.writeObject(response);
                    out.flush();
                } else if (authP instanceof ScorePackage sP) {
                    ScoreEntry entry = sP.getScore();
                    entry.playerName = u.getUserName();
                    ScoreRankingPackage response = new ScoreRankingPackage(sP.getId());
                    response.rank = rootContainer.addEntry(entry)+1;
                    setModified();
                    out.writeObject(response);
                    out.flush();
                } else if (authP instanceof ScoreRequestPackage srP) {
                    int page = srP.page;
                    ScoreEntry[] retArr = new ScoreEntry[10];
                    rootContainer.getScorePage(page*10,10,retArr);
                    ScoreDeliveryPackage response = new ScoreDeliveryPackage(srP.getId());
                    response.scores = retArr;
                    out.writeObject(response);
                    out.flush();
                }
            } else if (o instanceof ActivationPackage activate) {
                User u = newPendingUsers.get(activate.getActivationCode());
                LoginResponsePackage response = new LoginResponsePackage(activate.getId());
                if (u == null) {
                    response.setState(LoginResponsePackage.LoginState.UNKNOWN_USER);
                } else {
                    response.setState(LoginResponsePackage.LoginState.SUCCESS);
                    response.setToken(u.getToken());
                    response.setUid(u.getId());
                    newPendingUsers.remove(activate.getActivationCode());
                    users.put(u.getId(),u);
                }
                out.writeObject(response);
                out.flush();
            }


        } catch (ClassNotFoundException e) {
            System.err.println("Encountered unknown class: "+e.getMessage());
        } finally {
            clientSocket.close();
        }
    }

    /**
     * Remember to save!
     */
    public void setModified() {
        modified = true;
        lastSave = new Date();
    }

    /**
     * Runnable, used for the second thread, who handles the connections
     */
    private final class SocketAccepter implements Runnable {

        @Override
        public void run() {
            loop();
            if (modified) {
                saveScores();
                saveUsers_csv();
            }
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Thread main loop
     */
    public void loop() {
        try {
            serverSocket.setSoTimeout(1000);
        } catch (Exception e) {
            e.printStackTrace();
        }
        while (running) {
            Date currDate = new Date();
            if (currDate.toInstant().getEpochSecond() - lastSave.toInstant().getEpochSecond() > saveIntervalSec && modified) {
                saveUsers_csv();
                saveScores();
                modified = false;
            }
            try {
                Socket clientSocket = serverSocket.accept();
                clientSocket.setSoTimeout(1000);
                System.out.println("New socket: "+clientSocket.getRemoteSocketAddress());
                handleSocket(clientSocket);

            } catch (SocketTimeoutException ignored) {
                if (!validationQueue.isEmpty()) {
                    try {
                        FileWriter fW = new FileWriter(validationOutput,true);
                        while (!validationQueue.isEmpty()) {
                            String line = validationQueue.poll();
                            fW.append(line+"\n");
                        }
                        fW.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            } catch (IOException e){
                System.out.println("IO exception!");
                e.printStackTrace();

            }
        }
    }

    /**
     * Save all scores to a file
     */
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

    /**
     * Try to load scores from the file
     */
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

    /**
     * Users are saved in a csv format to be human-readable
     */
    public void saveUsers_csv() {

        try {
            StringBuilder builder = new StringBuilder();
            for (User u: users.values()) {
                builder.append(u.getId()).append(",").append(u.getEmail()).append(",").append(u.getUserName()).append(",").append(u.getHash()).append("\n");
            }
            FileWriter fW = new FileWriter(usersPath);
            fW.write(builder.toString());
            fW.close();
        } catch (IOException e) {
            System.err.println("Could not save users: "+e);
        }
    }

    /**
     * Load users on startup
     */
    public void loadUsers_csv() {
        try {
            FileReader reader = new FileReader(usersPath);
            BufferedReader r2 = new BufferedReader(reader);
            String nextLine = r2.readLine();
            while (nextLine != null && !nextLine.isEmpty()) {
                String[] a = nextLine.split(",");
                if (a.length==4) {
                    User u = new User(a[1],a[3],a[0],a[2]);
                    users.put(u.getId(),u);
                }
                nextLine = r2.readLine();
            }

        } catch (IOException e) {
            System.err.println("Could not load users: "+e.getMessage());
        }
    }

    public SocketAccepter getSocketAccepter() {
        return new SocketAccepter();
    }

    /**
     * Start of server, can be stopped by typing "stop" to the input
     * @param args: Arguments are ignored
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {
        Main m = new Main();
        m.serverSocket = new ServerSocket(9090);
        m.loadUsers_csv();
        m.loadScores();
        System.out.println("Loaded score count: "+m.rootContainer.getLength());
        m.lastSave = new Date();
        m.thread = new Thread(m.getSocketAccepter());
        m.thread.start();


        BufferedReader inReader = new BufferedReader(new InputStreamReader(System.in));
        String input = inReader.readLine();
        while (input==null || !input.equals("stop")) {
            Thread.sleep(500);
            input = inReader.readLine();
        }
        m.running = false;
    }
}