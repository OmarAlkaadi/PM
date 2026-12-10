
package gui.fensteraussentueren;

import java.util.ArrayList;
import java.util.List;

import business.fensteraussentueren.FensterAussentuerenDAO;
import business.fensteraussentueren.FensterAussentuerenValidator;
import business.kunde.KundeModel;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class FensterAussentuerenControl {

    private FensterAussentuerenView fensterAussentuerenView;
    private KundeModel kundeModel;

    public FensterAussentuerenControl(KundeModel kundeModel) {
        Stage stageFensterAussentueren = new Stage();

        this.kundeModel = kundeModel;

        stageFensterAussentueren.initModality(Modality.APPLICATION_MODAL);

        this.fensterAussentuerenView =
            new FensterAussentuerenView(this, stageFensterAussentueren);
    }

    public void oeffneFensterAussentuerenView() {
        this.fensterAussentuerenView.oeffneFensterAussentuerenView();
    }

    public void speichereSonderwuensche(boolean[] auswahl)
            throws Exception {

        if (kundeModel.getKunde() == null) {
            throw new Exception("Kein Kunde ausgewählt.");
        }

        // Auswahl vor dem Speichern pruefen (/F31/)
        List<String> fehler = pruefeAuswahl(auswahl);
        if (!fehler.isEmpty()) {
            throw new Exception(String.join("\n", fehler));
        }

        FensterAussentuerenDAO dao = new FensterAussentuerenDAO();

        dao.speichereAuswahl(
            kundeModel.getKunde().getHausnummer(),
            auswahl
        );
    }
    public boolean[] ladeSonderwuensche() throws Exception {

        if (kundeModel.getKunde() == null) {
            throw new Exception("Kein Kunde ausgewählt.");
        }

        FensterAussentuerenDAO dao = new FensterAussentuerenDAO();

        return dao.ladeAuswahl(
            kundeModel.getKunde().getHausnummer()
        );
    }

    /**
     * prueft die Auswahl mit dem FensterAussentuerenValidator.
     * @param auswahl boolean[], Index 0 = Sonderwunsch 3.1, Index 8 = 3.9
     * @return List<String>, Fehlermeldungen, leer bei gueltiger Auswahl
     */
    public List<String> pruefeAuswahl(boolean[] auswahl) {
        List<Integer> nummern = new ArrayList<>();
        for (int i = 0; i < auswahl.length; i++) {
            if (auswahl[i]) {
                nummern.add(i + 1);
            }
        }
        int[] ausgewaehlteSw = nummern.stream().mapToInt(Integer::intValue).toArray();

        return FensterAussentuerenValidator.pruefe(ausgewaehlteSw,
            hatDachgeschoss(kundeModel.getKunde().getHausnummer()));
    }

    // Die Haeuser 1, 6, 7, 14, 15 und 24 haben kein Dachgeschoss
    private boolean hatDachgeschoss(int hausnummer) {
        return hausnummer != 1 && hausnummer != 6 && hausnummer != 7
            && hausnummer != 14 && hausnummer != 15 && hausnummer != 24;
    }
}
