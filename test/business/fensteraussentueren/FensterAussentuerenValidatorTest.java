package business.fensteraussentueren;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Komponententests zu der Klasse FensterAussentuerenValidator
 * (Pflichtenheftfunktion /F31/).
 */
class FensterAussentuerenValidatorTest {

	private static final boolean MIT_DG = true;
	private static final boolean OHNE_DG = false;

	// ---- gueltige Auswahlen ----

	@Test
	void leereAuswahlIstGueltig() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] {}, MIT_DG));
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] {}, OHNE_DG));
	}

	@Test
	void nullIstWieEineLeereAuswahl() {
		assertTrue(FensterAussentuerenValidator.istGueltig(null, MIT_DG));
	}

	@Test
	void sonderwuenscheOhneVoraussetzungSindImmerMoeglich() {
		// 3.1, 3.3, 3.4, 3.5, 3.6 haben keine Voraussetzung
		int[] auswahl = { 1, 3, 4, 5, 6 };
		assertTrue(FensterAussentuerenValidator.istGueltig(auswahl, MIT_DG));
		assertTrue(FensterAussentuerenValidator.istGueltig(auswahl, OHNE_DG));
	}

	@Test
	void alleSonderwuenscheBeiHausMitDgSindGueltig() {
		int[] alle = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
		assertTrue(FensterAussentuerenValidator.istGueltig(alle, MIT_DG));
	}

	@Test
	void reihenfolgeDerAuswahlIstEgal() {
		int[] auswahl = { 9, 7, 6, 4 };
		assertTrue(FensterAussentuerenValidator.istGueltig(auswahl, MIT_DG));
	}

	@Test
	void doppelteNummernWerdenToleriert() {
		int[] auswahl = { 4, 4, 7 };
		assertTrue(FensterAussentuerenValidator.istGueltig(auswahl, MIT_DG));
	}

	// ---- 3.2 Schiebetuer im DG ----

	@Test
	void schiebetuerDgBeiHausMitDgIstGueltig() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] { 2 }, MIT_DG));
	}

	@Test
	void schiebetuerDgBeiHausOhneDgWirdAbgelehnt() {
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 2 }, OHNE_DG));
	}

	// ---- 3.7 bis 3.9 elektrische Rolllaeden ----

	@Test
	void elektrischeRolllaedenEgNurMitVorbereitungEg() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] { 4, 7 }, MIT_DG));
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 7 }, MIT_DG));
	}

	@Test
	void elektrischeRolllaedenOgNurMitVorbereitungOg() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] { 5, 8 }, MIT_DG));
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 8 }, MIT_DG));
	}

	@Test
	void elektrischeRolllaedenDgNurMitVorbereitungDg() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] { 6, 9 }, MIT_DG));
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 9 }, MIT_DG));
	}

	@Test
	void vorbereitungEinesAnderenStockwerksReichtNicht() {
		// 3.7 braucht 3.4, nicht 3.5 oder 3.6
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 5, 6, 7 }, MIT_DG));
		// 3.9 braucht 3.6, nicht 3.4
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 4, 9 }, MIT_DG));
	}

	@Test
	void vorbereitungOhneElektrischeRolllaedenIstGueltig() {
		assertTrue(FensterAussentuerenValidator.istGueltig(new int[] { 4 }, MIT_DG));
	}

	// ---- ungueltige Nummern ----

	@Test
	void unbekannteNummernWerdenAbgelehnt() {
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 0 }, MIT_DG));
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { 10 }, MIT_DG));
		assertFalse(FensterAussentuerenValidator.istGueltig(new int[] { -1 }, MIT_DG));
	}

	// ---- mehrere Fehler und Meldungen ----

	@Test
	void mehrereFehlerWerdenAlleGemeldet() {
		// 3.2 ohne DG, 3.7 ohne 3.4, 3.8 ohne 3.5, 3.9 ohne 3.6
		int[] auswahl = { 2, 7, 8, 9 };
		assertEquals(4, FensterAussentuerenValidator.pruefe(auswahl, OHNE_DG).size());
	}

	@Test
	void fehlermeldungNenntDieVoraussetzung() {
		String meldung = FensterAussentuerenValidator.pruefe(new int[] { 7 }, MIT_DG).get(0);
		assertTrue(meldung.contains("3.7"));
		assertTrue(meldung.contains("3.4"));
	}

	@Test
	void gueltigeAuswahlHatKeineMeldungen() {
		assertTrue(FensterAussentuerenValidator.pruefe(new int[] { 1, 2, 4, 7 }, MIT_DG).isEmpty());
	}
}
