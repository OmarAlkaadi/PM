package gui.basis;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

/**
 * Klasse, welche die Basis fuer die Fenster zu den Sonderwuenschen bereitstellt.
 */
public abstract class BasisView {
 
    //---Anfang Attribute der grafischen Oberflaeche---
	Stage sonderwunschStage;
	private BorderPane borderPane 		= new BorderPane();
	private GridPane gridPane 		 	= new GridPane();
	private GridPane gridPaneButtons 	= new GridPane();
   	private Label lblSonderwunsch   	= new Label("Sonderwunsch");
    private Button btnBerechnen 	 	= new Button("Preis berechnen");
    private Button btnSpeichern 	 	= new Button("Speichern");
    private Label lblGesamtpreis =        new Label("Gesamtpreis: 0 €");
    //-------Ende Attribute der grafischen Oberflaeche-------
  
   /**
    * erzeugt ein BasisView-Objekt
    */
    public BasisView(Stage sonderwunschStage){
    	this.sonderwunschStage = sonderwunschStage;
	    Scene scene = new Scene(borderPane, 560, 400);
	    sonderwunschStage.setScene(scene);
	
	    this.initListener();
    }

    /* initialisiert die Steuerelemente auf der Maske */
    protected void initKomponenten(){
    	borderPane.setCenter(gridPane);
    	borderPane.setBottom(gridPaneButtons);

    	gridPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    	borderPane.setStyle("-fx-background-color: #FED005;");
	    gridPane.setHgap(10);
	    gridPane.setVgap(10);
	    gridPane.setPadding(new Insets(25, 25, 25, 25));
	    gridPane.setStyle("-fx-background-color: #FED005;");
        gridPaneButtons.setHgap(10);
	    gridPaneButtons.setPadding(new Insets(25, 25, 25, 200));
	    
    	gridPane.add(lblSonderwunsch, 0, 0);
    	
    	lblSonderwunsch.setFont(Font.font("Arial", FontWeight.BOLD, 24));
	    // Buttons
    	gridPaneButtons.add(btnBerechnen, 1, 0);
	    btnBerechnen.setMinSize(150,  25);
    	gridPaneButtons.add(btnSpeichern, 2, 0);
	    btnSpeichern.setMinSize(150,  25);
	    
    }  
    protected void aktiviereScrollenFuerInhalt() {
        ScrollPane scrollPane = new ScrollPane(gridPane);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);

        scrollPane.setStyle("-fx-background: #FED005; -fx-background-color: #FED005;");
        scrollPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        borderPane.setCenter(scrollPane);
    }
    
    /* Es muessen die Listener implementiert werden. */
    protected void initListener(){
       	btnBerechnen.setOnAction(aEvent -> {
    		berechneUndZeigePreisSonderwuensche();
     	});
        btnSpeichern.setOnAction(aEvent -> {
    		speichereSonderwuensche();
    	});
    }
    
    protected GridPane getGridPaneSonderwunsch() {
  		return this.gridPane;
  	}

  	protected Label getLblSonderwunsch() {
  		return lblSonderwunsch;
  	}
  	protected Label getLblGesamtpreis() {
  	    return lblGesamtpreis;
  	}
  	
  	/*
  	 * macht das BasisView-Objekt sichtbar.
  	 */
  	protected void oeffneBasisView(){ 
	    sonderwunschStage.showAndWait();
  	}
  	     	
  	/* berechnet den Preis der ausgesuchten Sonderwuensche und zeigt diesen an */
  	protected abstract void berechneUndZeigePreisSonderwuensche();
  	
   	/* speichert die ausgesuchten Sonderwuensche in der Datenbank ab */
  	protected abstract void speichereSonderwuensche();
  	
 	
}

