package de.tum.cit.fop.network;

import java.util.UUID;

public class RegisterResponsePackage extends NetworkPackage {

    public enum RegisterState {
        SUCCESS,
        INVALID_MAIL,
        INVALID_PASSWORD,
        INVALID_USERNAME,
        TAKEN_USERNAME,
        AUTOMATIC_DISABLED,
        ALREADY_REGISTERED
    }

    private RegisterState state;

    public RegisterResponsePackage(UUID id) {
        super(id);
    }

    public RegisterState getState() {
        return state;
    }

    public void setState(RegisterState state) {
        this.state = state;
    }
}
