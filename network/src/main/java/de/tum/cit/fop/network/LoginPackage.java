package de.tum.cit.fop.network;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class LoginPackage extends NetworkPackage {

    private String emailText;
    private String password;

    public LoginPackage(UUID id) {
        super(id);
    }
    public LoginPackage() {
        super();
    }

    public String getEmailText() {
        return emailText;
    }

    public void setEmailText(String emailText) {
        this.emailText = emailText;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


}
