
package business.fensteraussentueren;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import business.db.DatenbankVerbindung;

public class FensterAussentuerenDAO {

    private static final int KATEGORIE_ID = 30;

    private final String[] beschreibungen = {
        "Schiebetür EG zur Terrasse",
        "Schiebetür DG zur Dachterrasse",
        "Erhöhter Einbruchschutz Haustür",
        "Vorbereitung elektrische Rollläden EG",
        "Vorbereitung elektrische Rollläden OG",
        "Vorbereitung elektrische Rollläden DG",
        "Elektrische Rollläden EG",
        "Elektrische Rollläden OG",
        "Elektrische Rollläden DG"
    };

    public void speichereAuswahl(int hausnummer, boolean[] auswahl)
            throws SQLException {

        Connection connection = DatenbankVerbindung.getConnection();

        try {
            connection.setAutoCommit(false);

            // Alte Auswahl für dieses Haus löschen
            String loeschen =
                "DELETE FROM sonderwunsch_has_haus " +
                "WHERE haus_hausnr = ? " +
                "AND sonderwunsch_idsonderwunsch IN " +
                "(SELECT idsonderwunsch FROM sonderwunsch " +
                "WHERE sonderwunschkategorie_idsonderwunschkategorie = ?)";

            try (PreparedStatement ps = connection.prepareStatement(loeschen)) {
                ps.setInt(1, hausnummer);
                ps.setInt(2, KATEGORIE_ID);
                ps.executeUpdate();
            }

            // Neue Auswahl speichern
            String einfuegen =
                "INSERT INTO sonderwunsch_has_haus " +
                "(sonderwunsch_idsonderwunsch, haus_hausnr) " +
                "SELECT idsonderwunsch, ? FROM sonderwunsch " +
                "WHERE beschreibung = ? " +
                "AND sonderwunschkategorie_idsonderwunschkategorie = ?";

            try (PreparedStatement ps = connection.prepareStatement(einfuegen)) {

                for (int i = 0; i < auswahl.length; i++) {

                    if (auswahl[i]) {
                        ps.setInt(1, hausnummer);
                        ps.setString(2, beschreibungen[i]);
                        ps.setInt(3, KATEGORIE_ID);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                "Sonderwunsch nicht gefunden: " + beschreibungen[i]);
                        }
                    }
                }
            }

            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw e;

        } finally {
            connection.setAutoCommit(true);
        }
    }
    public boolean[] ladeAuswahl(int hausnummer) throws SQLException {

        boolean[] auswahl = new boolean[9];

        String sql =
            "SELECT sw.beschreibung " +
            "FROM sonderwunsch sw " +
            "JOIN sonderwunsch_has_haus sh " +
            "ON sw.idsonderwunsch = sh.sonderwunsch_idsonderwunsch " +
            "WHERE sh.haus_hausnr = ? " +
            "AND sw.sonderwunschkategorie_idsonderwunschkategorie = 30";

        try (PreparedStatement ps =
                DatenbankVerbindung.getConnection().prepareStatement(sql)) {

            ps.setInt(1, hausnummer);

            try (java.sql.ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String beschreibung = rs.getString("beschreibung");

                    for (int i = 0; i < beschreibungen.length; i++) {
                        if (beschreibungen[i].equals(beschreibung)) {
                            auswahl[i] = true;
                        }
                    }
                }
            }
        }

        return auswahl;
    }
}
