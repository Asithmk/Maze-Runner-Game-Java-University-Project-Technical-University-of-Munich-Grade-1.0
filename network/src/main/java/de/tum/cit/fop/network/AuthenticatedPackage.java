package de.tum.cit.fop.network;

public abstract class AuthenticatedPackage extends NetworkPackage {

    private final String token;
    private final String uid;

    public AuthenticatedPackage(String token, String uid) {
        this.token = token;
        this.uid = uid;
    }

    public String getToken() {
        return token;
    }
    public String getUid() {
        return uid;
    }


}
