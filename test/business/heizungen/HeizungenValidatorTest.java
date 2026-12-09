package business.heizungen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Komponententests zu der Klasse HeizungenValidator
 * (Pflichtenheftfunktion /F51/).
 */
class HeizungenValidatorTest {

	private static final boolean MIT_DG = true;
	private static final boolean OHNE_DG = false;
	private static final boolean MIT_2_3 = true;
	private static final boolean OHNE_2_3 = false;
	private static final boolean MIT_2_6 = true;
	private static final boolean OHNE_2_6 = false;

	// baut die Auswahl aus Paaren: Nummer, Anzahl, Nummer, Anzahl ...
	private static Map<Integer, Integer> auswahl(int... nummerUndAnzahl) {
		Map<Integer, Integer> map = new HashMap<Integer, Integer>();
		for (int i = 0; i < nummerUndAnzahl.length; i += 2) {
			map.put(nummerUndAnzahl[i], nummerUndAnzahl[i + 1]);
		}
		return map;
	}

	// Haus mit DG, ohne 2.3 und ohne 2.6
	private static boolean gueltigMitDg(Map<Integer, Integer> auswahl) {
		return HeizungenValidator.istGueltig(auswahl, MIT_DG, OHNE_2_3, OHNE_2_6);
	}

	// Haus ohne DG, ohne 2.3
	private static boolean gueltigOhneDg(Map<Integer, Integer> auswahl) {
		return HeizungenValidator.istGueltig(auswahl, OHNE_DG, OHNE_2_3, OHNE_2_6);
	}

	// ---- vorhandene Heizkoerper ----

	@Test
	void vorhandeneHeizkoerperOhneDg() {
		// Keller 2 + EG 2 + OG 4 = 8
		assertEquals(8, HeizungenValidator.anzahlVorhandeneHeizkoerper(OHNE_DG, OHNE_2_3, OHNE_2_6));
		// mit 2.3: OG nur 3
		assertEquals(7, HeizungenValidator.anzahlVorhandeneHeizkoerper(OHNE_DG, MIT_2_3, OHNE_2_6));
	}

	@Test
	void vorhandeneHeizkoerperMitDg() {
		// Keller 1 + EG 2 + OG 4 + DG 2 = 9
		assertEquals(9, HeizungenValidator.anzahlVorhandeneHeizkoerper(MIT_DG, OHNE_2_3, OHNE_2_6));
		// mit 2.6: DG 3
		assertEquals(10, HeizungenValidator.anzahlVorhandeneHeizkoerper(MIT_DG, OHNE_2_3, MIT_2_6));
		// mit 2.3: OG 3
		assertEquals(8, HeizungenValidator.anzahlVorhandeneHeizkoerper(MIT_DG, MIT_2_3, OHNE_2_6));
		// mit 2.3 und 2.6: Keller 1 + EG 2 + OG 3 + DG 3 = 9
		assertEquals(9, HeizungenValidator.anzahlVorhandeneHeizkoerper(MIT_DG, MIT_2_3, MIT_2_6));
	}

	@Test
	void grundriss26ZaehltOhneDgNicht() {
		assertEquals(
			HeizungenValidator.anzahlVorhandeneHeizkoerper(OHNE_DG, OHNE_2_3, OHNE_2_6),
			HeizungenValidator.anzahlVorhandeneHeizkoerper(OHNE_DG, OHNE_2_3, MIT_2_6));
	}

	// ---- leere Auswahl ----

	@Test
	void leereAuswahlIstGueltig() {
		assertTrue(gueltigMitDg(auswahl()));
		assertTrue(gueltigOhneDg(auswahl()));
	}

	@Test
	void nullIstWieEineLeereAuswahl() {
		assertTrue(HeizungenValidator.istGueltig(null, MIT_DG, OHNE_2_3, OHNE_2_6));
	}

	// ---- 5.1 zusaetzliche Heizkoerper ----

	@Test
	void zusaetzlicheHeizkoerperVonEinsBisFuenfSindGueltig() {
		for (int x = 1; x <= 5; x++) {
			assertTrue(gueltigMitDg(auswahl(1, x)), "Anzahl " + x);
			assertTrue(gueltigOhneDg(auswahl(1, x)), "Anzahl " + x);
		}
	}

	@Test
	void zusaetzlicheHeizkoerperNullWirdAbgelehnt() {
		assertFalse(gueltigMitDg(auswahl(1, 0)));
	}

	@Test
	void zusaetzlicheHeizkoerperNegativWirdAbgelehnt() {
		assertFalse(gueltigMitDg(auswahl(1, -1)));
	}

	@Test
	void zusaetzlicheHeizkoerperMehrAlsFuenfWerdenAbgelehnt() {
		assertFalse(gueltigMitDg(auswahl(1, 6)));
		assertFalse(gueltigOhneDg(auswahl(1, 100)));
	}

	// ---- 5.2 glatte Heizkoerper ----

	@Test
	void glatteHeizkoerperBisZurAnzahlDerVorhandenenSindGueltig() {
		// Haus mit DG ohne 2.3 und 2.6 hat 9 vorhandene Heizkoerper
		assertTrue(gueltigMitDg(auswahl(2, 1)));
		assertTrue(gueltigMitDg(auswahl(2, 9)));
		assertFalse(gueltigMitDg(auswahl(2, 10)));
	}

	@Test
	void glatteHeizkoerperNullWirdAbgelehnt() {
		assertFalse(gueltigMitDg(auswahl(2, 0)));
	}

	@Test
	void zusaetzlicheHeizkoerperErhoehenDieGrenzeFuerGlatte() {
		// 9 vorhanden + 3 zusaetzliche = 12
		assertTrue(gueltigMitDg(auswahl(1, 3, 2, 12)));
		assertFalse(gueltigMitDg(auswahl(1, 3, 2, 13)));
	}

	@Test
	void ohneZusaetzlicheZaehlenNurDieVorhandenen() {
		assertFalse(gueltigMitDg(auswahl(2, 10)));
	}

	@Test
	void grenzeFuerGlatteHaengtVonGrundriss23Und26Ab() {
		// ohne DG: 8 vorhanden, mit 2.3 nur 7
		assertTrue(HeizungenValidator.istGueltig(auswahl(2, 8), OHNE_DG, OHNE_2_3, OHNE_2_6));
		assertFalse(HeizungenValidator.istGueltig(auswahl(2, 8), OHNE_DG, MIT_2_3, OHNE_2_6));
		// mit DG: 9 vorhanden, mit 2.6 sind es 10
		assertFalse(HeizungenValidator.istGueltig(auswahl(2, 10), MIT_DG, OHNE_2_3, OHNE_2_6));
		assertTrue(HeizungenValidator.istGueltig(auswahl(2, 10), MIT_DG, OHNE_2_3, MIT_2_6));
	}

	// ---- 5.3 Handtuchheizkoerper ----

	@Test
	void einHandtuchheizkoerperIstImmerMoeglich() {
		assertTrue(gueltigMitDg(auswahl(3, 1)));
		assertTrue(gueltigOhneDg(auswahl(3, 1)));
	}

	@Test
	void zweiHandtuchheizkoerperNurMitDgUndGrundriss26() {
		assertTrue(HeizungenValidator.istGueltig(auswahl(3, 2), MIT_DG, OHNE_2_3, MIT_2_6));
		// mit DG, aber ohne 2.6
		assertFalse(HeizungenValidator.istGueltig(auswahl(3, 2), MIT_DG, OHNE_2_3, OHNE_2_6));
		// ohne DG
		assertFalse(HeizungenValidator.istGueltig(auswahl(3, 2), OHNE_DG, OHNE_2_3, OHNE_2_6));
		assertFalse(HeizungenValidator.istGueltig(auswahl(3, 2), OHNE_DG, OHNE_2_3, MIT_2_6));
	}

	@Test
	void keinOderDreiHandtuchheizkoerperWerdenAbgelehnt() {
		assertFalse(HeizungenValidator.istGueltig(auswahl(3, 0), MIT_DG, OHNE_2_3, MIT_2_6));
		assertFalse(HeizungenValidator.istGueltig(auswahl(3, 3), MIT_DG, OHNE_2_3, MIT_2_6));
	}

	// ---- 5.4 und 5.5 Fussbodenheizung ----

	@Test
	void fussbodenheizungOhneDgNurBeiHausOhneDg() {
		assertTrue(gueltigOhneDg(auswahl(4, 1)));
		assertFalse(gueltigMitDg(auswahl(4, 1)));
	}

	@Test
	void fussbodenheizungMitDgNurBeiHausMitDg() {
		assertTrue(gueltigMitDg(auswahl(5, 1)));
		assertFalse(gueltigOhneDg(auswahl(5, 1)));
	}

	@Test
	void anzahlBeiFussbodenheizungIstEgal() {
		assertTrue(gueltigOhneDg(auswahl(4, 0)));
		assertTrue(gueltigMitDg(auswahl(5, 7)));
	}

	@Test
	void beideFussbodenheizungenZusammenSindNieGueltig() {
		assertFalse(gueltigMitDg(auswahl(4, 1, 5, 1)));
		assertFalse(gueltigOhneDg(auswahl(4, 1, 5, 1)));
	}

	// ---- ungueltige Nummern ----

	@Test
	void unbekannteNummernWerdenAbgelehnt() {
		assertFalse(gueltigMitDg(auswahl(0, 1)));
		assertFalse(gueltigMitDg(auswahl(6, 1)));
		assertFalse(gueltigMitDg(auswahl(-1, 1)));
	}

	// ---- Kombinationen und Meldungen ----

	@Test
	void gueltigeKombinationMitMehrerenSonderwuenschen() {
		// Haus mit DG und 2.6: 10 vorhanden, 2 zusaetzliche, 12 glatte, 2 Handtuch, Fussbodenheizung
		Map<Integer, Integer> wahl = auswahl(1, 2, 2, 12, 3, 2, 5, 1);
		assertTrue(HeizungenValidator.istGueltig(wahl, MIT_DG, OHNE_2_3, MIT_2_6));
	}

	@Test
	void mehrereFehlerWerdenAlleGemeldet() {
		// 5.1 zu viele, 5.3 zu viele, 5.4 bei Haus mit DG
		Map<Integer, Integer> wahl = auswahl(1, 6, 3, 3, 4, 1);
		assertEquals(3, HeizungenValidator.pruefe(wahl, MIT_DG, OHNE_2_3, OHNE_2_6).size());
	}

	@Test
	void gueltigeAuswahlHatKeineMeldungen() {
		assertTrue(HeizungenValidator.pruefe(auswahl(1, 2, 2, 3), MIT_DG, OHNE_2_3, OHNE_2_6).isEmpty());
	}

	@Test
	void meldungZu51NenntDieNummerUndDenBereich() {
		String meldung = HeizungenValidator.pruefe(auswahl(1, 6), MIT_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(meldung.contains("5.1"));
		assertTrue(meldung.contains("1"));
		assertTrue(meldung.contains("5"));
	}

	@Test
	void meldungZu52NenntDieHoechstzahl() {
		String meldung = HeizungenValidator.pruefe(auswahl(2, 10), MIT_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(meldung.contains("5.2"));
		assertTrue(meldung.contains("9"));
	}

	@Test
	void meldungZu53NenntDenGrundGegenZwei() {
		String meldung = HeizungenValidator.pruefe(auswahl(3, 2), MIT_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(meldung.contains("5.3"));
		assertTrue(meldung.contains("2.6"));
	}

	@Test
	void meldungZuFussbodenheizungNenntDachgeschoss() {
		String ohneDg = HeizungenValidator.pruefe(auswahl(5, 1), OHNE_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(ohneDg.contains("5.5"));
		assertTrue(ohneDg.contains("Dachgeschoss"));
		String mitDg = HeizungenValidator.pruefe(auswahl(4, 1), MIT_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(mitDg.contains("5.4"));
		assertTrue(mitDg.contains("Dachgeschoss"));
	}

	@Test
	void unbekannteNummerNenntDieNummerInDerMeldung() {
		String meldung = HeizungenValidator.pruefe(auswahl(7, 1), MIT_DG, OHNE_2_3, OHNE_2_6).get(0);
		assertTrue(meldung.contains("5.7"));
	}

	// ---- alle Kombinationen ----

	// Vorhandene Heizkoerper noch einmal unabhaengig vom Validator berechnet
	private static int vorhanden(boolean dg, boolean g23, boolean g26) {
		int summe = 0;
		summe += dg ? 1 : 2;       // Keller
		summe += 2;                // EG
		summe += g23 ? 3 : 4;      // OG
		if (dg) {
			summe += g26 ? 3 : 2;  // DG
		}
		return summe;
	}

	// zaehlt die verletzten Regeln unabhaengig vom Validator
	// anzahl: -1 bedeutet "Sonderwunsch nicht ausgesucht"
	private static int erwarteteFehler(int x, int z, int t, boolean fb4, boolean fb5,
			boolean dg, boolean g23, boolean g26) {
		int fehler = 0;
		if (x != -1 && (x < 1 || x > 5)) {
			fehler++;
		}
		if (z != -1) {
			int zusaetzlich = x == -1 ? 0 : Math.max(x, 0);
			if (z < 1 || z > vorhanden(dg, g23, g26) + zusaetzlich) {
				fehler++;
			}
		}
		if (t != -1) {
			int grenze = (dg && g26) ? 2 : 1;
			if (t < 1 || t > grenze) {
				fehler++;
			}
		}
		if (fb4 && dg) {
			fehler++;
		}
		if (fb5 && !dg) {
			fehler++;
		}
		return fehler;
	}

	@Test
	void alleKombinationenFolgenDenRegeln() {
		boolean[] janein = { false, true };
		int[] xWerte = { -1, 0, 1, 3, 5, 6 };
		int[] zWerte = { -1, 0, 1, 7, 8, 9, 10, 11, 14, 15, 16 };
		int[] tWerte = { -1, 0, 1, 2, 3 };
		int geprueft = 0;
		for (boolean dg : janein) {
			for (boolean g23 : janein) {
				for (boolean g26 : janein) {
					for (int x : xWerte) {
						for (int z : zWerte) {
							for (int t : tWerte) {
								for (boolean fb4 : janein) {
									for (boolean fb5 : janein) {
										Map<Integer, Integer> wahl = new HashMap<Integer, Integer>();
										if (x != -1) {
											wahl.put(1, x);
										}
										if (z != -1) {
											wahl.put(2, z);
										}
										if (t != -1) {
											wahl.put(3, t);
										}
										if (fb4) {
											wahl.put(4, 1);
										}
										if (fb5) {
											wahl.put(5, 1);
										}
										int erwartet = erwarteteFehler(x, z, t, fb4, fb5, dg, g23, g26);
										String info = "Auswahl " + wahl + ", DG: " + dg
											+ ", 2.3: " + g23 + ", 2.6: " + g26;
										assertEquals(erwartet,
											HeizungenValidator.pruefe(wahl, dg, g23, g26).size(), info);
										assertEquals(erwartet == 0,
											HeizungenValidator.istGueltig(wahl, dg, g23, g26), info);
										geprueft++;
									}
								}
							}
						}
					}
				}
			}
		}
		assertTrue(geprueft > 10000);
	}
}
