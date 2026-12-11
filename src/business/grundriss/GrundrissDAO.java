package business.grundriss;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import business.db.DatenbankVerbindung;

/** Speichert die Grundriss-Auswahl eines Hauses in Kategorie 20. */
public final class GrundrissDAO {

    private static final int KATEGORIE = 20;

    // Reihenfolge der Optionen 2.1 bis 2.6. Entspricht db/grundriss_sonderwuensche.sql.
    private static final List<String> OPTIONEN = List.of(
        "Wand zwischen Küche und Essbereich",
        "Tür in der Wand zwischen Küche und Essbereich",
        "Großes Zimmer im OG statt zwei kleiner Zimmer",
        "Abgetrennter Treppenraum im DG",
        "Vorbereitung eines Badezimmers im DG",
        "Ausführung eines Badezimmers im DG"
    );

    public int[] ladeAuswahl(int hausnummer) throws SQLException {
        String sql = """
            SELECT sw.Beschreibung
            FROM Sonderwunsch_has_Haus auswahl
            JOIN Sonderwunsch sw ON sw.idSonderwunsch = auswahl.Sonderwunsch_idSonderwunsch
            WHERE auswahl.Haus_Hausnr = ?
              AND sw.Sonderwunschkategorie_idSonderwunschkategorie = ?
            """;

        List<Integer> optionen = new ArrayList<>();
        try (PreparedStatement abfrage = DatenbankVerbindung.getConnection().prepareStatement(sql)) {
            abfrage.setInt(1, hausnummer);
            abfrage.setInt(2, KATEGORIE);
            try (ResultSet zeilen = abfrage.executeQuery()) {
                while (zeilen.next()) {
                    int option = OPTIONEN.indexOf(zeilen.getString(1)) + 1;
                    if (option == 0 || optionen.contains(option)) {
                        throw new SQLException("Die gespeicherte Grundriss-Auswahl enthält eine unbekannte oder doppelte Option.");
                    }
                    optionen.add(option);
                }
            }
        }
        return optionen.stream().mapToInt(Integer::intValue).toArray();
    }

    public void speichereAuswahl(int hausnummer, int[] optionen) throws SQLException {
        Connection verbindung = DatenbankVerbindung.getConnection();
        synchronized (verbindung) {
            if (!verbindung.getAutoCommit()) {
                throw new SQLException("Die Datenbankverbindung ist bereits in einer Transaktion.");
            }
            verbindung.setAutoCommit(false);
            try {
                sperreHaus(verbindung, hausnummer);
                int[] ids = ladeOptionsIds(verbindung);
                ersetzeAuswahl(verbindung, hausnummer, ids, optionen);
                verbindung.commit();
            } catch (SQLException | RuntimeException fehler) {
                try {
                    verbindung.rollback();
                } catch (SQLException rollbackFehler) {
                    fehler.addSuppressed(rollbackFehler);
                    // Auto-Commit darf eine fehlgeschlagene Transaktion nicht nachträglich bestätigen.
                    DatenbankVerbindung.schliessen();
                }
                throw fehler;
            } finally {
                if (!verbindung.isClosed()) {
                    verbindung.setAutoCommit(true);
                }
            }
        }
    }

    private void sperreHaus(Connection verbindung, int hausnummer) throws SQLException {
        // Gleichzeitige Speicherzugriffe auf dieselbe Hausnummer nacheinander ausführen.
        try (PreparedStatement abfrage = verbindung.prepareStatement(
                "SELECT Hausnr FROM Haus WHERE Hausnr = ? FOR UPDATE")) {
            abfrage.setInt(1, hausnummer);
            try (ResultSet zeilen = abfrage.executeQuery()) {
                if (!zeilen.next()) {
                    throw new SQLException("Die ausgewählte Hausnummer wurde nicht gefunden.");
                }
            }
        }
    }

    private int[] ladeOptionsIds(Connection verbindung) throws SQLException {
        int[] ids = new int[OPTIONEN.size()];
        try (PreparedStatement abfrage = verbindung.prepareStatement("""
                SELECT idSonderwunsch, Beschreibung
                FROM Sonderwunsch
                WHERE Sonderwunschkategorie_idSonderwunschkategorie = ?
                """)) {
            abfrage.setInt(1, KATEGORIE);
            try (ResultSet zeilen = abfrage.executeQuery()) {
                while (zeilen.next()) {
                    int index = OPTIONEN.indexOf(zeilen.getString(2));
                    if (index >= 0) {
                        if (ids[index] != 0) {
                            throw new SQLException("Grundriss-Option 2." + (index + 1) + " ist doppelt angelegt.");
                        }
                        ids[index] = zeilen.getInt(1);
                    }
                }
            }
        }
        for (int index = 0; index < ids.length; index++) {
            if (ids[index] == 0) {
                throw new SQLException("Grundriss-Option 2." + (index + 1)
                    + " fehlt. Bitte die Grundriss-Stammdaten einrichten.");
            }
        }
        return ids;
    }

    private void ersetzeAuswahl(Connection verbindung, int hausnummer, int[] ids, int[] optionen)
            throws SQLException {
        String loeschen = """
            DELETE FROM Sonderwunsch_has_Haus
            WHERE Haus_Hausnr = ? AND Sonderwunsch_idSonderwunsch IN (?, ?, ?, ?, ?, ?)
            """;
        String einfuegen = """
            INSERT INTO Sonderwunsch_has_Haus (Sonderwunsch_idSonderwunsch, Haus_Hausnr)
            VALUES (?, ?)
            """;

        try (PreparedStatement anweisung = verbindung.prepareStatement(loeschen)) {
            anweisung.setInt(1, hausnummer);
            for (int index = 0; index < ids.length; index++) {
                anweisung.setInt(index + 2, ids[index]);
            }
            anweisung.executeUpdate();
        }
        try (PreparedStatement anweisung = verbindung.prepareStatement(einfuegen)) {
            anweisung.setInt(2, hausnummer);
            for (int option : optionen) {
                anweisung.setInt(1, ids[option - 1]);
                anweisung.executeUpdate();
            }
        }
    }
}
