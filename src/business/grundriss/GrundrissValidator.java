package business.grundriss;

import java.util.ArrayList;
import java.util.List;

public final class GrundrissValidator {

    public static final int WAND_KUECHE = 1;
    public static final int TUER_IN_WAND = 2;
    public static final int GROSSES_ZIMMER_OG = 3;
    public static final int TREPPENRAUM_DG = 4;
    public static final int BAD_VORBEREITUNG_DG = 5;
    public static final int BAD_AUSFUEHRUNG_DG = 6;

    private GrundrissValidator() {
    }

    public static List<String> pruefe(
            int[] ausgewaehlteSw, boolean hatDachgeschoss) {

        List<String> fehler = new ArrayList<>();
        boolean[] gewaehlt = new boolean[7];

        if (ausgewaehlteSw != null) {
            for (int nummer : ausgewaehlteSw) {
                if (nummer < 1 || nummer > 6) {
                    fehler.add("Der Sonderwunsch 2." + nummer
                            + " existiert nicht.");
                } else {
                    gewaehlt[nummer] = true;
                }
            }
        }

        // 2.2 setzt 2.1 voraus
        if (gewaehlt[TUER_IN_WAND] && !gewaehlt[WAND_KUECHE]) {
            fehler.add("2.2 ist nur mit 2.1 moeglich.");
        }

        // 2.4 setzt ein Dachgeschoss voraus
        if (gewaehlt[TREPPENRAUM_DG] && !hatDachgeschoss) {
            fehler.add("2.4 ist nur mit Dachgeschoss moeglich.");
        }

        // 2.5 setzt ein Dachgeschoss voraus
        if (gewaehlt[BAD_VORBEREITUNG_DG] && !hatDachgeschoss) {
            fehler.add("2.5 ist nur mit Dachgeschoss moeglich.");
        }

        // 2.6 setzt ein Dachgeschoss voraus
        if (gewaehlt[BAD_AUSFUEHRUNG_DG] && !hatDachgeschoss) {
            fehler.add("2.6 ist nur mit Dachgeschoss moeglich.");
        }

        // 2.6 setzt 2.5 voraus
        if (gewaehlt[BAD_AUSFUEHRUNG_DG]
                && !gewaehlt[BAD_VORBEREITUNG_DG]) {
            fehler.add("2.6 ist nur mit 2.5 moeglich.");
        }

        return fehler;
    }

    public static boolean istGueltig(
            int[] ausgewaehlteSw, boolean hatDachgeschoss) {

        return pruefe(ausgewaehlteSw, hatDachgeschoss).isEmpty();
    }
}