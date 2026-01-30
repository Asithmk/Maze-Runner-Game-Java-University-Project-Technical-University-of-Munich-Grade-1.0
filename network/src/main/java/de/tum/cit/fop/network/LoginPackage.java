package de.tum.cit.fop.network;

import java.io.Serializable;
import java.util.Date;

public class LoginPackage extends NetworkPackage {

    // Start socket with semi-secret key stored in program to protect the server


    private String emailText;
    private String password;

    public LoginPackage(Date date) {
        super(date);
    }
    public LoginPackage() {
        super();
    }

    public static void test() {
        LoginPackage p = new LoginPackage(new Date());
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
