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
            Gdx.app.log("Network","Token invalid, login needed");
            token = null;
        } else {
            Gdx.app.log("Network","Token valid, no login needed!");
        }
    }


    private final String secretKey = "Test123"; // ToDo: change!
    private final String address = "localhost";
    private final int port = 9090;

    private final String tokenPath = "token.txt";

    private Socket socket;

    private ObjectOutputStream printer;
    private ObjectInputStream reader;

    private String token = null;
    private String uid = null;


    public void saveToken() {
        if (token != null && !token.isBlank()) {
            Gdx.app.log("Network","Saving token!");
            FileHandle file = Gdx.files.external(tokenPath);
            file.writeString(token+"\n"+"uid",false);

        }
    }
    public void loadToken() {
        FileHandle file = Gdx.files.external(tokenPath);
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
                return false;
            } finally {
                socket = null;
            }
        }
        return false;
    }


    public boolean startConnection() {
        Gdx.app.log("Network","Opening new socket");
        try {
            socket = new Socket(address,port);
            socket.setSoTimeout(1000);
            printer = new ObjectOutputStream(socket.getOutputStream());
            printer.write(secretKey.getBytes(StandardCharsets.UTF_8));
            reader = new ObjectInputStream(socket.getInputStream());
        } catch (Exception e) {
            Gdx.app.error("Network","Could not start connection!");
            return false;
        }
        return true;
    }

    public String login(LoginPackage lPack) {
        if (token == null && startConnection()) {
            System.out.println("Socket: "+socket);
            try {
                printer.writeObject(lPack);
                printer.flush();
                Gdx.app.log("Network","Sent login data!");
                Object o = reader.readObject();
                if (o instanceof LoginResponsePackage p) {
                    token = p.getToken();
                    uid = p.getUid();
                    if (p.success()) {
                        Gdx.app.log("Network","Login successful!");
                        saveToken();
                    }
                    socket = null;
                    return switch(p.getState()) {
                        case SUCCESS -> "Success!";
                        case UNKNOWN_USER -> "Unknown user!";
                        case INVALID_PASSWORD -> "Invalid password!";
                    };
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

    public void submitScore(ScoreEntry entry) {
        if (token!=null) {
            ScorePackage sP = new ScorePackage(token,uid,entry);
            if (startConnection()) {
                try {
                    printer.writeObject(sP);
                    printer.flush();
                    Gdx.app.log("Network","Submitted new score!");
                    Object response = reader.readObject();
                    if (response instanceof TokenTestResponsePackage tTRP) {
                        token = null;
                    } else if (response instanceof ScoreRankingPackage sRP) {
                        FieldManager.game.setLastScoreRank(sRP.rank);
                    }
                } catch (IOException e) {
                    Gdx.app.error("Network","Error submitting score!");
                    e.printStackTrace();
                } catch (ClassNotFoundException e) {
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
                    Gdx.app.log("Network","Requesting scoreboard page: "+page);
                    Object response = reader.readObject();
                    if (response instanceof TokenTestResponsePackage tTRP) {
                        token = null;
                        return null;
                    } else if (response instanceof ScoreDeliveryPackage sDP) {
                        Gdx.app.log("Network","Received scores!");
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



}
