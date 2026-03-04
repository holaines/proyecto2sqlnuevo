package activities.model;

import java.sql.*;
import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class DBInteraction {

	private static final String dblogin = "";
	private static final String dbpasswd = "";
	private static final String PEPPER = "base de datos";
	private static final String HASH_ALGO = "SHA-256"; // tambien  usar "SHA-512"
    
	Query q;
	Connection con;

	//Constructor that connects to the Database
	public DBInteraction() throws SQLException {
		String url="jdbc:mysql://localhost/sporting_manager";

		try {
			
			System.out.println("Trying to connect...");
			con = DriverManager.getConnection(url, "root", "holaines");
			System.out.println("Connected!");
	
		} catch (SQLException ex) {
			System.err.println("SQLException: " + ex.getMessage());
			throw ex;
		}
		this.q = new Query(this.con); 
	}  

	//Method to close the database Connection
	public void close()throws Exception{
        q.close();
		con.close();
	}

	//Method to add a new user to the CLIENTS table
	public void addusr(String login, String pwd, String name, String surname, String address, String phone)
        throws Exception {

    String sql = "INSERT INTO CLIENTS (LOGIN, PASSWD, NAME, SURNAME, ADDRESS, PHONE) VALUES (?,?,?,?,?,?)";

    try (PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, login);
        ps.setString(2, hashPassword(pwd));
        ps.setString(3, name);
        ps.setString(4, surname);
        ps.setString(5, address);
        ps.setString(6, phone);
        ps.executeUpdate();
    }
}

	// This method returns 'true' in case there exists a row in the CLIENTS table with the login and password passed as parameters
	// If there is no such row exists then it returns 'false'	
	public boolean authentication(String login, String pwd) throws Exception {

		String sql = "SELECT PASSWD FROM CLIENTS WHERE LOGIN = ?";
		String storedHash = null;
	
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, login);
	
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) storedHash = rs.getString("PASSWD");
			}
		}
	
		if (storedHash == null) return false;
	
		String candidate = hashPassword(pwd);
	
		return java.security.MessageDigest.isEqual( ///
				storedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8),
				candidate.getBytes(java.nio.charset.StandardCharsets.UTF_8)
		);
	}
	
	//This method deletes the user whose login is passed as a parameter from the CLIENTS table.
	public void delusr(String login) throws Exception {

		String sql = "DELETE FROM CLIENTS WHERE LOGIN = ?";
	
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, login);
			ps.executeUpdate();
		}
	}

	//This method adds a new activity in the ACTIVITIES table using the data passed as parameters
	public void addact( String name, String description, String initial, float price, String pav_name, int total, int occ)throws Exception{
		String addactivity="INSERT INTO ACTIVITIES (NAME, DESCRIPTION, START_DATE, COST, PAVILLION_NAME, TOTAL_PLACES, OCCUPIED_PLACES) VALUES ('"+name+"','"+description+"','"+initial+"','"+price+"','"+pav_name+"','"+total+"','"+occ+"')";
		q.doUpdate(addactivity);
	}
	
	//This method deletes the row whose id is passed as a parameter from the ACTIVITIES table.   
	public void delact(int id) throws Exception{
		String delact="DELETE FROM ACTIVITIES WHERE ID='"+id+"'";
		q.doUpdate(delact);
	}

	//This method adds a new pavillion in the PAVILLIONS table using the data passed as parameters
	public void addpav(String pavname, String pavlocation) throws Exception{
		String addpavillion="INSERT INTO PAVILLIONS VALUES ('"+pavname+"','"+pavlocation+"')";
		q.doUpdate(addpavillion);
	}

	//This method deletes the pavillion whose name is passed as a parameter from the PAVILLIONS table.
	public void delpav(String pavname) throws Exception{
		// En esta BD el nombre de la PK del pabellon es PAVILLION
		String delpav="DELETE FROM PAVILLIONS WHERE PAVILLION='"+pavname+"'";
		q.doUpdate(delpav);
	}

	//This method requests the execution of an SQL sentence for listing all the clients
	//and retrieves all the information for each client, storing each client as an element
	//of an array. Each element contains an object of the type Client
	public ArrayList listallusr() throws Exception{
		ArrayList data = new ArrayList();
		// Seguridad: no recuperamos ni mostramos el hash/contraseña
		String selection="SELECT LOGIN, NAME, SURNAME, ADDRESS, PHONE FROM CLIENTS";
		ResultSet rs=q.doSelect(selection);
		while (rs.next()) {                     
		   String login = rs.getString(1);
	       String name = rs.getString(2);
		   String surname = rs.getString(3);
	       String address = rs.getString(4);
		   String phone = rs.getString(5);
	       data.add(new Client(login, "", name, surname, address, phone));
	    }
		return (data);	
	}

	// --- Seguridad ---
	String hashPassword(String pwd) throws Exception {

		String pepper = "base de datos";
			
		java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest((pwd + pepper).getBytes(java.nio.charset.StandardCharsets.UTF_8));
	
		StringBuilder sb = new StringBuilder(digest.length * 2);
		for (byte b : digest) sb.append(String.format("%02x", b));
		return sb.toString();
	}

	//This method is common to all the listing activities operations
	//It requests the execution of a SQL sentence for listing activities depending on some criterion
	//and retrieves all the information for each activity, storing each activity as an element
	//of an ArrayList (of Activity objects)
	public ArrayList listactivities(String selection) throws Exception{
		ArrayList data = new ArrayList();
		ResultSet rs=q.doSelect(selection);
		while (rs.next()) {                     
		    int id = rs.getInt(1);
			String name = rs.getString(2);
			String description = rs.getString(3);
			String initial = rs.getString(4);
			float cost = rs.getFloat(5);
			String pavname = rs.getString(6);
			int total = rs.getInt(7);
			int occupied = rs.getInt(8);
			data.add(new Activity (id, name, description, initial, cost, pavname, total, occupied));
		}
		return (data);
	}

	//This method builds an SQL sentence for listing all the activities
	public ArrayList listallact() throws Exception{
		String selection="SELECT * FROM ACTIVITIES";
		ArrayList data = this.listactivities(selection);
		return (data);	
	}

      // This method builds an SQL sentence for listing the activities that have free places
	public ArrayList listactfreeplaces() throws Exception{
		String selection="SELECT * FROM ACTIVITIES WHERE ACTIVITIES.TOTAL_PLACES > ACTIVITIES.OCCUPIED_PLACES";
		ArrayList data = this.listactivities(selection);
		return (data);
	}

	// This method builds an SQL sentence for listing the activities that cost less than a certain amount
	public ArrayList listactprice(float price) throws Exception{
		String selection="SELECT * FROM ACTIVITIES, PAVILLIONS "
				+ "WHERE ACTIVITIES.COST <= " + price + " "
				+ "AND ACTIVITIES.PAVILLION_NAME = PAVILLIONS.PAVILLION";
		ArrayList data = this.listactivities(selection);
		return (data); 
	}

	// This method builds an SQL sentence for listing the activities that take place in a certain pavillion
	public ArrayList listactpav(String namepav) throws Exception{
		String selection="SELECT * FROM ACTIVITIES, PAVILLIONS "
				+ "WHERE ACTIVITIES.PAVILLION_NAME='" + namepav + "' "
				+ "AND ACTIVITIES.PAVILLION_NAME = PAVILLIONS.PAVILLION";
		ArrayList data = this.listactivities(selection);
		return (data);
	}

	// This method builds an SQL sentence for listing the activities that have a given name (should be only one!)
	public ArrayList listactname(String nameact) throws Exception{
		String selection="SELECT * FROM ACTIVITIES, PAVILLIONS "
				+ "WHERE ACTIVITIES.NAME='" + nameact + "' "
				+ "AND ACTIVITIES.PAVILLION_NAME = PAVILLIONS.PAVILLION";
		ArrayList data = this.listactivities(selection);
		return (data);
	}

	// This method builds an SQL sentence for listing the activities to which a specific client is subscribed
	public ArrayList listactusr(String login) throws Exception{
		// En este proyecto la tabla de inscripciones se llama SUBSCRIPTIONS
		String selection=
				"SELECT a.ID, a.NAME, a.DESCRIPTION, a.START_DATE, a.COST, a.PAVILLION_NAME, a.TOTAL_PLACES, a.OCCUPIED_PLACES "
				+ "FROM SUBSCRIPTIONS s, ACTIVITIES a, PAVILLIONS p "
				+ "WHERE s.CLIENT_LOGIN='" + login + "' "
				+ "AND s.ACTIVITY_ID = a.ID "
				+ "AND a.PAVILLION_NAME = p.PAVILLION";
		ArrayList data = this.listactivities(selection);
		return (data);
	}

	public ArrayList listallpav() throws Exception{
		ArrayList data = new ArrayList();
		String selection="SELECT * FROM PAVILLIONS";
		ResultSet rs=q.doSelect(selection);
		while (rs.next()) {                     
		    String name = rs.getString(1);
			String location = rs.getString(2);
			data.add(new Pavillion(name, location));
       }
	   return (data);
	}

	public ArrayList listallpav2(String selection) throws Exception{
    ArrayList data = new ArrayList();
    ResultSet rs=q.doSelect(selection);

    while (rs.next()) {                     
        String name = rs.getString(1);
        data.add(name);   // solo hay una columna
    }

    return data;
}

	//This method subscribes a client to a specific activity
      //(after checking that the activity has free places)
	public void regactivity(String login, String id) throws Exception{
		String regactivity="INSERT INTO SUBSCRIPTIONS VALUES ('"+login+"','"+id+"')";
		q.doUpdate(regactivity);
	}

	//This method unsubscribes a client from a specific activity.
	//(after checking that the client is indeed subscribed to the activity).
	public void unregactivity(String login, String id) throws Exception{
		String unregactivity="DELETE FROM SUBSCRIPTIONS WHERE SUBSCRIPTIONS.CLIENT_LOGIN='"+login+"' AND SUBSCRIPTIONS.ACTIVITY_ID="+id;
		q.doUpdate(unregactivity);
	}
	
	// Visualizar todas las actividades cuyo nombre o descripcion contenga un texto
	
	public ArrayList listacttext(String login, String text) throws Exception {

		String selection =
			"SELECT a.* " +
			"FROM ACTIVITIES a " +
			"INNER JOIN PAVILLIONS p ON a.PAVILLION_NAME = p.PAVILLION " +
			"INNER JOIN SUBSCRIPTIONS s ON a.ID = s.ACTIVITY_ID " +
			"WHERE (a.NAME LIKE '%" + text + "%' " +
			"   OR a.DESCRIPTION LIKE '%" + text + "%') " +
			"AND s.CLIENT_LOGIN = '" + login + "'";
	
		return this.listactivities(selection);
	}

	public ArrayList<String> listPavNamesByMinActivities(String login, int min) throws Exception {
	    ArrayList<String> names = new ArrayList<>();

	    String selection =
	        "SELECT a.PAVILLION_NAME " +
	        "FROM SUBSCRIPTIONS s " +
	        "INNER JOIN ACTIVITIES a ON a.ID = s.ACTIVITY_ID " +
	        "WHERE s.CLIENT_LOGIN = '" + login + "' " +
	        "GROUP BY a.PAVILLION_NAME " +
	        "HAVING COUNT(*) >= " + min;

			return this.listallpav2(selection);
	}
	
	public ArrayList listHighDemandUsers() throws Exception {
		ArrayList clients = new ArrayList();
	
		String sql =
			"SELECT DISTINCT c.LOGIN, c.NAME, c.SURNAME, c.ADDRESS, c.PHONE " +
			"FROM CLIENTS c " +
			"INNER JOIN SUBSCRIPTIONS s ON s.CLIENT_LOGIN = c.LOGIN " +
			"INNER JOIN (" +
			"   SELECT a.ID " +
			"   FROM ACTIVITIES a " +
			"   INNER JOIN SUBSCRIPTIONS s2 ON s2.ACTIVITY_ID = a.ID " +
			"   GROUP BY a.ID, a.TOTAL_PLACES " +
			"   HAVING COUNT(*) > 0.8 * a.TOTAL_PLACES" +
			") hd ON hd.ID = s.ACTIVITY_ID";
	
		ResultSet rs = q.doSelect(sql);
	
		while (rs.next()) {
			Client cl = new Client(
				rs.getString("LOGIN"),
				"",
				rs.getString("NAME"),
				rs.getString("SURNAME"),
				rs.getString("ADDRESS"),
				rs.getString("PHONE")
			);
			clients.add(cl);
		}
		return clients;
	}

	
}