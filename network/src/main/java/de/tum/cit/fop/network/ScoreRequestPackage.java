package de.tum.cit.fop.network;

public class ScoreRequestPackage extends AuthenticatedPackage {

    public int page = 0;

    public ScoreRequestPackage(String token, String uid) {
        super(token, uid);
    }
}
