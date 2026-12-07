package com.logistics.ui;

import com.logistics.model.*;
import com.logistics.observer.ExpeditionObserver;
import com.logistics.pricing.*;
import com.logistics.security.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;

public class MainApp extends Application {

    private static final List<Site> SITES = List.of(
            new Site("CAS", "Casablanca", TypeSite.DEPOT),
            new Site("RBA", "Rabat", TypeSite.CENTRE_TRI),
            new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS),
            new Site("TNG", "Tanger", TypeSite.CENTRE_TRI));

    private Expedition expedition;
    private final Label statut = new Label("Non connecte");
    private final Label etat = new Label("Aucune expedition");
    private final Label cout = new Label();
    private final ListView<String> liste = new ListView<>();
    private final TextArea notifications = new TextArea();
    private final CheckBox abonneClient = new CheckBox("Service client abonne");

    private final ExpeditionObserver tableauDeBord = ev -> notifications.appendText("[Dashboard] " + ev + "\n");
    private final ExpeditionObserver serviceClient = ev -> notifications
            .appendText("[Client] Colis " + ev.reference() + " : " + ev.nouvelEtat() + "\n");

    @Override
    public void start(Stage stage) {
        notifications.setEditable(false);
        notifications.setPrefRowCount(6);
        abonneClient.setSelected(true);

        TextField user = new TextField("agent1");
        ChoiceBox<Role> role = new ChoiceBox<>(FXCollections.observableArrayList(Role.values()));
        role.setValue(Role.AGENT);
        Button login = new Button("Se connecter");
        login.setOnAction(e -> {
            SecurityContext.INSTANCE.login(user.getText(), role.getValue());
            statut.setText("Connecte : " + user.getText() + " (" + role.getValue() + ")");
        });

        TextField ref = new TextField("COL-001");
        TextField poids = new TextField("10");
        poids.setPrefColumnCount(5);
        Button creer = new Button("Nouvelle expedition");
        creer.setOnAction(e -> run(() -> {
            expedition = new Expedition(new Colis(ref.getText(), Double.parseDouble(poids.getText())));
            expedition.abonner(tableauDeBord);
            if (abonneClient.isSelected())
                expedition.abonner(serviceClient);
            liste.getItems().clear();
        }));
        abonneClient.setOnAction(e -> {
            if (expedition == null)
                return;
            if (abonneClient.isSelected())
                expedition.abonner(serviceClient);
            else
                expedition.desabonner(serviceClient);
        });

        ChoiceBox<Site> from = new ChoiceBox<>(FXCollections.observableArrayList(SITES));
        ChoiceBox<Site> to = new ChoiceBox<>(FXCollections.observableArrayList(SITES));
        TextField dist = new TextField("90");
        dist.setPrefColumnCount(5);
        ChoiceBox<String> tarif = new ChoiceBox<>(FXCollections.observableArrayList("standard", "express", "ancien"));
        tarif.setValue("standard");
        CheckBox suivi = new CheckBox("Suivi renforce (+3)");
        CheckBox manut = new CheckBox("Manutention (+7)");
        Button ajouter = new Button("Ajouter troncon");
        ajouter.setOnAction(e -> run(() -> {
            if (expedition == null)
                throw new IllegalStateException("Creer une expedition d'abord");
            if (from.getValue() == null || to.getValue() == null)
                throw new IllegalArgumentException("Choisir les sites de depart et d'arrivee");
            Troncon t = new Troncon(from.getValue(), to.getValue(),
                    Double.parseDouble(dist.getText()), PolitiqueFactory.create(tarif.getValue()));
            if (suivi.isSelected())
                t.ajouterOption(SuiviRenforce::new);
            if (manut.isSelected())
                t.ajouterOption(ManutentionSpeciale::new);
            expedition.ajouterTroncon(t);
            from.setValue(to.getValue());
        }));

        Button expedier = new Button("Expedier");
        expedier.setOnAction(e -> run(() -> expedition.expedier()));
        Button livrer = new Button("Confirmer livraison");
        livrer.setOnAction(e -> run(() -> expedition.confirmerLivraison()));

        VBox root = new VBox(10,
                new HBox(8, new Label("Utilisateur"), user, role, login, statut),
                new HBox(8, new Label("Colis"), ref, new Label("Poids (kg)"), poids, creer, abonneClient),
                new HBox(8, new Label("Troncon"), from, to, dist, tarif, suivi, manut, ajouter),
                liste,
                new HBox(12, expedier, livrer, etat, cout),
                new Label("Notifications"), notifications);
        root.setPadding(new Insets(12));

        stage.setTitle("Suivi des expeditions");
        stage.setScene(new Scene(root, 1000, 600));
        stage.show();
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
            new Alert(Alert.AlertType.ERROR, msg).showAndWait();
        }
        refresh();
    }

    private void refresh() {
        if (expedition == null)
            return;
        etat.setText("Etat : " + expedition.getEtat());
        liste.getItems().setAll(expedition.getItineraire().stream().map(Troncon::toString).toList());
        cout.setText(expedition.itineraireValide()
                ? String.format("Cout estime : %.2f DH", expedition.estimerCout())
                : "Cout estime : itineraire invalide");
    }

    public static void main(String[] args) {
        launch(args);
    }
}