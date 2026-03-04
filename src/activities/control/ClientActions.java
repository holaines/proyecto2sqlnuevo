package activities.control;

import activities.view.*;
import activities.model.*;

import java.util.ArrayList;

public class ClientActions {

    DBInteraction db;
    InputOutput io;

    public ClientActions(DBInteraction dbparam) throws Exception {

        db = dbparam;
        io = new InputOutput();
    }
    
    public void listallact() throws Exception {

        ArrayList data = new ArrayList();
        data = db.listallact();
        io.writeActArray(data);
    }

    public void listallpav() throws Exception {

        ArrayList data = new ArrayList();
        data = db.listallpav();
        io.writePavArray(data);
    }

    public void listactfreeplaces() throws Exception {

        ArrayList data = new ArrayList();
        data = db.listactfreeplaces();
        io.writeActArray(data);
    }

    public void listactprice() throws Exception {

        ArrayList data = new ArrayList();
        io.writeactprice();
        String prices = io.read();
        float price = Float.parseFloat(prices);
        data = db.listactprice(price);
        io.writeActArray(data);
    }

    public void listactpav() throws Exception {

        ArrayList data = new ArrayList();
        io.writeactpavname();
        String nameio = io.read();
        data = db.listactpav(nameio);
        io.writeActArray(data);
    }

    public void listactname() throws Exception {

        ArrayList data = new ArrayList();
        io.writeactname();
        String nameio = io.read();
        data = db.listactname(nameio);
        io.writeActArray(data);
    }

    public void listactusr(String login) throws Exception {

        ArrayList data = new ArrayList();
        data = db.listactusr(login);
        io.writeActArray(data);
    }

    public void regactivity(String login) throws Exception {

        io.writeactid();
        String id = io.read();
        db.regactivity(login, id);
    }

    public void unregactivity(String login) throws Exception {

        io.writeactid();
        String id = io.read();
        db.unregactivity(login, id);
    }
    
    public void listacttext(String login) throws Exception {
        io.writeactsearchtext();
        String text = io.read();
        ArrayList data = db.listacttext(login, text);
        io.writeActArray(data);
    }
    
    public void listPavillionsByMinActivities(String login) throws Exception {
        io.writeMinActivities();
        int min = Integer.parseInt(io.read());

        ArrayList<String> pavs = db.listPavNamesByMinActivities(login, min);

        System.out.println("Pavillions where you are subscribed to at least " + min + " activities:");
        for (String p : pavs) System.out.println(" - " + p);
    }


}