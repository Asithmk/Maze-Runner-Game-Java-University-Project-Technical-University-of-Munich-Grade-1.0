package de.tum.cit.fop.network;

public class ScorePackage extends AuthenticatedPackage {

    private final ScoreEntry score;
    public ScorePackage(String token, String uid, ScoreEntry score) {
        super(token, uid);
        this.score = score;
    }

    public ScoreEntry getScore() {
        return score;
    }
}
