package gui.heizungen;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import business.heizungen.HeizungenValidator;
import gui.basis.BasisView;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Klasse, welche das Fenster mit den Sonderwuenschen zu Heizungen
 * bereitstellt (Sonderwuensche 5.1 bis 5.5).
 */
public class HeizungenView extends BasisView {

	// das Control-Objekt des Heizungen-Fensters
	private HeizungenControl heizungenControl;

	// Index 0 bis 4 entspricht den Sonderwuenschen 5.1 bis 5.5
	private static final String[] BEZEICHNUNGEN = {
		"5.1 Zusätzlicher Standard-Heizkörper",
		"5.2 Heizkörper mit glatter Oberfläche",
		"5.3 Handtuchheizkörper",
		"5.4 Fußbodenheizung ohne DG",
		"5.5 Fußbodenheizung mit DG"
	};

	// Preise in Euro, bei 5.1 bis 5.3 je Stueck.
	// TODO: mit dem Pflichtenheft abgleichen und spaeter aus der DB laden
	// (Aufgabe "Heizungen Preise speichern und anzeigen").
	private int[] preise = { 660, 160, 660, 8990, 9990 };

	private CheckBox[] checkboxen = new CheckBox[5];
	// nur 5.1 bis 5.3 haben eine Anzahl, bei 5.4 und 5.5 bleibt der Eintrag null
	@SuppressWarnings("unchecked")
	private Spinner<Integer>[] spinner = new Spinner[5];

	private Label lblHausInfo = new Label();
	private Label lblFehler = new Label();

	// Infos zum Haus des aktuellen Kunden, werden beim Oeffnen gesetzt
	private boolean hatDachgeschoss;
	private boolean hatGrundriss23;
	private boolean hatGrundriss26;

	/**
	 * erzeugt ein HeizungenView-Objekt
	 * @param heizungenControl HeizungenControl, das zugehoerige Control
	 * @param heizungenStage Stage fuer dieses Fenster
	 */
	public HeizungenView(HeizungenControl heizungenControl, Stage heizungenStage) {
		super(heizungenStage);
		this.heizungenControl = heizungenControl;

		heizungenStage.setTitle("Sonderwünsche zu Heizungen");
		heizungenStage.setWidth(760);
		heizungenStage.setHeight(480);
		heizungenStage.setResizable(false);

		this.initKomponenten();
	}

	/* initialisiert die Steuerelemente auf der Maske */
	protected void initKomponenten() {
		super.initKomponenten();
		super.getLblSonderwunsch().setText("Heizungen");

		getGridPaneSonderwunsch().add(lblHausInfo, 0, 1, 5, 1);

		fuegeOptionHinzu(0, 2, 1, HeizungenValidator.MAX_ZUSAETZLICHE_HEIZKOERPER);
		fuegeOptionHinzu(1, 3, 1, 20);
		fuegeOptionHinzu(2, 4, 1, 2);
		fuegeOptionHinzu(3, 5, 0, 0);
		fuegeOptionHinzu(4, 6, 0, 0);

		getGridPaneSonderwunsch().add(getLblGesamtpreis(), 0, 7, 5, 1);

		lblFehler.setStyle("-fx-text-fill: #B00020;");
		lblFehler.setWrapText(true);
		lblFehler.setMaxWidth(680);
		getGridPaneSonderwunsch().add(lblFehler, 0, 8, 5, 1);
	}

	/*
	 * fuegt eine Zeile mit Bezeichnung, Preis, Anzahl und Checkbox hinzu.
	 * Ist max = 0, gibt es keine Anzahl (Sonderwunsch nur einmal moeglich).
	 */
	private void fuegeOptionHinzu(int index, int zeile, int min, int max) {
		Label lblOption = new Label(BEZEICHNUNGEN[index]);

		TextField txtPreis = new TextField(String.valueOf(preise[index]));
		txtPreis.setEditable(false);
		txtPreis.setPrefColumnCount(6);

		Label lblEinheit = new Label(max > 0 ? "Euro je Stück" : "Euro");

		CheckBox auswahl = new CheckBox();
		auswahl.setAccessibleText(BEZEICHNUNGEN[index]);
		lblOption.setLabelFor(auswahl);
		checkboxen[index] = auswahl;

		if (max > 0) {
			Spinner<Integer> anzahl = new Spinner<Integer>(min, max, min);
			anzahl.setPrefWidth(70);
			anzahl.setDisable(true);
			anzahl.setAccessibleText("Anzahl " + BEZEICHNUNGEN[index]);
			anzahl.valueProperty().addListener((obs, alt, neu) ->
				berechneUndZeigePreisSonderwuensche());
			spinner[index] = anzahl;
			getGridPaneSonderwunsch().addRow(zeile,
				lblOption, txtPreis, lblEinheit, anzahl, auswahl);
		} else {
			getGridPaneSonderwunsch().addRow(zeile,
				lblOption, txtPreis, lblEinheit, new Label(""), auswahl);
		}

		// Anzahl nur aenderbar, wenn der Sonderwunsch angehakt ist
		auswahl.selectedProperty().addListener((obs, alt, neu) -> {
			if (spinner[index] != null) {
				spinner[index].setDisable(!neu);
			}
			berechneUndZeigePreisSonderwuensche();
		});
	}

	/**
	 * macht das HeizungenView-Objekt sichtbar. Vorher werden die Infos zum
	 * Haus des aktuellen Kunden geladen und die Maske zurueckgesetzt.
	 */
	public void oeffneHeizungenView() {
		hatDachgeschoss = heizungenControl.hatDachgeschoss();
		hatGrundriss23 = false;
		hatGrundriss26 = false;
		try {
			for (int nr : heizungenControl.leseGrundrissAuswahl()) {
				if (nr == 3) {
					hatGrundriss23 = true;
				} else if (nr == 6) {
					hatGrundriss26 = true;
				}
			}
		} catch (SQLException exc) {
			exc.printStackTrace();
			zeigeMeldung(Alert.AlertType.WARNING, "Grundriss nicht geladen",
				"Die Grundriss-Auswahl konnte nicht geladen werden. "
				+ "Es wird ohne 2.3 und 2.6 gerechnet.\n" + exc.getMessage());
		}

		setzeMaskeZurueck();
		super.oeffneBasisView();
	}

	// setzt alle Felder passend zum Haus des aktuellen Kunden
	private void setzeMaskeZurueck() {
		int vorhanden = HeizungenValidator.anzahlVorhandeneHeizkoerper(
			hatDachgeschoss, hatGrundriss23, hatGrundriss26);
		lblHausInfo.setText((hatDachgeschoss ? "Haus mit Dachgeschoss" : "Haus ohne Dachgeschoss")
			+ ", vorhandene Heizkörper: " + vorhanden);

		for (int i = 0; i < checkboxen.length; i++) {
			checkboxen[i].setSelected(false);
			checkboxen[i].setDisable(false);
			if (spinner[i] != null) {
				spinner[i].getValueFactory().setValue(1);
				spinner[i].setDisable(true);
			}
		}

		// 5.2: hoechstens vorhandene + zusaetzliche Heizkoerper
		setzeMaximum(1, vorhanden + HeizungenValidator.MAX_ZUSAETZLICHE_HEIZKOERPER);
		// 5.3: zwei Handtuchheizkoerper nur mit DG und Grundriss 2.6
		setzeMaximum(2, (hatDachgeschoss && hatGrundriss26) ? 2 : 1);

		// 5.4 nur ohne DG, 5.5 nur mit DG
		checkboxen[HeizungenValidator.FUSSBODENHEIZUNG_OHNE_DG - 1].setDisable(hatDachgeschoss);
		checkboxen[HeizungenValidator.FUSSBODENHEIZUNG_MIT_DG - 1].setDisable(!hatDachgeschoss);

		lblFehler.setText("");
		berechneUndZeigePreisSonderwuensche();
	}

	private void setzeMaximum(int index, int max) {
		SpinnerValueFactory.IntegerSpinnerValueFactory fabrik =
			(SpinnerValueFactory.IntegerSpinnerValueFactory) spinner[index].getValueFactory();
		fabrik.setMax(max);
	}

	// baut die Auswahl fuer den Validator: Nummer (1 bis 5) und Anzahl
	private Map<Integer, Integer> leseAuswahl() {
		Map<Integer, Integer> auswahl = new LinkedHashMap<Integer, Integer>();
		for (int i = 0; i < checkboxen.length; i++) {
			if (checkboxen[i].isSelected()) {
				int anzahl = spinner[i] != null ? spinner[i].getValue() : 1;
				auswahl.put(i + 1, anzahl);
			}
		}
		return auswahl;
	}

	/* berechnet den Preis der ausgesuchten Sonderwuensche und zeigt diesen an */
	protected void berechneUndZeigePreisSonderwuensche() {
		int gesamtpreis = 0;
		for (Map.Entry<Integer, Integer> eintrag : leseAuswahl().entrySet()) {
			gesamtpreis += preise[eintrag.getKey() - 1] * eintrag.getValue();
		}
		getLblGesamtpreis().setText("Gesamtpreis: " + gesamtpreis + " €");

		List<String> fehler = heizungenControl.pruefeAuswahl(
			leseAuswahl(), hatGrundriss23, hatGrundriss26);
		lblFehler.setText(String.join("\n", fehler));
	}

	/* prueft die Auswahl und speichert sie in der Datenbank ab */
	protected void speichereSonderwuensche() {
		Map<Integer, Integer> auswahl = leseAuswahl();
		List<String> fehler = heizungenControl.pruefeAuswahl(
			auswahl, hatGrundriss23, hatGrundriss26);
		if (!fehler.isEmpty()) {
			zeigeMeldung(Alert.AlertType.ERROR, "Ungültige Auswahl",
				String.join("\n", fehler));
			return;
		}
		try {
			heizungenControl.speichereSonderwuensche(auswahl);
			zeigeMeldung(Alert.AlertType.INFORMATION, null,
				"Die Sonderwünsche zu Heizungen wurden erfolgreich gespeichert.");
		} catch (Exception exc) {
			zeigeMeldung(Alert.AlertType.WARNING, "Nicht gespeichert", exc.getMessage());
		}
	}

	private void zeigeMeldung(Alert.AlertType typ, String kopf, String text) {
		Alert alert = new Alert(typ);
		alert.setTitle("Heizungen");
		alert.setHeaderText(kopf);
		alert.setContentText(text);
		alert.showAndWait();
	}
}
