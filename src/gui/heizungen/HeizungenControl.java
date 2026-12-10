package gui.heizungen;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import business.grundriss.GrundrissDAO;
import business.heizungen.HeizungenValidator;
import business.kunde.Kunde;
import business.kunde.KundeModel;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu Heizungen
 * kontrolliert (Pflichtenheftfunktion /F51/).
 */
public final class HeizungenControl {

	// das View-Objekt des Heizungen-Fensters
	private HeizungenView heizungenView;
	// das Model-Objekt des Grundfensters, enthaelt den aktuellen Kunden
	private final KundeModel kundeModel;
	// wird gebraucht, um die Grundriss-Auswahl 2.3 und 2.6 zu kennen
	private final GrundrissDAO grundrissDAO = new GrundrissDAO();

	/**
	 * erzeugt ein ControlObjekt inklusive View-Objekt zum Fenster fuer die
	 * Sonderwuensche zu Heizungen.
	 * @param kundeModel, KundeModel, das Model-Objekt des Grundfensters
	 */
	public HeizungenControl(KundeModel kundeModel) {
		this.kundeModel = kundeModel;

		Stage stageHeizungen = new Stage();
		stageHeizungen.initModality(Modality.APPLICATION_MODAL);
		this.heizungenView = new HeizungenView(this, stageHeizungen);
	}

	/**
	 * macht das HeizungenView-Objekt sichtbar.
	 */
	public void oeffneHeizungenView() {
		this.heizungenView.oeffneHeizungenView();
	}

	/**
	 * gibt heraus, ob das Haus des aktuellen Kunden ein Dachgeschoss hat.
	 * Haeuser ohne DG: 1, 6, 7, 14, 15, 24 (wie in KundeView und GrundrissControl).
	 * @return boolean, true, falls das Haus ein Dachgeschoss hat
	 */
	boolean hatDachgeschoss() {
		int nr = aktuellerKunde().getHausnummer();
		return nr != 1 && nr != 6 && nr != 7 && nr != 14 && nr != 15 && nr != 24;
	}

	/**
	 * liest die gespeicherte Grundriss-Auswahl des aktuellen Kunden.
	 * @return int[], Nummern der ausgesuchten Grundriss-Sonderwuensche (1 bis 6)
	 * @throws SQLException, Fehler beim Lesen aus der Datenbank
	 */
	int[] leseGrundrissAuswahl() throws SQLException {
		return grundrissDAO.ladeAuswahl(aktuellerKunde().getHausnummer());
	}

	/**
	 * prueft die Auswahl mit dem HeizungenValidator.
	 * @param auswahl Map, Sonderwunschnummer (1 bis 5) und Anzahl
	 * @param hatGrundriss23 boolean, true, falls 2.3 ausgesucht wurde
	 * @param hatGrundriss26 boolean, true, falls 2.6 ausgesucht wurde
	 * @return List<String>, Fehlermeldungen, leer bei gueltiger Auswahl
	 */
	List<String> pruefeAuswahl(Map<Integer, Integer> auswahl,
			boolean hatGrundriss23, boolean hatGrundriss26) {
		return HeizungenValidator.pruefe(auswahl, hatDachgeschoss(),
			hatGrundriss23, hatGrundriss26);
	}

	/**
	 * speichert die Auswahl in der Datenbank.
	 * TODO: Aufgabe "Heizungen speichern und anzeigen" (Yamen).
	 * Hier den Aufruf des HeizungenDAO einsetzen, sobald es fertig ist, z. B.
	 * new HeizungenDAO().speichereAuswahl(aktuellerKunde().getHausnummer(), auswahl);
	 * @param auswahl Map, Sonderwunschnummer (1 bis 5) und Anzahl
	 * @throws Exception, Speichern ist (noch) nicht moeglich
	 */
	void speichereSonderwuensche(Map<Integer, Integer> auswahl) throws Exception {
		throw new UnsupportedOperationException(
			"Die Auswahl ist gültig, das Speichern in der Datenbank "
			+ "ist aber noch nicht umgesetzt.");
	}

	// liefert den aktuellen Kunden, die Maske wird nur mit Kunde geoeffnet
	private Kunde aktuellerKunde() {
		Kunde kunde = kundeModel.getKunde();
		if (kunde == null) {
			throw new IllegalStateException("Kein Kunde ausgewählt.");
		}
		return kunde;
	}
}
