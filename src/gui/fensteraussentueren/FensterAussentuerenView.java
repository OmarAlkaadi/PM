package gui.fensteraussentueren;

import gui.basis.BasisView;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu
 * Fenstern und Aussentueren bereitstellt.
 */
public class FensterAussentuerenView extends BasisView {

    // das Control-Objekt des Fenster-und-Aussentueren-Fensters
    private FensterAussentuerenControl fensterAussentuerenControl;
    private CheckBox[] checkboxen = new CheckBox[9];

    private int[] preise = {
        590, 590, 690,
        190, 190, 190,
        990, 990, 990
    };

    /**
     * erzeugt ein FensterAussentuerenView-Objekt
     */
    public FensterAussentuerenView(FensterAussentuerenControl fensterAussentuerenControl,
            Stage fensterAussentuerenStage) {
        super(fensterAussentuerenStage);

        this.fensterAussentuerenControl = fensterAussentuerenControl;

        fensterAussentuerenStage.setTitle("Sonderwünsche zu Fenster und Außentüren");
        fensterAussentuerenStage.setWidth(620);
        fensterAussentuerenStage.setHeight(560);
        fensterAussentuerenStage.setResizable(false);

        this.initKomponenten();
    }

    /* initialisiert die Steuerelemente auf der Maske */
    protected void initKomponenten() {
        super.initKomponenten();

        super.getLblSonderwunsch().setText("Fenster und Außentüren");

        fuegeOptionHinzu("Schiebetür EG zur Terrasse", 1, 590);
        fuegeOptionHinzu("Schiebetür DG zur Dachterrasse", 2, 590);
        fuegeOptionHinzu("Erhöhter Einbruchschutz Haustür", 3, 690);
        fuegeOptionHinzu("Vorbereitung elektrische Rollläden EG", 4, 190);
        fuegeOptionHinzu("Vorbereitung elektrische Rollläden OG", 5, 190);
        fuegeOptionHinzu("Vorbereitung elektrische Rollläden DG", 6, 190);
        fuegeOptionHinzu("Elektrische Rollläden EG", 7, 990);
        fuegeOptionHinzu("Elektrische Rollläden OG", 8, 990);
        fuegeOptionHinzu("Elektrische Rollläden DG", 9, 990);
        getGridPaneSonderwunsch().add(getLblGesamtpreis(), 0, 10, 4, 1);
    }

    /**
     * Fuegt einen Sonderwunsch mit Preisfeld und Checkbox zur Maske hinzu.
     */
    private void fuegeOptionHinzu(String bezeichnung, int zeile, int preis) {
        Label lblOption = new Label(bezeichnung);
        TextField txtPreis = new TextField(String.valueOf(preis));

        txtPreis.setEditable(false);
        txtPreis.setPrefColumnCount(6);

        CheckBox auswahl = new CheckBox();
        checkboxen[zeile - 1] = auswahl;

        lblOption.setLabelFor(auswahl);
        auswahl.setAccessibleText(bezeichnung);

        getGridPaneSonderwunsch().addRow(
                zeile, lblOption, txtPreis, new Label("Euro"), auswahl
        );
    }

    /**
     * macht das FensterAussentuerenView-Objekt sichtbar.
     */
    public void oeffneFensterAussentuerenView() {

        try {
            boolean[] auswahl =
                fensterAussentuerenControl.ladeSonderwuensche();

            for (int i = 0; i < checkboxen.length; i++) {
                checkboxen[i].setSelected(auswahl[i]);
            }

            // Gesamtpreis nach dem Laden neu berechnen
            berechneUndZeigePreisSonderwuensche();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fehler");
            alert.setHeaderText("Laden fehlgeschlagen");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }

        super.oeffneBasisView();
    }

    /* berechnet den Preis der ausgesuchten Sonderwuensche und zeigt diesen an */
    protected void berechneUndZeigePreisSonderwuensche() {
        int gesamtpreis = 0;

        for (int i = 0; i < checkboxen.length; i++) {
            if (checkboxen[i].isSelected()) {
                gesamtpreis += preise[i];
            }
        }

        getLblGesamtpreis().setText("Gesamtpreis: " + gesamtpreis + " €");
    }

    /* speichert die ausgesuchten Sonderwuensche in der Datenbank ab */

/* speichert die ausgesuchten Sonderwuensche in der Datenbank ab */
protected void speichereSonderwuensche() {

    boolean[] auswahl = new boolean[checkboxen.length];

    // Checkbox-Auswahl übernehmen
    for (int i = 0; i < checkboxen.length; i++) {
        auswahl[i] = checkboxen[i].isSelected();
    }

    try {
        fensterAussentuerenControl.speichereSonderwuensche(auswahl);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Speichern");
        alert.setHeaderText(null);
        alert.setContentText("Die Sonderwünsche wurden erfolgreich gespeichert.");
        alert.showAndWait();

    } catch (Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText("Speichern fehlgeschlagen");
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}
}