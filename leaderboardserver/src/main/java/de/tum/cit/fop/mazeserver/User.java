package de.tum.cit.fop.mazeserver;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

public class User implements Serializable {

    private final String email;
    private final String hash;
    private final String id;
    private String userName;

    private transient String token;
    private transient String activationCode;

    public User(String email, String hash, String id, String userName) {
        this.email = email;
        this.hash = hash;
        this.id = id;
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public String getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getHash() {
        return hash;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (int i = 0; i < hash.length; i++) {
            String hex = Integer.toHexString(0xff & hash[i]);
            if(hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static String hash(String password) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(encodedHash);
    }

    public boolean passwordCorrect(String password) {
        try {
            String enteredHash = hash(password);
            return enteredHash.equals(hash);

        } catch (NoSuchAlgorithmException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    public String getToken() {
        if (token == null || token.isBlank()) {
            byte[] arr = new byte[8];
            new Random().nextBytes(arr);
            token = bytesToHex(arr);

        }
        return token;
    }

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }
}
