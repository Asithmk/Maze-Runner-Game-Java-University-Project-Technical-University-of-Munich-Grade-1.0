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


/**
 * This class handles all network connections with the leaderboard server.
 * A second Thread is created to manage outgoing connections, which are requested by various parts of the game.
 * The thread will continuously work on the requests, but discards old ones.
 * Communication is done via TCP sockets. A new connection is established for every request.
 */
public class NetworkHandler {

    /**
     * Sent at the beginning of communication. The server will compare it to his own and discards the connection if not matching.
     */
    private final String secretKey = "BBt95YhKE7YccE7jVzmDFHMFPwsHqGG6";
    /**
     * Server address of a privately rented server in cologne.
     */
    private final String address = "193.187.255.188";
    /**
     * Port for connections on that server
     */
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


    /**
     * The lowest level of a network task, which is executed. Sends the already packed network package and returns the answer if there is any.
     * Throws errors if something goes wrong.
     */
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
        AUTHENTICATED
    }

    /**
     * A custom Task class to implement some more functionalities for convenient processing
     */
    private static class Task extends FutureTask<NetworkPackage> {
        public TaskType taskType;
        public String id;
        public Task(Callable callable) {
            super(callable);
        }
    }

    /**
     * Runnable which is run by the second thread. Keeps holdTasks in a separate list to hold back tasks until a login is accomplished.
     * Otherwise, it uses the various queues to communicate with the other thread
     */
    private class TaskHandler implements Runnable {
        private final LinkedList<Task> holdTasks = new LinkedList<>();
        private final List<String> cancelIds = new LinkedList<>();
        /**
         * The mainloop of the second thread.
         * Searches for new requests all the time and handles them.
         * Differentiates between AUTHENTICATED and LOGIN tasks. With the first needing a session token.
         */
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

    /**
     * Start the thread and try to load and test the session token.
     */
    public NetworkHandler() {
        networkThread = new Thread(taskHandler);
        networkThread.start();
        loadToken();
        testToken();
    }

    /**
     * General method to send a Network package. This will wrap it in a task and create a request, which can be followed up later.
     * @param pack The package to send
     * @param type Task type
     * @return The request id, which can be used to view the status of the request and eventually get the result
     */
    private String sendPackage(NetworkPackage pack, TaskType type) {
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

    /**
     * Checks for incomingPackages, which were received by the second thread and put into the queue
     */
    public void checkResponses() {
        while (!incomingPackages.isEmpty()) {
            handleResponse(incomingPackages.poll());
        }
    }

    /**
     * Differentiates between received packages, extracts the data and fills requests with it.
     * @param pack The new package from the server that needs to be handled
     */
    private void handleResponse(NetworkPackage pack) {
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

    /**
     * Saves the token and uid, which can be used on the next startup to login without having the user to do anything.
     */
    private void saveToken() {
        if (token != null && !token.isBlank()) {
            Gdx.app.debug("Network","Saving token!");
            FileHandle file = Gdx.files.local(tokenPath);
            file.writeString(token+"\n"+uid,false);


        }
    }

    /**
     * Tries to extract token and uid from the file, if previously saved.
     */
    private void loadToken() {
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

    /**
     * Requests a TokenTestPackage to be sent to the server to verify the validity of the token. The token will expire once the server restarts.
     */
    public void testToken() {
        if (token != null && !token.isBlank()) {
            sendPackage(new TokenTestPackage(token,uid),TaskType.LOGIN);
        }
    }

    /**
     * Standard method called by second thread to open a socket.
     * @return If the socket opening worked
     */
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

    /**
     * Called to add a register request
     * @param rPack The register package to be sent to the server
     * @return Request id
     */
    public String register(RegisterPackage rPack) {
        return sendPackage(rPack,TaskType.LOGIN);
    }

    /**
     * Called to add a login request
     * @param lPack Login package that should be sent
     * @return Request id to check the results
     */
    public String login(LoginPackage lPack) {
        return sendPackage(lPack,TaskType.LOGIN);
    }

    /**
     * Adds a new task for submitting an achieved score to the leaderboard
     * @param entry
     */
    public void scheduleScoreSubmission(ScoreEntry entry) {
        if (token != null && uid != null) {
            sendPackage(new ScorePackage(token,uid,entry),TaskType.AUTHENTICATED);
        }
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
    public boolean isConnectable() {
        return connectable;
    }

    /**
     * Requesting a page from the online leaderboard
     * @param page Page number to request
     * @return The request id to view the results later
     */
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

    /**
     * Deciding, based on the specific response, if the client is now logged in or not.
     * @param p The login response which came from the server
     * @return String with a message of what went wrong / right
     */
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

    /**
     * Requesting an activation package to be sent
     * @param code The activation code to use inside the package
     * @return The request id to follow up on the results
     */
    public String activateWithCode(String code) {
        ActivationPackage aP = new ActivationPackage();
        aP.setActivationCode(code);
        return sendPackage(aP,TaskType.LOGIN);
    }

    /**
     * Get a request which was scheduled earlier to view if it has finished already
     * @param id The request id
     * @return Request or null if it does not exist
     */
    public NetworkRequest getRequest(String id) {
        NetworkRequest request = requestMap.get(id);
        if (request != null) request.networkError = !connectable;
        return request;
    }

    /**
     * Cancel a request again so that the network handler and server do not communicate over irrelevant stuff.
     * @param id Request id for the request to cancel
     */
    public void cancelRequest(String id) {
        cancelledIds.add(id);
        requestMap.remove(id);
    }

    /**
     * Stops the second thread
     */
    public void stop() {
        shutDown = true;
        networkThread.interrupt();
    }
}
