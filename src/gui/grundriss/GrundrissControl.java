package gui.grundriss;

import java.sql.SQLException;

import business.grundriss.GrundrissDAO;
import business.grundriss.GrundrissValidator;
import business.kunde.Kunde;
import business.kunde.KundeModel;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu den Grundriss-Varianten
 * kontrolliert.
 */
public final class GrundrissControl {
	
	// das View-Objekt des Grundriss-Fensters
	private GrundrissView grundrissView;
	private final KundeModel kundeModel;
	private final GrundrissDAO grundrissDAO = new GrundrissDAO();

	/**
	 * erzeugt ein ControlObjekt inklusive View-Objekt und Model-Objekt zum 
	 * Fenster fuer die Sonderwuensche zum Grundriss.
	 * @param grundrissStage, Stage fuer das View-Objekt zu den Sonderwuenschen zum Grundriss
	 */
	public GrundrissControl(KundeModel kundeModel){ 
		this.kundeModel = kundeModel; 

	   	Stage stageGrundriss = new Stage();
    	stageGrundriss.initModality(Modality.APPLICATION_MODAL);
    	this.grundrissView = new GrundrissView(this, stageGrundriss);
	}
	    
	/**
	 * macht das GrundrissView-Objekt sichtbar.
	 */
	public void oeffneGrundrissView(){ 
		this.grundrissView.oeffneGrundrissView();
	}

	int[] leseGrundrissSonderwuensche() throws SQLException {
		return grundrissDAO.ladeAuswahl(kundeModel.getKunde().getHausnummer());
	}

	void speichereGrundrissSonderwuensche(int[] auswahl) throws SQLException {
		grundrissDAO.speichereAuswahl(kundeModel.getKunde().getHausnummer(), auswahl);
	}
	
	public boolean pruefeKonstellationSonderwuensche(int[] ausgewaehlteSw) {

    Kunde kunde = this.kundeModel.getKunde();

    if (kunde == null) {
        return false;
    }

    int hausnummer = kunde.getHausnummer();

    if (hausnummer < 1 || hausnummer > 24) {
        return false;
    }

    boolean hatDachgeschoss =
            hausnummer != 1 &&
            hausnummer != 6 &&
            hausnummer != 7 &&
            hausnummer != 14 &&
            hausnummer != 15 &&
            hausnummer != 24;

    return GrundrissValidator.istGueltig(
            ausgewaehlteSw, hatDachgeschoss);
	}
}
