package business.fensteraussentueren;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasse, welche die Auswahl der Sonderwuensche zu Fenstern und Aussentueren
 * prueft (Pflichtenheftfunktion /F31/).
 * Die Sonderwuensche werden ueber ihre Nummer angegeben (1 = Sonderwunsch 3.1,
 * 2 = 3.2 usw.). Gepruefte Bedingungen:
 * 3.2 geht nur, wenn ein Dachgeschoss (DG) vorhanden ist.
 * 3.7 geht nur, wenn 3.4 ausgesucht wurde.
 * 3.8 geht nur, wenn 3.5 ausgesucht wurde.
 * 3.9 geht nur, wenn 3.6 ausgesucht wurde.
 * Eine leere Auswahl ist erlaubt.
 */
public final class FensterAussentuerenValidator {

	/** Schiebetuer im EG zur Terrasse (3.1) */
	public static final int SCHIEBETUER_EG = 1;
	/** Schiebetuer im DG zur Dachterrasse (3.2) */
	public static final int SCHIEBETUER_DG = 2;
	/** Erhoehter Einbruchschutz an der Haustuer (3.3) */
	public static final int EINBRUCHSCHUTZ = 3;
	/** Vorbereitung fuer elektrische Antriebe der Rolllaeden im EG (3.4) */
	public static final int VORBEREITUNG_ROLLLADEN_EG = 4;
	/** Vorbereitung fuer elektrische Antriebe der Rolllaeden im OG (3.5) */
	public static final int VORBEREITUNG_ROLLLADEN_OG = 5;
	/** Vorbereitung fuer elektrische Antriebe der Rolllaeden im DG (3.6) */
	public static final int VORBEREITUNG_ROLLLADEN_DG = 6;
	/** Elektrische Rolllaeden im EG (3.7) */
	public static final int ROLLLADEN_EG = 7;
	/** Elektrische Rolllaeden im OG (3.8) */
	public static final int ROLLLADEN_OG = 8;
	/** Elektrische Rolllaeden im DG (3.9) */
	public static final int ROLLLADEN_DG = 9;

	// Hilfsklasse, es werden keine Objekte erzeugt
	private FensterAussentuerenValidator() {
		super();
	}

	/**
	 * prueft die ausgesuchten Sonderwuensche zu Fenstern und Aussentueren.
	 * @param ausgewaehlteSw int[], enthaelt die Nummern der ausgesuchten
	 *        Sonderwuensche (1 bis 9). Null ist wie eine leere Auswahl.
	 * @param hatDachgeschoss boolean, true, falls das Haus ein Dachgeschoss hat
	 * @return List<String>, enthaelt die Fehlermeldungen. Ist die Liste leer,
	 *         ist die Auswahl gueltig.
	 */
	public static List<String> pruefe(int[] ausgewaehlteSw, boolean hatDachgeschoss) {
		List<String> fehler = new ArrayList<String>();
		boolean[] gewaehlt = new boolean[ROLLLADEN_DG + 1];

		if (ausgewaehlteSw != null) {
			for (int nummer : ausgewaehlteSw) {
				if (nummer < SCHIEBETUER_EG || nummer > ROLLLADEN_DG) {
					fehler.add("Der Sonderwunsch 3." + nummer + " gibt es nicht.");
				} else {
					gewaehlt[nummer] = true;
				}
			}
		}

		if (gewaehlt[SCHIEBETUER_DG] && !hatDachgeschoss) {
			fehler.add("Die Schiebetuer im DG (3.2) geht nur bei Haeusern mit Dachgeschoss.");
		}
		pruefeVoraussetzung(fehler, gewaehlt, ROLLLADEN_EG, VORBEREITUNG_ROLLLADEN_EG);
		pruefeVoraussetzung(fehler, gewaehlt, ROLLLADEN_OG, VORBEREITUNG_ROLLLADEN_OG);
		pruefeVoraussetzung(fehler, gewaehlt, ROLLLADEN_DG, VORBEREITUNG_ROLLLADEN_DG);
		return fehler;
	}

	/**
	 * prueft, ob die Auswahl gueltig ist.
	 * @param ausgewaehlteSw int[], Nummern der ausgesuchten Sonderwuensche
	 * @param hatDachgeschoss boolean, true, falls das Haus ein Dachgeschoss hat
	 * @return boolean, true, falls die Auswahl gueltig ist
	 */
	public static boolean istGueltig(int[] ausgewaehlteSw, boolean hatDachgeschoss) {
		return pruefe(ausgewaehlteSw, hatDachgeschoss).isEmpty();
	}

	// Sonderwunsch "wunsch" geht nur, wenn "voraussetzung" auch ausgesucht wurde
	private static void pruefeVoraussetzung(List<String> fehler, boolean[] gewaehlt,
			int wunsch, int voraussetzung) {
		if (gewaehlt[wunsch] && !gewaehlt[voraussetzung]) {
			fehler.add("Der Sonderwunsch 3." + wunsch + " geht nur, wenn auch 3."
				+ voraussetzung + " ausgesucht wurde.");
		}
	}
}
