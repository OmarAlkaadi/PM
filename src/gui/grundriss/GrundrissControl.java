package gui.grundriss;

import java.sql.SQLException;

import business.grundriss.GrundrissDAO;
import business.grundriss.GrundrissValidator;
import business.haustyp.HaustypDAO;
import business.kunde.Kunde;
import business.kunde.KundeModel;
import javafx.stage.Modality;
import javafx.stage.Stage;

import business.grundriss.GrundrissModel;

import java.sql.SQLException;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu den Grundriss-Varianten
 * kontrolliert.
 */
public final class GrundrissControl {
	
	// das View-Objekt des Grundriss-Fensters
	private GrundrissView grundrissView;

	
	private final GrundrissModel grundrissModel = new GrundrissModel();
	private final KundeModel kundeModel;
	private final GrundrissDAO grundrissDAO = new GrundrissDAO();
	private final HaustypDAO haustypDAO = new HaustypDAO();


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

	/**
	 * liest das Bild zum Haustyp des aktuellen Hauses aus der Datenbank (F100).
	 * @return byte[], Bilddaten oder null, falls kein Bild gespeichert ist
	 * @throws SQLException, Fehler beim Zugriff auf die Datenbank
	 */
	byte[] leseHausbild() throws SQLException {
		int haustyp = hatDachgeschoss(kundeModel.getKunde().getHausnummer())
			? HaustypDAO.MIT_DACHGESCHOSS : HaustypDAO.OHNE_DACHGESCHOSS;
		return haustypDAO.leseBild(haustyp);
	}

	// Die Haeuser 1, 6, 7, 14, 15 und 24 haben kein Dachgeschoss
	private boolean hatDachgeschoss(int hausnummer) {
		return hausnummer != 1 && hausnummer != 6 && hausnummer != 7
			&& hausnummer != 14 && hausnummer != 15 && hausnummer != 24;
	}

	int[] leseGrundrissSonderwuensche() throws SQLException {
		return grundrissDAO.ladeAuswahl(kundeModel.getKunde().getHausnummer());
	}

	void speichereGrundrissSonderwuensche(int[] auswahl) throws SQLException {
		grundrissDAO.speichereAuswahl(kundeModel.getKunde().getHausnummer(), auswahl);
	}
	

	// Ruft den Preis eines Sonderwunsches aus dem Model ab
	public int holePreis(int sonderwunschId) throws SQLException {
	    return this.grundrissModel.holePreis(sonderwunschId);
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

    return GrundrissValidator.istGueltig(ausgewaehlteSw, hatDachgeschoss);

	}
}
