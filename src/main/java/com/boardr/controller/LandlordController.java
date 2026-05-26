package com.boardr.controller;

import com.boardr.model.Listing;
import com.boardr.util.DataManager;
import com.boardr.util.SceneManager;
import com.boardr.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public class LandlordController {

    @FXML private Label userLabel;
    @FXML private Label welcomeLabel;
    @FXML private Label listingCountLabel;
    @FXML private VBox listingContainer;

    @FXML
    public void initialize() {
        userLabel.setText(Session.getCurrentUser().getName());
        welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getName() + "!");
        loadListings();
    }

    private void loadListings() {
        listingContainer.getChildren().clear();
        List<Listing> listings = DataManager.getListingsByLandlord(Session.getCurrentUser().getEmail());
        listingCountLabel.setText(listings.size() + " listing" + (listings.size() == 1 ? "" : "s"));

        if (listings.isEmpty()) {
            Label empty = new Label("You have no listings yet. Click '+ Add Listing' to get started!");
            empty.getStyleClass().add("no-result-label");
            listingContainer.getChildren().add(empty);
            return;
        }

        for (Listing l : listings) {
            listingContainer.getChildren().add(buildLandlordCard(l));
        }
    }

    private HBox buildLandlordCard(Listing l) {
        HBox card = new HBox(16);
        card.getStyleClass().add("landlord-card");
        card.setAlignment(Pos.CENTER_LEFT);

        // Thumbnail
        ImageView img = new ImageView();
        img.setFitWidth(120);
        img.setFitHeight(90);
        img.setPreserveRatio(false);
        img.getStyleClass().add("listing-card-img");
        loadListingImage(img, l.getImagePath());

        // Info
        VBox info = new VBox(6);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label name = new Label(l.getName());
        name.getStyleClass().add("landlord-card-name");

        Label location = new Label("📍 " + l.getBarangay() + " • " + l.getRoomType() + " • ₱" + String.format("%.0f", l.getPrice()) + "/mo");
        location.getStyleClass().add("landlord-card-loc");

        Label gender = new Label("👤 " + l.getGenderPref() + "  •  🚿 " + l.getBathroom());
        gender.getStyleClass().add("landlord-card-sub");

        HBox amenRow = new HBox(6);
        if (l.isWifiIncluded()) amenRow.getChildren().add(makeTag("📶 Wi-Fi"));
        if (l.isAircon()) amenRow.getChildren().add(makeTag("❄️ Aircon"));
        if (l.isWaterIncluded()) amenRow.getChildren().add(makeTag("💧 Water"));
        if (l.isElectricityIncluded()) amenRow.getChildren().add(makeTag("⚡ Elec."));

        info.getChildren().addAll(name, location, gender, amenRow);

        // Buttons
        VBox btnBox = new VBox(8);
        btnBox.setAlignment(Pos.CENTER);

        Button editBtn = new Button("✏️ Edit");
        editBtn.getStyleClass().add("btn-outline-sm");
        editBtn.setOnAction(e -> showEditDialog(l));

        Button deleteBtn = new Button("🗑️ Delete");
        deleteBtn.getStyleClass().add("btn-danger-sm");
        deleteBtn.setOnAction(e -> confirmDelete(l));

        btnBox.getChildren().addAll(editBtn, deleteBtn);
        card.getChildren().addAll(img, info, btnBox);
        return card;
    }

    private Label makeTag(String text) {
        Label tag = new Label(text);
        tag.getStyleClass().add("amenity-tag");
        return tag;
    }

    private void loadListingImage(ImageView iv, String path) {
        try {
            File f = new File("images/" + path);
            if (f.exists()) { iv.setImage(new Image(f.toURI().toString())); return; }
            InputStream is = getClass().getResourceAsStream("/images/" + path);
            if (is != null) { iv.setImage(new Image(is)); return; }
        } catch (Exception ignored) {}
    }

    private void confirmDelete(Listing l) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Listing");
        alert.setHeaderText("Delete " + l.getName() + "?");
        alert.setContentText("This cannot be undone.");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                DataManager.deleteListing(l.getId());
                loadListings();
            }
        });
    }

    private void showEditDialog(Listing l) {
        showListingForm(l);
    }

    @FXML
    private void showAddListing() {
        showListingForm(null);
    }

    private void showListingForm(Listing existing) {
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        dialog.setTitle(existing == null ? "Add New Listing" : "Edit Listing");

        ScrollPane sp = new ScrollPane();
        sp.setFitToWidth(true);
        VBox form = new VBox(14);
        form.setPadding(new Insets(24, 32, 24, 32));
        form.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        Label title = new Label(existing == null ? "Add New Listing" : "Edit Listing");
        title.getStyleClass().add("page-title");

        TextField nameF = field("Listing Name", existing != null ? existing.getName() : "");
        TextField barangayF = field("Barangay", existing != null ? existing.getBarangay() : "");

        ComboBox<String> roomTypeC = new ComboBox<>();
        roomTypeC.getItems().addAll("Bedspace", "Single Room", "Self-contained", "Studio");
        roomTypeC.setValue(existing != null ? existing.getRoomType() : "Bedspace");
        roomTypeC.getStyleClass().add("filter-combo");
        roomTypeC.setMaxWidth(Double.MAX_VALUE);

        TextField priceF = field("Monthly Price (₱)", existing != null ? String.valueOf((int)existing.getPrice()) : "");

        TextArea descF = new TextArea(existing != null ? existing.getDescription() : "");
        descF.setPromptText("Describe the place...");
        descF.setPrefHeight(80);
        descF.getStyleClass().add("auth-field");

        ComboBox<String> genderC = new ComboBox<>();
        genderC.getItems().addAll("Mixed", "Male Only", "Female Only");
        genderC.setValue(existing != null ? existing.getGenderPref() : "Mixed");
        genderC.getStyleClass().add("filter-combo");
        genderC.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> bathC = new ComboBox<>();
        bathC.getItems().addAll("Shared CR", "Private CR");
        bathC.setValue(existing != null ? existing.getBathroom() : "Shared CR");
        bathC.getStyleClass().add("filter-combo");
        bathC.setMaxWidth(Double.MAX_VALUE);

        CheckBox wifiCB = check("Wi-Fi Included", existing != null && existing.isWifiIncluded());
        CheckBox airconCB = check("Aircon", existing != null && existing.isAircon());
        CheckBox waterCB = check("Water Included", existing != null && existing.isWaterIncluded());
        CheckBox elecCB = check("Electricity Included", existing != null && existing.isElectricityIncluded());
        CheckBox petsCB = check("Pets Allowed", existing != null && existing.isPetsAllowed());
        CheckBox visitorsCB = check("Visitors Allowed", existing != null && existing.isVisitorsAllowed());
        CheckBox cctvCB = check("CCTV", existing != null && existing.isCctv());

        TextField imgF = field("Image filename (e.g. listings/myroom.jpg)", existing != null ? existing.getImagePath() : "");
        TextField latF = field("Latitude (e.g. 8.4542)", existing != null ? String.valueOf(existing.getLatitude()) : "8.4542");
        TextField lngF = field("Longitude (e.g. 124.6319)", existing != null ? String.valueOf(existing.getLongitude()) : "124.6319");

        Label errLabel = new Label("");
        errLabel.getStyleClass().add("error-label");

        Button saveBtn = new Button(existing == null ? "Add Listing" : "Save Changes");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> {
            try {
                String id = existing != null ? existing.getId() : DataManager.generateListingId();
                Listing updated = new Listing(
                    id, nameF.getText().trim(), Session.getCurrentUser().getEmail(),
                    barangayF.getText().trim(), roomTypeC.getValue(),
                    Double.parseDouble(priceF.getText().trim()),
                    descF.getText().trim(), "", genderC.getValue(),
                    Double.parseDouble(latF.getText().trim()), Double.parseDouble(lngF.getText().trim()),
                    imgF.getText().trim(),
                    wifiCB.isSelected(), airconCB.isSelected(), waterCB.isSelected(),
                    elecCB.isSelected(), bathC.getValue(),
                    petsCB.isSelected(), visitorsCB.isSelected(), cctvCB.isSelected());
                DataManager.saveListing(updated);
                dialog.close();
                loadListings();
            } catch (NumberFormatException ex) {
                errLabel.setText("Please enter valid price and coordinates.");
            }
        });

        form.getChildren().addAll(title,
            label("Listing Name"), nameF,
            label("Barangay"), barangayF,
            label("Room Type"), roomTypeC,
            label("Monthly Price (₱)"), priceF,
            label("Description"), descF,
            label("Gender Preference"), genderC,
            label("Bathroom"), bathC,
            label("Amenities"),
            wifiCB, airconCB, waterCB, elecCB, petsCB, visitorsCB, cctvCB,
            label("Image Path (relative to images/ folder)"), imgF,
            label("Map Latitude"), latF,
            label("Map Longitude"), lngF,
            errLabel, saveBtn);

        sp.setContent(form);
        javafx.scene.Scene scene = new javafx.scene.Scene(sp, 500, 620);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.show();
    }

    private TextField field(String prompt, String value) {
        TextField tf = new TextField(value);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("auth-field");
        return tf;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        return l;
    }

    private CheckBox check(String text, boolean selected) {
        CheckBox cb = new CheckBox(text);
        cb.setSelected(selected);
        cb.getStyleClass().add("filter-check");
        return cb;
    }

    @FXML
    private void showMessages() {
        SceneManager.switchTo("/fxml/Chat.fxml");
    }

    @FXML
    private void handleLogout() {
        Session.logout();
        SceneManager.switchTo("/fxml/Login.fxml");
    }
}
