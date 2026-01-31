package de.tum.cit.fop.network;

import java.io.Serializable;
import java.util.Date;

public class LoginPackage extends NetworkPackage {

    private String emailText;
    private String password;

    public LoginPackage(Date date) {
        super(date);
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
