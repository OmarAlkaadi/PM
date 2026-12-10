
package gui.grundriss;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import gui.basis.BasisView;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.SQLException;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu
 * den Grundrissvarianten bereitstellt.
 */
public class GrundrissView extends BasisView {

    // das Control-Objekt des Grundriss-Fensters
    private GrundrissControl grundrissControl;
    private ImageView hausBild;

    //---Anfang Attribute der grafischen Oberflaeche---
    private Label lblWandKueche =
            new Label("Wand zur Abtrennung der Kueche von dem Essbereich");

    private TextField txtPreisWandKueche = new TextField();
    private Label lblWandKuecheEuro = new Label("Euro");
    private CheckBox chckBxWandKueche = new CheckBox();
    
    
    // Preisfelder der sechs Grundrissvarianten
    private final TextField[] preisFelder = new TextField[6];

    // Checkboxen der sechs Grundrissvarianten
    private final CheckBox[] auswahlFelder = new CheckBox[6];
    
    // Steuerelemente zur Anzeige des Gesamtpreises
    private Label lblGesamtpreis = new Label("Gesamtpreis");
    private TextField txtGesamtpreis = new TextField();
    //-------Ende Attribute der grafischen Oberflaeche-------

    /**
     * erzeugt ein GrundrissView-Objekt
     */
    public GrundrissView(GrundrissControl grundrissControl, Stage grundrissStage) {
        super(grundrissStage);

        this.grundrissControl = grundrissControl;

        grundrissStage.setTitle("Sonderwuensche zu Grundriss-Varianten");

        this.initKomponenten();
        
        // Einzelpreise beim Erstellen des Fensters laden
        this.ladePreise();
        
        this.leseGrundrissSonderwuensche();
    }

    /* initialisiert die Steuerelemente auf der Maske */
    protected void initKomponenten() {
        super.initKomponenten();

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
        
        preisFelder[0] = txtPreisWandKueche;
        auswahlFelder[0] = chckBxWandKueche;

        fuegeGrundrissOptionHinzu("Tuer in der Wand zwischen Kueche und Essbereich", 2);
        fuegeGrundrissOptionHinzu("Grosses Zimmer im OG statt zwei kleinen Zimmern", 3);
        fuegeGrundrissOptionHinzu("Abgetrennter Treppenraum im DG", 4);
        fuegeGrundrissOptionHinzu("Vorrichtung eines Bades im DG", 5);
        fuegeGrundrissOptionHinzu("Ausfuehrung eines Bades im DG", 6);
        
        // Konfiguration des Gesamtpreisfeldes
        txtGesamtpreis.setEditable(false);
        txtGesamtpreis.setPrefColumnCount(6);

        // Gesamtpreis unterhalb der Grundrissvarianten anzeigen
        getGridPaneSonderwunsch().add(lblGesamtpreis, 0, 7);
        getGridPaneSonderwunsch().add(txtGesamtpreis, 1, 7);
        getGridPaneSonderwunsch().add(new Label("Euro"), 2, 7);
        
        
        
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
        
        preisFelder[zeile - 1] = txtPreis;
        auswahlFelder[zeile - 1] = auswahl;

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
        super.oeffneBasisView();
    }

    private void leseGrundrissSonderwuensche() {
        this.grundrissControl.leseGrundrissSonderwuensche();
    }

    /* berechnet den Preis der ausgesuchten Sonderwuensche und zeigt diesen an */
    protected void berechneUndZeigePreisSonderwuensche() {
        // Es wird erst die Methode pruefeKonstellationSonderwuensche(int[] ausgewaehlteSw)
        // aus dem Control aufgerufen, dann der Preis berechnet.
    	
    	int gesamtpreis = 0;

        // Preise der ausgewaehlten Sonderwuensche addieren
        for (int i = 0; i < auswahlFelder.length; i++) {

            if (auswahlFelder[i].isSelected()) {

                // Pruefen, ob der Preis geladen wurde
                if (preisFelder[i].getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText("Preis wurde nicht geladen.");
                    alert.showAndWait();
                    return;
                }

                gesamtpreis += Integer.parseInt(preisFelder[i].getText());
            }
        }

        // Berechneten Gesamtpreis anzeigen
        txtGesamtpreis.setText(String.valueOf(gesamtpreis));
    }

    /* speichert die ausgesuchten Sonderwuensche in der Datenbank ab */
    protected void speichereSonderwuensche() {
        // Es wird erst die Methode pruefeKonstellationSonderwuensche(int[] ausgewaehlteSw)
        // aus dem Control aufgerufen, dann die Sonderwuensche gespeichert.
    }
    
    // Laedt die Einzelpreise aus der Datenbank
    private void ladePreise() {
    	
    	// Zuordnung der Datenbank-IDs zu den Grundrissvarianten
        int[] sonderwunschIds = {2, 5, 1, 3, 6, 4};

        try {
            for (int i = 0; i < preisFelder.length; i++) {
                int preis = grundrissControl.holePreis(sonderwunschIds[i]);
                preisFelder[i].setText(String.valueOf(preis));
            }
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Datenbankfehler");
            alert.setHeaderText("Preise konnten nicht geladen werden.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
       
    
}
