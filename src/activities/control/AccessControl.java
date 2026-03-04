package activities.control;

import activities.view.*;
import activities.model.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class AccessControl {

    String login;
    DBInteraction db;
    private static final String MANAGER_PASSWORD = "manager";

    public AccessControl(DBInteraction dbparam) {
        db = dbparam;
    }

    public String getlogin() {
        return login;
    }

    public boolean authentication(String option) throws Exception {

        boolean auth = false;
        InputOutput io = new InputOutput();

        if (option.equals("A")) {
            io.writemanagerauthentication();
            String pwd = io.read();

            auth = MessageDigest.isEqual(
                    pwd.getBytes(StandardCharsets.UTF_8),
                    MANAGER_PASSWORD.getBytes(StandardCharsets.UTF_8)
            );

            if (!auth) io.writepwdmanager();
            return auth;
        }

        else if (option.equals("B")) {
            io.writelogin();
            login = io.read();

            io.writepwd();
            String pwd = io.read();

            auth = db.authentication(login, pwd);
            if (!auth) io.writeincorrectauth();
        }

        return auth;
    }
}