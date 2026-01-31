package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import de.tum.cit.fop.maze.exceptions.NetworkConnectionError;
import de.tum.cit.fop.maze.exceptions.OldTaskException;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.network.*;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ConcurrentLinkedDeque;

public class NetworkHandler {

    private final String secretKey = "BBt95YhKE7YccE7jVzmDFHMFPwsHqGG6"; // ToDo: change!
    //private final String address = "localhost";
    private final String address = "193.187.255.188";
    private final int port = 9090;

    private final String tokenPath = "token.txt";

    private Socket socket;

    private ObjectOutputStream printer;
    private ObjectInputStream reader;

    private String token = null;
    private String uid = null;

    private boolean loggedIn = false;

    private boolean connectable = false;

    private boolean shouldVerify = false;

    private boolean shutDown = false;

    private final ConcurrentLinkedDeque<Task> scheduledTasks = new ConcurrentLinkedDeque<>();
    private final ConcurrentLinkedDeque<NetworkPackage> incomingPackages = new ConcurrentLinkedDeque<>();

    private final ConcurrentLinkedDeque<String> cancelledIds = new ConcurrentLinkedDeque<>();

    private final Map<String,NetworkRequest> requestMap = new HashMap<>();

    private final Thread networkThread;
    private final TaskHandler taskHandler = new TaskHandler();


    private class NetworkCallable implements Callable<NetworkPackage> {
        private final NetworkPackage sendPackage;
        public NetworkCallable(NetworkPackage s) {
            sendPackage = s;
        }
        @Override
        public NetworkPackage call() throws Exception {
            if (new Date().toInstant().getEpochSecond() - sendPackage.getDate().toInstant().getEpochSecond() > 20) {
                throw new OldTaskException();
            }
            if (startConnection()) {
                printer.writeObject(sendPackage);
                printer.flush();
                Object o = reader.readObject();
                if (o instanceof NetworkPackage p) return p;
                else throw new Exception();
            } else {
                throw new NetworkConnectionError();
            }
        }
    }

    public enum TaskType {
        LOGIN,
        AUTHENTICATED,
        USUAL
    }
    
    private static class Task extends FutureTask<NetworkPackage> {
        public TaskType taskType;
        public String id;
        public Task(Callable callable) {
            super(callable);
        }
    }

    private class TaskHandler implements Runnable {
        private final LinkedList<Task> holdTasks = new LinkedList<>();
        private final List<String> cancelIds = new LinkedList<>();
        @Override
        public void run() {
            while (!shutDown) {
                String str;
                while ((str=cancelledIds.poll())!=null) {
                    cancelIds.add(str);
                }
                if (!scheduledTasks.isEmpty()) {
                    Task task = scheduledTasks.poll();
                    cancelIds.forEach(s -> {
                        if (s.equals(task.id)) task.cancel(true);
                    });
                    if (!task.isCancelled()) {
                        if (task.taskType == TaskType.AUTHENTICATED && !loggedIn) {
                            holdTasks.add(task);
                        } else {
                            task.run();
                            if (task.isCancelled()) {
                                continue;
                            }
                            try {
                                NetworkPackage response = task.get();
                                incomingPackages.add(response);
                                connectable = true;
                                if (response instanceof LoginResponsePackage p && p.success()) {
                                    Task t;
                                    while ((t=holdTasks.poll())!=null) {
                                        scheduledTasks.add(t);
                                    }
                                }
                            } catch (ExecutionException e) {
                                if (e.getCause() instanceof NetworkConnectionError) {
                                    connectable = false;
                                } else if (e.getCause() instanceof OldTaskException) {
                                    Gdx.app.debug("Network",e.getMessage());
                                }else {
                                    Gdx.app.error("Network","Encountered error: "+e);
                                }
                            } catch (InterruptedException interrupt) {
                                Gdx.app.error("Network","Task was interrupted: "+interrupt);
                            }
                        }
                    }
                } else {
                    cancelIds.clear();
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ignored){}
                }
            }
        }
    }


    public NetworkHandler() {
        networkThread = new Thread(taskHandler);
        networkThread.start();
        loadToken();
        testToken();
    }


    public String sendPackage(NetworkPackage pack, TaskType type) {
        NetworkCallable nC = new NetworkCallable(pack);
        Task task = new Task(nC);
        task.id = pack.getId().toString();
        task.taskType = type;
        scheduledTasks.add(task);
        NetworkRequest request = pack instanceof ScoreRequestPackage? new LeaderboardRequest(pack) : new NetworkRequest(pack);
        String id = request.getId().toString();
        requestMap.put(id,request);
        networkThread.interrupt();
        return id;
    }

    public void checkResponses() {
        while (!incomingPackages.isEmpty()) {
            handleResponse(incomingPackages.poll());
        }
    }

    public void handleResponse(NetworkPackage pack) {
        Gdx.app.debug("Network","Handling response: "+pack);
        if (pack instanceof TokenTestResponsePackage tTRP) {
            loggedIn = tTRP.valid;
            if (!tTRP.valid) {
                token = null;
                uid = null;
            }
        } else if (pack instanceof RegisterResponsePackage rRP) {
            if (rRP.getState() == RegisterResponsePackage.RegisterState.SUCCESS || rRP.getState() == RegisterResponsePackage.RegisterState.AUTOMATIC_DISABLED) {
                shouldVerify = true;
            }
            NetworkRequest request = requestMap.get(rRP.getId().toString());
            if (request == null) return;
            request.setErrMessage(switch (rRP.getState()) {
                case SUCCESS -> "Please check your mails for the verification code!";
                case AUTOMATIC_DISABLED -> "Automatic registration is disabled! Write a mail to go35sen@tum.de";
                case INVALID_MAIL -> "Your mail address was considered invalid!";
                case INVALID_PASSWORD -> "Your password must at least have a length of 6 characters";
                case INVALID_USERNAME -> "Your username contains invalid characters! (Only letters, digits or underscore and within 3 to 24 long)";
                case TAKEN_USERNAME -> "Your username is already taken ... sorry";
                case ALREADY_REGISTERED -> "You are already registered. Just login!";
            });
            request.setDone(true);
        } else if (pack instanceof LoginResponsePackage lRP) {
            NetworkRequest request = requestMap.get(lRP.getId().toString());
            if (request == null) return;
            request.setErrMessage(handleLoginResponse(lRP));
            request.setDone(true);
        } else if (pack instanceof ScoreRankingPackage sRP) {
            FieldManager.game.setLastScoreRank(sRP.rank);
        } else if (pack instanceof ScoreDeliveryPackage sDP) {
            NetworkRequest request = requestMap.get(sDP.getId().toString());
            if (request == null) return;
            if (request instanceof LeaderboardRequest lR) {
                lR.setScores(sDP.scores);
                lR.setErrMessage("Success");
                lR.setDone(true);
            } else {
                Gdx.app.error("Network","Could not insert leaderboard scores into a usual NetworkRequest!");
            }
        }
    }

    public void saveToken() {
        if (token != null && !token.isBlank()) {
            Gdx.app.debug("Network","Saving token!");
            FileHandle file = Gdx.files.local(tokenPath);
            file.writeString(token+"\n"+uid,false);


        }
    }
    public void loadToken() {
        FileHandle file = Gdx.files.local(tokenPath);
        if (file.exists()) {
            String[] lines = file.readString().split("\n");
            if (lines.length != 2) return;
            String token = lines[0];
            String uid = lines[1];
            if (token!=null && !token.isBlank() && uid!=null && !uid.isBlank()) {
                this.token = token;
                this.uid = uid;
            }
        }
    }

    public void testToken() {
        if (token != null && !token.isBlank()) {
            sendPackage(new TokenTestPackage(token,uid),TaskType.LOGIN);
        }
    }

    public boolean startConnection() {
        Gdx.app.debug("Network","Opening new socket");
        try {
            socket = new Socket(address,port);
            socket.setSoTimeout(1000);
            printer = new ObjectOutputStream(socket.getOutputStream());
            printer.write(secretKey.getBytes(StandardCharsets.UTF_8));
            reader = new ObjectInputStream(socket.getInputStream());
            connectable = true;
        } catch (Exception e) {
            Gdx.app.error("Network","Could not start connection!");
            connectable = false;
            return false;
        }
        return true;
    }

    public String register(RegisterPackage rPack) {
        return sendPackage(rPack,TaskType.LOGIN);
    }

    public String login(LoginPackage lPack) {
        return sendPackage(lPack,TaskType.LOGIN);
    }

    public void scheduleScoreSubmission(ScoreEntry entry) {
        try {
            submitScore(entry);
        } catch (IOException ignored) {

        }
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
    public boolean isConnectable() {
        return connectable;
    }

    public void submitScore(ScoreEntry entry) throws IOException {
        if (token != null && uid != null) {
            sendPackage(new ScorePackage(token,uid,entry),TaskType.AUTHENTICATED);
        }
    }

    public String getOnlineScorePage(int page) {
        if (token!=null && uid != null) {
            ScoreRequestPackage p = new ScoreRequestPackage(token,uid);
            p.page = page;
            return sendPackage(p,TaskType.AUTHENTICATED);
        }
        return null;
    }
    public boolean shouldVerify() {
        return shouldVerify;
    }

    public String handleLoginResponse(LoginResponsePackage p) {
        token = p.getToken();
        uid = p.getUid();
        if (p.success()) {
            Gdx.app.debug("Network","Login successful!");
            saveToken();
            loggedIn = true;
        }
        socket = null;
        return switch(p.getState()) {
            case SUCCESS -> "Success!";
            case UNKNOWN_USER -> "Unknown user!";
            case INVALID_PASSWORD -> "Invalid password!";
        };
    }

    public String activateWithCode(String code) {
        ActivationPackage aP = new ActivationPackage();
        aP.setActivationCode(code);
        return sendPackage(aP,TaskType.LOGIN);
    }

    public NetworkRequest getRequest(String id) {
        NetworkRequest request = requestMap.get(id);
        if (request != null) request.networkError = !connectable;
        return request;
    }
    public void cancelRequest(String id) {
        cancelledIds.add(id);
        requestMap.remove(id);
    }
    public void stop() {
        shutDown = true;
        networkThread.interrupt();
    }
}
