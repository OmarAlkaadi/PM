package business.kunde;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasse, welche die Eingaben zu einem Kunden prueft (Pflichtenheftfunktion /F10/).
 * Gepruefte Bedingungen:
 * 1.1 Der Nachname muss vorhanden sein.
 * 1.2 Telefonnummer oder E-Mail-Adresse muessen vorhanden sein. Die Telefonnummer
 *     darf nur aus Ziffern sowie + und / bestehen und muss mindestens eine
 *     Ziffer enthalten, die E-Mail-Adresse muss ein @ enthalten.
 * 1.3 Die Plannummer des Hauses muss zwischen 1 und 24 liegen.
 * 1.4 Die Kundennummer muss vorhanden sein und nur aus Ziffern bestehen
 *     (Absprache mit dem Product Owner). Die Eindeutigkeit kann hier nicht
 *     geprueft werden, sie wird ueber die Datenbank sichergestellt.
 * 1.5 Die Texte duerfen nicht laenger sein als die Spalten der Tabelle Kunde.
 * 1.6 Vorname und Nachname duerfen keine Ziffern enthalten.
 */
public final class KundeValidator {

	/** kleinste erlaubte Plannummer */
	public static final int MIN_PLANNUMMER = 1;
	/** groesste erlaubte Plannummer */
	public static final int MAX_PLANNUMMER = 24;
	/** groesste erlaubte Laenge der Kundennummer (Spalte VARCHAR(20)) */
	public static final int MAX_LAENGE_KUNDENNUMMER = 20;
	/** groesste erlaubte Laenge der uebrigen Texte (Spalten VARCHAR(45)) */
	public static final int MAX_LAENGE_TEXT = 45;

	// Hilfsklasse, es werden keine Objekte erzeugt
	private KundeValidator() {
		super();
	}

	/**
	 * prueft die Daten eines Kunden.
	 * @param kunde Kunde-Objekt, dessen Daten zu pruefen sind
	 * @return List<String>, enthaelt die Fehlermeldungen. Ist die Liste leer,
	 *         sind alle Daten gueltig.
	 */
	public static List<String> pruefe(Kunde kunde) {
		List<String> fehler = new ArrayList<String>();
		if (kunde == null) {
			fehler.add("Es wurden keine Kundendaten angegeben.");
			return fehler;
		}

		// 1.3 Plannummer
		int nummer = kunde.getHausnummer();
		if (nummer < MIN_PLANNUMMER || nummer > MAX_PLANNUMMER) {
			fehler.add("Die Plannummer muss zwischen " + MIN_PLANNUMMER
				+ " und " + MAX_PLANNUMMER + " liegen.");
		}

		// 1.4 Kundennummer
		if (istLeer(kunde.getKundennummer())) {
			fehler.add("Die Kundennummer muss angegeben werden.");
		} else if (!bestehtNurAusZiffern(kunde.getKundennummer().trim())) {
			fehler.add("Die Kundennummer darf nur aus Ziffern bestehen.");
		}

		// 1.1 Nachname
		if (istLeer(kunde.getNachname())) {
			fehler.add("Der Nachname muss angegeben werden.");
		}

		// 1.6 keine Ziffern in Vorname und Nachname
		if (enthaeltZiffer(kunde.getVorname())) {
			fehler.add("Der Vorname darf keine Ziffern enthalten.");
		}
		if (enthaeltZiffer(kunde.getNachname())) {
			fehler.add("Der Nachname darf keine Ziffern enthalten.");
		}

		// 1.2 Telefonnummer oder E-Mail-Adresse
		boolean telefonVorhanden = !istLeer(kunde.getTelefonnummer());
		boolean emailVorhanden = !istLeer(kunde.getEmail());
		if (!telefonVorhanden && !emailVorhanden) {
			fehler.add("Telefonnummer oder E-Mail-Adresse muss angegeben werden.");
		}
		if (telefonVorhanden && !istGueltigeTelefonnummer(kunde.getTelefonnummer().trim())) {
			fehler.add("Die Telefonnummer darf nur aus Ziffern sowie + und / bestehen.");
		}
		if (emailVorhanden && !kunde.getEmail().contains("@")) {
			fehler.add("Die E-Mail-Adresse muss ein @ enthalten.");
		}
		if (enthaeltUngueltigeZeichen(kunde.getKundennummer()) ||
				enthaeltUngueltigeZeichen(kunde.getVorname()) ||
				enthaeltUngueltigeZeichen(kunde.getNachname()) ||
				enthaeltUngueltigeZeichen(kunde.getTelefonnummer()) ||
				enthaeltUngueltigeZeichen(kunde.getEmail())) {
			fehler.add("Semikolons, Anführungszeichen und Zeilenumbrüche sind in Kundendaten nicht erlaubt.");
		}

		// 1.5 Laengen
		pruefeLaenge(fehler, "Die Kundennummer", kunde.getKundennummer(), MAX_LAENGE_KUNDENNUMMER);
		pruefeLaenge(fehler, "Der Vorname", kunde.getVorname(), MAX_LAENGE_TEXT);
		pruefeLaenge(fehler, "Der Nachname", kunde.getNachname(), MAX_LAENGE_TEXT);
		pruefeLaenge(fehler, "Die Telefonnummer", kunde.getTelefonnummer(), MAX_LAENGE_TEXT);
		pruefeLaenge(fehler, "Die E-Mail-Adresse", kunde.getEmail(), MAX_LAENGE_TEXT);
		return fehler;
	}

	// meldet einen Fehler, falls der Text laenger als erlaubt ist
	private static void pruefeLaenge(List<String> fehler, String feld, String wert, int maximum) {
		if (wert != null && wert.trim().length() > maximum) {
			fehler.add(feld + " darf hoechstens " + maximum + " Zeichen lang sein.");
		}
	}

	/**
	 * prueft, ob die Daten eines Kunden gueltig sind.
	 * @param kunde Kunde-Objekt, dessen Daten zu pruefen sind
	 * @return boolean, true, falls alle Daten gueltig sind
	 */
	public static boolean istGueltig(Kunde kunde) {
		return pruefe(kunde).isEmpty();
	}

	// Die CSV-Datei verwendet Semikolons als Trenner und eine Zeile pro Kunde.
	private static boolean enthaeltUngueltigeZeichen(String wert) {
		return wert != null &&
			(wert.contains(";") || wert.contains("\"") ||
			 wert.contains("\n") || wert.contains("\r"));
	}

	// ein Text ist leer, falls er null ist oder nur aus Leerzeichen besteht
	private static boolean istLeer(String text) {
		return text == null || text.trim().isEmpty();
	}

	// Character.isDigit wird nicht benutzt, da es auch Ziffern anderer Schriften erlaubt
	private static boolean bestehtNurAusZiffern(String text) {
		for (int i = 0; i < text.length(); i++) {
			char zeichen = text.charAt(i);
			if (zeichen < '0' || zeichen > '9') {
				return false;
			}
		}
		return true;
	}

	// Eine Telefonnummer besteht aus Ziffern sowie + und / und hat mindestens eine Ziffer.
	private static boolean istGueltigeTelefonnummer(String text) {
		boolean hatZiffer = false;
		for (int i = 0; i < text.length(); i++) {
			char zeichen = text.charAt(i);
			if (zeichen >= '0' && zeichen <= '9') {
				hatZiffer = true;
			} else if (zeichen != '+' && zeichen != '/') {
				return false;
			}
		}
		return hatZiffer;
	}

	// prueft auch Ziffern anderer Schriften (z. B. arabische Ziffern)
	private static boolean enthaeltZiffer(String text) {
		if (text == null) {
			return false;
		}
		for (int i = 0; i < text.length(); i++) {
			if (Character.isDigit(text.charAt(i))) {
				return true;
			}
		}
		return false;
	}
}
