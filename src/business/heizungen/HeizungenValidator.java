package business.heizungen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Klasse, welche die Auswahl der Sonderwuensche zu Heizungen prueft
 * (Pflichtenheftfunktion /F51/).
 * Die Sonderwuensche werden ueber ihre Nummer angegeben (1 = Sonderwunsch 5.1,
 * 2 = 5.2 usw.). Zu jeder Nummer gehoert die Anzahl. Bei 5.4 und 5.5 ist die
 * Anzahl egal, diese Sonderwuensche gibt es nur einmal.
 * Gepruefte Bedingungen:
 * 5.1: Anzahl x der zusaetzlichen Heizkoerper zwischen 1 und 5.
 * 5.2: Anzahl z der glatten Heizkoerper zwischen 1 und y + x
 *      (y = vorhandene Heizkoerper, x = zusaetzliche Heizkoerper aus 5.1).
 * 5.3: 1 bis 2 Handtuchheizkoerper, zwei nur mit DG und Grundriss 2.6.
 * 5.4: nur bei Haeusern ohne DG.
 * 5.5: nur bei Haeusern mit DG.
 * Eine leere Auswahl ist erlaubt.
 */
public final class HeizungenValidator {

	/** Zusaetzlicher Standard-Heizkoerper (5.1) */
	public static final int ZUSAETZLICHER_HEIZKOERPER = 1;
	/** Heizkoerper mit glatter Oberflaeche (5.2) */
	public static final int GLATTER_HEIZKOERPER = 2;
	/** Handtuchheizkoerper (5.3) */
	public static final int HANDTUCHHEIZKOERPER = 3;
	/** Fussbodenheizung ohne DG (5.4) */
	public static final int FUSSBODENHEIZUNG_OHNE_DG = 4;
	/** Fussbodenheizung mit DG (5.5) */
	public static final int FUSSBODENHEIZUNG_MIT_DG = 5;

	/** groesste Anzahl zusaetzlicher Heizkoerper (5.1) */
	public static final int MAX_ZUSAETZLICHE_HEIZKOERPER = 5;

	// Hilfsklasse, es werden keine Objekte erzeugt
	private HeizungenValidator() {
		super();
	}

	/**
	 * berechnet die Anzahl der Heizkoerper, die schon im Haus vorhanden sind.
	 * Keller: 1 mit DG, 2 ohne DG. EG: 2. OG: 3 mit Grundriss 2.3, sonst 4.
	 * DG: 3 mit Grundriss 2.6, sonst 2, ohne DG 0.
	 * @param hatDachgeschoss boolean, true, falls das Haus ein Dachgeschoss hat
	 * @param hatGrundriss23 boolean, true, falls der Sonderwunsch 2.3 ausgesucht wurde
	 * @param hatGrundriss26 boolean, true, falls der Sonderwunsch 2.6 ausgesucht wurde
	 * @return int, Anzahl der vorhandenen Heizkoerper
	 */
	public static int anzahlVorhandeneHeizkoerper(boolean hatDachgeschoss,
			boolean hatGrundriss23, boolean hatGrundriss26) {
		int keller = hatDachgeschoss ? 1 : 2;
		int erdgeschoss = 2;
		int obergeschoss = hatGrundriss23 ? 3 : 4;
		int dachgeschoss = 0;
		if (hatDachgeschoss) {
			dachgeschoss = hatGrundriss26 ? 3 : 2;
		}
		return keller + erdgeschoss + obergeschoss + dachgeschoss;
	}

	/**
	 * prueft die ausgesuchten Sonderwuensche zu Heizungen.
	 * @param auswahl Map, enthaelt zu jeder ausgesuchten Sonderwunschnummer
	 *        (1 bis 5) die Anzahl. Null ist wie eine leere Auswahl.
	 * @param hatDachgeschoss boolean, true, falls das Haus ein Dachgeschoss hat
	 * @param hatGrundriss23 boolean, true, falls der Sonderwunsch 2.3 ausgesucht wurde
	 * @param hatGrundriss26 boolean, true, falls der Sonderwunsch 2.6 ausgesucht wurde
	 * @return List<String>, enthaelt die Fehlermeldungen. Ist die Liste leer,
	 *         ist die Auswahl gueltig.
	 */
	public static List<String> pruefe(Map<Integer, Integer> auswahl,
			boolean hatDachgeschoss, boolean hatGrundriss23, boolean hatGrundriss26) {
		List<String> fehler = new ArrayList<String>();
		if (auswahl == null) {
			return fehler;
		}

		for (Integer nummer : auswahl.keySet()) {
			if (nummer == null || nummer < ZUSAETZLICHER_HEIZKOERPER
					|| nummer > FUSSBODENHEIZUNG_MIT_DG) {
				fehler.add("Der Sonderwunsch 5." + nummer + " gibt es nicht.");
			}
		}

		// 5.1: Anzahl zwischen 1 und 5
		int zusaetzliche = 0;
		if (auswahl.containsKey(ZUSAETZLICHER_HEIZKOERPER)) {
			zusaetzliche = anzahl(auswahl, ZUSAETZLICHER_HEIZKOERPER);
			if (zusaetzliche < 1 || zusaetzliche > MAX_ZUSAETZLICHE_HEIZKOERPER) {
				fehler.add("Bei 5.1 muss die Anzahl der zusaetzlichen Heizkoerper "
					+ "zwischen 1 und " + MAX_ZUSAETZLICHE_HEIZKOERPER + " liegen.");
			}
			zusaetzliche = Math.max(zusaetzliche, 0);
		}

		// 5.2: Anzahl zwischen 1 und (vorhandene + zusaetzliche Heizkoerper)
		if (auswahl.containsKey(GLATTER_HEIZKOERPER)) {
			int vorhanden = anzahlVorhandeneHeizkoerper(
				hatDachgeschoss, hatGrundriss23, hatGrundriss26);
			int hoechstens = vorhanden + zusaetzliche;
			int glatte = anzahl(auswahl, GLATTER_HEIZKOERPER);
			if (glatte < 1 || glatte > hoechstens) {
				fehler.add("Bei 5.2 muss die Anzahl der glatten Heizkoerper zwischen 1 und "
					+ hoechstens + " liegen (vorhanden: " + vorhanden
					+ ", zusaetzlich: " + zusaetzliche + ").");
			}
		}

		// 5.3: 1 bis 2 Handtuchheizkoerper, zwei nur mit DG und Grundriss 2.6
		if (auswahl.containsKey(HANDTUCHHEIZKOERPER)) {
			int hoechstens = (hatDachgeschoss && hatGrundriss26) ? 2 : 1;
			int handtuch = anzahl(auswahl, HANDTUCHHEIZKOERPER);
			if (handtuch < 1 || handtuch > hoechstens) {
				fehler.add("Bei 5.3 muss die Anzahl der Handtuchheizkoerper zwischen 1 und "
					+ hoechstens + " liegen (zwei gehen nur mit Dachgeschoss und 2.6).");
			}
		}

		// 5.4 nur ohne DG, 5.5 nur mit DG
		if (auswahl.containsKey(FUSSBODENHEIZUNG_OHNE_DG) && hatDachgeschoss) {
			fehler.add("Die Fussbodenheizung ohne DG (5.4) geht nur bei Haeusern ohne Dachgeschoss.");
		}
		if (auswahl.containsKey(FUSSBODENHEIZUNG_MIT_DG) && !hatDachgeschoss) {
			fehler.add("Die Fussbodenheizung mit DG (5.5) geht nur bei Haeusern mit Dachgeschoss.");
		}
		return fehler;
	}

	/**
	 * prueft, ob die Auswahl gueltig ist.
	 * @param auswahl Map, Sonderwunschnummer (1 bis 5) und Anzahl
	 * @param hatDachgeschoss boolean, true, falls das Haus ein Dachgeschoss hat
	 * @param hatGrundriss23 boolean, true, falls der Sonderwunsch 2.3 ausgesucht wurde
	 * @param hatGrundriss26 boolean, true, falls der Sonderwunsch 2.6 ausgesucht wurde
	 * @return boolean, true, falls die Auswahl gueltig ist
	 */
	public static boolean istGueltig(Map<Integer, Integer> auswahl,
			boolean hatDachgeschoss, boolean hatGrundriss23, boolean hatGrundriss26) {
		return pruefe(auswahl, hatDachgeschoss, hatGrundriss23, hatGrundriss26).isEmpty();
	}

	// liefert die Anzahl zu einer Nummer, eine fehlende Anzahl (null) zaehlt als 0
	private static int anzahl(Map<Integer, Integer> auswahl, int nummer) {
		Integer wert = auswahl.get(nummer);
		return wert == null ? 0 : wert;
	}
}
