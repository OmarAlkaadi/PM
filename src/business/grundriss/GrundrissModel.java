package business.grundriss;

import business.db.DatenbankVerbindung;
import java.sql.*;


/*
  Klasse zur Verwaltung der Preise der Grundrissvarianten.
*/

public class GrundrissModel {
	
	// Liest den Preis eines Grundriss-Sonderwunsches aus der Datenbank
	public int holePreis(int sonderwunschId) throws SQLException {

	    String sql = "SELECT Preis FROM Sonderwunsch "
	               + "WHERE idSonderwunsch = ? "
	               + "AND Sonderwunschkategorie_idSonderwunschkategorie = 20";

	    Connection connection = DatenbankVerbindung.getConnection();

	    try (PreparedStatement stmt = connection.prepareStatement(sql)) {

	        stmt.setInt(1, sonderwunschId);

	        try (ResultSet rs = stmt.executeQuery()) {

	            if (rs.next()) {
	                int preis = rs.getInt("Preis");

	                if (!rs.wasNull()) {
	                    return preis;
	                }
	            }
	        }
	    }

	    throw new SQLException("Kein Preis gefunden.");
	}
	
	// Zeigt alle vorhandenen Grundrissvarianten mit ihren Preisen an
	public void zeigeVorhandenePreise() throws SQLException {

	    String sql = "SELECT idSonderwunsch, Beschreibung, Preis "
	               + "FROM Sonderwunsch "
	               + "WHERE Sonderwunschkategorie_idSonderwunschkategorie = 20 "
	               + "ORDER BY idSonderwunsch";

	    Connection connection = DatenbankVerbindung.getConnection();

	    try (PreparedStatement stmt = connection.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

	        while (rs.next()) {
	            System.out.println(rs.getInt("idSonderwunsch") + " | "+ rs.getString("Beschreibung") + " | "+ rs.getString("Preis") + " Euro");
	        }
	    }
	}
	
	// Testet den Abruf der Preise aus der Datenbank
	public static void main(String[] args) {

	    GrundrissModel model = new GrundrissModel();

	    try {
	        model.zeigeVorhandenePreise();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DatenbankVerbindung.schliessen();
	    }
	}

}
