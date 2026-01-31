package de.tum.cit.fop.network;

import java.util.Date;
import java.util.UUID;

public class LoginResponsePackage extends NetworkPackage {

    public static enum LoginState {
        SUCCESS,
        UNKNOWN_USER,
        INVALID_PASSWORD
    }

    private String token;
    private String uid;
    private LoginState state;

    public LoginResponsePackage(UUID id) {
        super(id);
    }
    public LoginResponsePackage() {
        super();
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LoginState getState() {
        return state;
    }

    public boolean success() {
        return state == LoginState.SUCCESS;
    }

    public void setState(LoginState state) {
        this.state = state;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String toString() {
        return "Token: "+token+" id: "+uid+" state: "+state;
    }
}
