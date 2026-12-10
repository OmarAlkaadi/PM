
package gui.grundriss;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


import gui.basis.BasisView;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu
 * den Grundrissvarianten bereitstellt.
 */
public class GrundrissView extends BasisView {

    // das Control-Objekt des Grundriss-Fensters
    private GrundrissControl grundrissControl;
    private ImageView hausBild;

    private final CheckBox[] grundrissCheckboxen = new CheckBox[6];

    //---Anfang Attribute der grafischen Oberflaeche---
    private Label lblWandKueche =
            new Label("Wand zur Abtrennung der Kueche von dem Essbereich");

    private TextField txtPreisWandKueche = new TextField();
    private Label lblWandKuecheEuro = new Label("Euro");
    private CheckBox chckBxWandKueche = new CheckBox();
    //-------Ende Attribute der grafischen Oberflaeche-------

    /**
     * erzeugt ein GrundrissView-Objekt
     */
    public GrundrissView(GrundrissControl grundrissControl, Stage grundrissStage) {
        super(grundrissStage);

        this.grundrissControl = grundrissControl;

        grundrissStage.setTitle("Sonderwuensche zu Grundriss-Varianten");
        grundrissStage.setWidth(825);
        grundrissStage.setHeight(670);
        grundrissStage.setMinWidth(825);
        grundrissStage.setMinHeight(670);

        this.initKomponenten();
    }

    /* initialisiert die Steuerelemente auf der Maske */
    protected void initKomponenten() {
        super.initKomponenten();
        super.aktiviereScrollenFuerInhalt();

        Image bild = new Image(
                getClass().getResourceAsStream("/gui/grundriss/Bild vom Haus GUI.png")
        );

        hausBild = new ImageView(bild);
        hausBild.setFitWidth(300);
        hausBild.setPreserveRatio(true);

        super.getLblSonderwunsch().setText("Grundriss-Varianten");

        super.getGridPaneSonderwunsch().add(hausBild, 0, 0, 4, 1);

        super.getGridPaneSonderwunsch().add(lblWandKueche, 0, 1);
        super.getGridPaneSonderwunsch().add(txtPreisWandKueche, 1, 1);

        txtPreisWandKueche.setEditable(false);
        txtPreisWandKueche.setPrefColumnCount(6);

        super.getGridPaneSonderwunsch().add(lblWandKuecheEuro, 2, 1);
        super.getGridPaneSonderwunsch().add(chckBxWandKueche, 3, 1);
        grundrissCheckboxen[0] = chckBxWandKueche;

        fuegeGrundrissOptionHinzu("Tuer in der Wand zwischen Kueche und Essbereich", 2);
        fuegeGrundrissOptionHinzu("Grosses Zimmer im OG statt zwei kleinen Zimmern", 3);
        fuegeGrundrissOptionHinzu("Abgetrennter Treppenraum im DG", 4);
        fuegeGrundrissOptionHinzu("Vorrichtung eines Bades im DG", 5);
        fuegeGrundrissOptionHinzu("Ausfuehrung eines Bades im DG", 6);
    }

    /**
     * Fuegt eine Grundrissoption mit Preisfeld und Checkbox zur Maske hinzu.
     */
    private void fuegeGrundrissOptionHinzu(String bezeichnung, int zeile) {
        Label lblVariante = new Label(bezeichnung);
        TextField txtPreis = new TextField();

        txtPreis.setEditable(false);
        txtPreis.setPrefColumnCount(6);

        CheckBox auswahl = new CheckBox();
        grundrissCheckboxen[zeile - 1] = auswahl;

        lblVariante.setLabelFor(auswahl);
        auswahl.setAccessibleText(bezeichnung);

        getGridPaneSonderwunsch().addRow(
                zeile, lblVariante, txtPreis, new Label("Euro"), auswahl
        );
    }

    /**
     * macht das GrundrissView-Objekt sichtbar.
     */
    public void oeffneGrundrissView() {
        zeigeHausbild();
        int[] optionen;
        try {
            optionen = grundrissControl.leseGrundrissSonderwuensche();
        } catch (SQLException fehler) {
            zeigeDatenbankfehler("Grundriss-Sonderwünsche konnten nicht geladen werden", fehler);
            return;
        }
        for (CheckBox checkbox : grundrissCheckboxen) {
            checkbox.setSelected(false);
        }
        for (int option : optionen) {
            grundrissCheckboxen[option - 1].setSelected(true);
        }
        super.oeffneBasisView();
    }

    /**
    * Gibt die ausgewaehlten Grundriss-Sonderwuensche zurueck.
    */
    private int[] ermittleAusgewaehlteSonderwuensche() {

        List<Integer> auswahl = new ArrayList<>();

        for (int i = 0; i < grundrissCheckboxen.length; i++) {
            if (grundrissCheckboxen[i].isSelected()) {
                auswahl.add(i + 1);
            }
        }

        int[] ausgewaehlteSw = new int[auswahl.size()];

        for (int i = 0; i < auswahl.size(); i++) {
            ausgewaehlteSw[i] = auswahl.get(i);
        }

        return ausgewaehlteSw;
    }
    /**
    * Prueft die ausgewaehlten Sonderwuensche.
    */
    private boolean validiereAuswahl(int[] auswahl) {
        if (!grundrissControl.pruefeKonstellationSonderwuensche(auswahl)) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validierungsfehler");
            alert.setHeaderText("Ungueltige Sonderwunschkombination");
            alert.setContentText("Bitte pruefen Sie die ausgewaehlten Grundriss-Sonderwuensche.");
            alert.showAndWait();

            return false;
        }

        return true;
    }

    /* berechnet den Preis der ausgesuchten Sonderwuensche */
    protected void berechneUndZeigePreisSonderwuensche() {

        if (!validiereAuswahl(ermittleAusgewaehlteSonderwuensche())) {
            return;
        }

        // Hier erfolgt spaeter die Preisberechnung.
    }

    /* speichert die ausgesuchten Sonderwuensche */
    protected void speichereSonderwuensche() {
        int[] auswahl = ermittleAusgewaehlteSonderwuensche();
        if (!validiereAuswahl(auswahl)) {
            return;
        }

        try {
            grundrissControl.speichereGrundrissSonderwuensche(auswahl);
        } catch (SQLException fehler) {
            zeigeDatenbankfehler("Grundriss-Sonderwünsche konnten nicht gespeichert werden", fehler);
            return;
        }
        Alert meldung = new Alert(Alert.AlertType.INFORMATION, "Die Grundriss-Auswahl wurde gespeichert.");
        meldung.showAndWait();
    }

    /**
     * zeigt das Bild zum Haustyp aus der Datenbank an (mit oder ohne DG).
     * Fehlt das Bild in der DB, bleibt das Standardbild stehen.
     */
    private void zeigeHausbild() {
        try {
            byte[] bilddaten = grundrissControl.leseHausbild();
            if (bilddaten != null && bilddaten.length > 0) {
                hausBild.setImage(new Image(new ByteArrayInputStream(bilddaten)));
            }
        } catch (SQLException fehler) {
            // Standardbild bleibt stehen, Auswahl ist trotzdem moeglich
            fehler.printStackTrace();
        }
    }

    private void zeigeDatenbankfehler(String ueberschrift, SQLException fehler) {
        Alert meldung = new Alert(Alert.AlertType.ERROR, fehler.getMessage());
        meldung.setHeaderText(ueberschrift);
        meldung.showAndWait();
    }
}
