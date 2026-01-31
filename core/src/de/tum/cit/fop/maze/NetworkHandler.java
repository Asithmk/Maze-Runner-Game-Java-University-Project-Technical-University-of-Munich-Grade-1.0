package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.network.*;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class NetworkHandler {

    public NetworkHandler() {
        loadToken();
        if (!testToken()) {
            Gdx.app.debug("Network","Token invalid, login needed");
            token = null;
            loggedIn = false;
        } else {
            Gdx.app.debug("Network","Token valid, already logged in!");
            loggedIn = true;
        }
    }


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

    public boolean testToken() {
        if (!startConnection()) return false;
        if (token != null && !token.isBlank()) {
            try {
                printer.writeObject(new TokenTestPackage(token,uid));
                printer.flush();
                Object o = reader.readObject();
                if (o instanceof TokenTestResponsePackage p) {
                    return p.valid;
                }

            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                return false;
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored){}
            }
        }
        return false;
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
        if (!loggedIn && startConnection()) {
            try {
                printer.writeObject(rPack);
                printer.flush();
                Gdx.app.debug("Network","Sent register data!");
                Object o = reader.readObject();
                if (o instanceof RegisterResponsePackage p) {
                    socket = null;
                    if (p.getState() == RegisterResponsePackage.RegisterState.SUCCESS || p.getState() == RegisterResponsePackage.RegisterState.AUTOMATIC_DISABLED) {
                        shouldVerify = true;
                    }
                    return switch (p.getState()) {
                        case SUCCESS -> "Please check your mails for the verification code!";
                        case AUTOMATIC_DISABLED -> "Automatic registration is disabled! Write a mail to go35sen@tum.de";
                        case INVALID_MAIL -> "Your mail address was considered invalid!";
                        case INVALID_PASSWORD -> "Your password must at least have a length of 6 characters";
                        case INVALID_USERNAME -> "Your username contains invalid characters! (Only letters, digits or underscore and within 3 to 24 long)";
                        case TAKEN_USERNAME -> "Your username is already taken ... sorry";
                        case ALREADY_REGISTERED -> "You are already registered. Just login!";
                    };

                } else return "Network error!";

            } catch(IOException io) {
                Gdx.app.error("Network","Could not send register package! "+io.getMessage());
                return "Network error!";
            } catch (ClassNotFoundException e) {
                Gdx.app.error("Network","Received register response could not be understood!");
                return "Network error!";
            } finally {
                socket = null;
            }
        } else if (token != null) {
            return "Already logged in!";
        }else {
            return "Could not establish a connection!";
        }
    }

    public String login(LoginPackage lPack) {
        if (!loggedIn && startConnection()) {
            try {
                printer.writeObject(lPack);
                printer.flush();
                Gdx.app.debug("Network","Sent login data!");
                Object o = reader.readObject();
                if (o instanceof LoginResponsePackage p) {
                    return handleLoginResponse(p);
                } else return "Network error!";

            } catch(IOException io) {
                Gdx.app.error("Network","Could not send login! "+io.getMessage());
                return "Network error!";
            } catch (ClassNotFoundException e) {
                Gdx.app.error("Network","Received login response could not be understood!");
                return "Network error!";
            } finally {
                socket = null;
            }
        } else if (token != null) {
            return "Already logged in!";
        }else {
            return "Could not establish a connection!";
        }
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
        if (token!=null) {
            ScorePackage sP = new ScorePackage(token,uid,entry);
            if (startConnection()) {
                try {
                    printer.writeObject(sP);
                    printer.flush();
                    Gdx.app.debug("Network","Submitted new score!");
                    Object response = reader.readObject();
                    if (response instanceof TokenTestResponsePackage tTRP) {
                        token = null;
                        loggedIn = false;
                    } else if (response instanceof ScoreRankingPackage sRP) {
                        FieldManager.game.setLastScoreRank(sRP.rank);
                    }
                }catch (ClassNotFoundException e) {
                    Gdx.app.error("Network","Error receiving response after submitting score: "+e.getMessage());
                }
            }
        }
    }

    public ScoreEntry[] getOnlineScorePage(int page) {
        if (token!=null) {
            ScoreRequestPackage sRP = new ScoreRequestPackage(token,uid);
            sRP.page = page;
            if (startConnection()) {
                try {
                    printer.writeObject(sRP);
                    printer.flush();
                    Gdx.app.debug("Network","Requesting scoreboard page: "+page);
                    Object response = reader.readObject();
                    if (response instanceof TokenTestResponsePackage tTRP) {
                        token = null;
                        loggedIn = false;
                        return null;
                    } else if (response instanceof ScoreDeliveryPackage sDP) {
                        Gdx.app.debug("Network","Received scores!");
                        return sDP.scores;
                    }
                } catch (IOException e) {
                    Gdx.app.error("Network","Error requesting score!");
                    e.printStackTrace();
                } catch (ClassNotFoundException e) {
                    Gdx.app.error("Network","Error receiving requested scores: "+e.getMessage());
                }
            }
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
        if (startConnection()) {
            try {ActivationPackage aP = new ActivationPackage();
                aP.setActivationCode(code);
                printer.writeObject(aP);
                printer.flush();
                Gdx.app.debug("Network","Sent activation code!");
                Object o = reader.readObject();
                if (o instanceof LoginResponsePackage p) {
                    return handleLoginResponse(p);
                } else return "Network Error!";

            } catch(IOException io) {
                Gdx.app.error("Network","Could not send activation code! "+io.getMessage());
                return "Network error!";
            } catch (ClassNotFoundException e) {
                Gdx.app.error("Network","Received activation response could not be understood!");
                return "Network error!";
            } finally {
                socket = null;
            }
        } else if (token != null) {
            return "Already logged in!";
        }else {
            return "Could not establish a connection!";
        }
    }

}
