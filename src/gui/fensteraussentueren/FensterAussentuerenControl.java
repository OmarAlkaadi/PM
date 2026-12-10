
package gui.fensteraussentueren;

import business.fensteraussentueren.FensterAussentuerenDAO;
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
}
