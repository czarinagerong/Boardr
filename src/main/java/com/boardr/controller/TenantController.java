package com.boardr.controller;

import com.boardr.model.Listing;
import com.boardr.util.DataManager;
import com.boardr.util.SceneManager;
import com.boardr.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

public class TenantController {

    @FXML private Label userLabel;
    @FXML private Label resultCountLabel;
    @FXML private VBox listingContainer;
    @FXML private WebView mapView;

    // NEW SEARCH FIELD
    @FXML private TextField searchField;

    // Filters
    @FXML private CheckBox cbBedspace, cbSingleRoom, cbSelfContained, cbStudio;
    @FXML private ComboBox<String> barangayFilter;
    @FXML private RadioButton priceAll, price1, price2, price3, price4;
    @FXML private RadioButton genderAll, genderMale, genderFemale, genderMixed;
    @FXML private CheckBox cbWifi, cbAircon, cbWater, cbElec, cbPets, cbVisitors, cbCCTV;
    @FXML private RadioButton bathAll, bathShared, bathPrivate;
    @FXML private ComboBox<String> sortCombo;

    private ToggleGroup priceGroup, genderGroup, bathGroup;
    private List<Listing> allListings;
    private WebEngine webEngine;

    @FXML
    public void initialize() {
        userLabel.setText(Session.getCurrentUser().getName());

        priceGroup = new ToggleGroup();
        priceAll.setToggleGroup(priceGroup);
        price1.setToggleGroup(priceGroup);
        price2.setToggleGroup(priceGroup);
        price3.setToggleGroup(priceGroup);
        price4.setToggleGroup(priceGroup);
        priceAll.setSelected(true);

        genderGroup = new ToggleGroup();
        genderAll.setToggleGroup(genderGroup);
        genderMale.setToggleGroup(genderGroup);
        genderFemale.setToggleGroup(genderGroup);
        genderMixed.setToggleGroup(genderGroup);
        genderAll.setSelected(true);

        bathGroup = new ToggleGroup();
        bathAll.setToggleGroup(bathGroup);
        bathShared.setToggleGroup(bathGroup);
        bathPrivate.setToggleGroup(bathGroup);
        bathAll.setSelected(true);

        sortCombo.getItems().addAll(
                "Default",
                "Price: Low to High",
                "Price: High to Low"
        );

        sortCombo.setValue("Default");
        sortCombo.setOnAction(e -> applyFilters());

        barangayFilter.getItems().add("All Barangays");
        barangayFilter.getItems().addAll(
                "Carmen",
                "Puntod",
                "Lapasan",
                "Nazareth",
                "Kauswagan"
        );

        barangayFilter.setValue("All Barangays");

        allListings = DataManager.getAllListings();

        renderListings(allListings);
        initMap(allListings);
    }

    private void initMap(List<Listing> listings) {
        webEngine = mapView.getEngine();

        StringBuilder pins = new StringBuilder();

        for (Listing l : listings) {
            pins.append(String.format(
                    "L.marker([%f, %f]).addTo(map).bindPopup('<b>%s</b><br>₱%.0f/mo<br>%s');",
                    l.getLatitude(),
                    l.getLongitude(),
                    escapeJs(l.getName()),
                    l.getPrice(),
                    l.getBarangay()
            ));
        }

        String html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
              <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
              <style>
                body{margin:0;padding:0;}
                #map{width:100%;height:100vh;}
              </style>
            </head>
            <body>
            <div id="map"></div>
            <script>
              var map = L.map('map').setView([8.4542, 124.6319], 13);

              L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{
                attribution:'© OpenStreetMap contributors'
              }).addTo(map);
            """ + pins + """
            </script>
            </body>
            </html>
            """;

        webEngine.loadContent(html);
    }

    private String escapeJs(String s) {
        return s.replace("'", "\\'")
                .replace("\"", "\\\"");
    }

    private void renderListings(List<Listing> listings) {
        listingContainer.getChildren().clear();

        if (listings.isEmpty()) {
            Label noResult = new Label("No listings match your filters.");
            noResult.getStyleClass().add("no-result-label");

            listingContainer.getChildren().add(noResult);

            resultCountLabel.setText("0 listings found");
            return;
        }

        resultCountLabel.setText(
                listings.size() + " listing" +
                        (listings.size() == 1 ? "" : "s") +
                        " found"
        );

        for (Listing l : listings) {
            listingContainer.getChildren().add(buildListingCard(l));
        }
    }

    private VBox buildListingCard(Listing l) {

        VBox card = new VBox(0);
        card.getStyleClass().add("listing-card");

        card.setOnMouseClicked(e -> showListingDetail(l));

        ImageView img = new ImageView();

        img.setFitWidth(340);
        img.setFitHeight(160);
        img.setPreserveRatio(false);

        img.getStyleClass().add("listing-card-img");

        loadListingImage(img, l.getImagePath());

        StackPane imgStack = new StackPane(img);

        Label badge = new Label(l.getRoomType());

        badge.getStyleClass().add("listing-type-badge");

        StackPane.setAlignment(badge, javafx.geometry.Pos.TOP_LEFT);

        StackPane.setMargin(badge, new Insets(10, 0, 0, 10));

        imgStack.getChildren().add(badge);

        VBox info = new VBox(6);

        info.setPadding(new Insets(12, 14, 14, 14));

        Label name = new Label(l.getName());
        name.getStyleClass().add("card-name");

        Label location = new Label("📍 " + l.getBarangay() + ", CDO");
        location.getStyleClass().add("card-location");

        Label price = new Label("₱" + String.format("%.0f", l.getPrice()) + "/month");
        price.getStyleClass().add("card-price");

        HBox tags = new HBox(6);

        if (l.isWifiIncluded())
            tags.getChildren().add(makeTag("📶 Wi-Fi"));

        if (l.isAircon())
            tags.getChildren().add(makeTag("❄️ Aircon"));

        if (!l.getBathroom().isEmpty())
            tags.getChildren().add(makeTag("🚿 " + l.getBathroom()));

        HBox footer = new HBox(8);

        footer.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label gender = new Label("👤 " + l.getGenderPref());

        gender.getStyleClass().add("card-gender");

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button inquireBtn = new Button("Inquire");

        inquireBtn.getStyleClass().add("btn-card-inquire");

        inquireBtn.setOnAction(e -> openChat(l));

        footer.getChildren().addAll(
                gender,
                spacer,
                inquireBtn
        );

        info.getChildren().addAll(
                name,
                location,
                price,
                tags,
                footer
        );

        card.getChildren().addAll(
                imgStack,
                info
        );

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

            if (f.exists()) {
                iv.setImage(new Image(f.toURI().toString()));
                return;
            }

            InputStream is = getClass().getResourceAsStream("/images/" + path);

            if (is != null) {
                iv.setImage(new Image(is));
                return;
            }

        } catch (Exception ignored) {}

        iv.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #4A52EB, #D1F577);"
        );
    }

    // NEW SEARCH METHOD
    @FXML
    private void handleSearch() {

        String query = searchField.getText()
                .trim()
                .toLowerCase();

        if (query.isEmpty()) {
            applyFilters();
            return;
        }

        List<Listing> results = allListings.stream()
                .filter(l ->
                        l.getName().toLowerCase().contains(query)
                                || l.getBarangay().toLowerCase().contains(query)
                                || l.getDescription().toLowerCase().contains(query)
                )
                .collect(Collectors.toList());

        renderListings(results);
        initMap(results);
    }

    private void showListingDetail(Listing l) {

        javafx.stage.Stage dialog = new javafx.stage.Stage();

        dialog.setTitle(l.getName());

        VBox root = new VBox(0);

        root.getStyleClass().add("detail-root");

        root.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
        );

        ImageView img = new ImageView();

        img.setFitWidth(560);
        img.setFitHeight(220);
        img.setPreserveRatio(false);

        loadListingImage(img, l.getImagePath());

        VBox content = new VBox(12);

        content.setPadding(new Insets(20, 28, 20, 28));

        Label name = new Label(l.getName());
        name.getStyleClass().add("detail-name");

        Label location = new Label(
                "📍 " + l.getBarangay() + ", Cagayan de Oro"
        );

        location.getStyleClass().add("detail-location");

        Label price = new Label(
                "₱" + String.format("%.0f", l.getPrice()) + " / month"
        );

        price.getStyleClass().add("detail-price");

        Label type = new Label(
                "Room Type: " + l.getRoomType() +
                        "  •  " +
                        l.getGenderPref()
        );

        type.getStyleClass().add("detail-type");

        Label desc = new Label(l.getDescription());

        desc.getStyleClass().add("detail-desc");

        desc.setWrapText(true);

        Label amenLabel = new Label("Amenities:");

        amenLabel.getStyleClass().add("detail-section-title");

        FlowPane amenPane = new FlowPane(8, 8);

        for (String a : l.getAmenitiesList()) {
            amenPane.getChildren().add(makeTag(a));
        }

        if (l.isWifiIncluded())
            amenPane.getChildren().add(makeTag("📶 Wi-Fi"));

        if (l.isAircon())
            amenPane.getChildren().add(makeTag("❄️ Aircon"));

        if (l.isWaterIncluded())
            amenPane.getChildren().add(makeTag("💧 Water Incl."));

        if (l.isElectricityIncluded())
            amenPane.getChildren().add(makeTag("⚡ Electricity Incl."));

        if (l.isPetsAllowed())
            amenPane.getChildren().add(makeTag("🐾 Pets OK"));

        if (l.isVisitorsAllowed())
            amenPane.getChildren().add(makeTag("🚪 Visitors OK"));

        if (l.isCctv())
            amenPane.getChildren().add(makeTag("📹 CCTV"));

        amenPane.getChildren().add(
                makeTag("🚿 " + l.getBathroom())
        );

        HBox btnRow = new HBox(12);

        Button msgBtn = new Button("💬 Message Landlord");

        msgBtn.getStyleClass().add("btn-primary");

        msgBtn.setOnAction(e -> {
            dialog.close();
            openChat(l);
        });

        Button closeBtn = new Button("Close");

        closeBtn.getStyleClass().add("btn-outline");

        closeBtn.setOnAction(e -> dialog.close());

        btnRow.getChildren().addAll(
                msgBtn,
                closeBtn
        );

        content.getChildren().addAll(
                name,
                location,
                price,
                type,
                desc,
                amenLabel,
                amenPane,
                btnRow
        );

        root.getChildren().addAll(
                img,
                content
        );

        ScrollPane sp = new ScrollPane(root);

        sp.setFitToWidth(true);

        javafx.scene.Scene scene =
                new javafx.scene.Scene(sp, 560, 600);

        scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
        );

        dialog.setScene(scene);

        dialog.show();
    }

    private void openChat(Listing l) {
        ChatController ctrl =
                SceneManager.switchToAndGetController("/fxml/Chat.fxml");

        if (ctrl != null) {
            ctrl.openConversation(
                    l.getLandlordEmail(),
                    l.getId()
            );
        }
    }

    @FXML
    private void applyFilters() {

        List<Listing> filtered = new ArrayList<>(allListings);

        List<String> types = new ArrayList<>();

        if (cbBedspace.isSelected())
            types.add("Bedspace");

        if (cbSingleRoom.isSelected())
            types.add("Single Room");

        if (cbSelfContained.isSelected())
            types.add("Self-contained");

        if (cbStudio.isSelected())
            types.add("Studio");

        if (!types.isEmpty()) {
            filtered = filtered.stream()
                    .filter(l -> types.contains(l.getRoomType()))
                    .collect(Collectors.toList());
        }

        String bar = barangayFilter.getValue();

        if (bar != null && !bar.equals("All Barangays")) {
            filtered = filtered.stream()
                    .filter(l -> l.getBarangay().equalsIgnoreCase(bar))
                    .collect(Collectors.toList());
        }

        Toggle pSel = priceGroup.getSelectedToggle();

        if (pSel == price1) {
            filtered = filtered.stream()
                    .filter(l -> l.getPrice() < 3000)
                    .collect(Collectors.toList());
        }

        else if (pSel == price2) {
            filtered = filtered.stream()
                    .filter(l -> l.getPrice() >= 3000 && l.getPrice() <= 5000)
                    .collect(Collectors.toList());
        }

        else if (pSel == price3) {
            filtered = filtered.stream()
                    .filter(l -> l.getPrice() > 5000 && l.getPrice() <= 8000)
                    .collect(Collectors.toList());
        }

        else if (pSel == price4) {
            filtered = filtered.stream()
                    .filter(l -> l.getPrice() > 8000)
                    .collect(Collectors.toList());
        }

        Toggle gSel = genderGroup.getSelectedToggle();

        if (gSel == genderMale) {
            filtered = filtered.stream()
                    .filter(l -> "Male Only".equals(l.getGenderPref()))
                    .collect(Collectors.toList());
        }

        else if (gSel == genderFemale) {
            filtered = filtered.stream()
                    .filter(l -> "Female Only".equals(l.getGenderPref()))
                    .collect(Collectors.toList());
        }

        else if (gSel == genderMixed) {
            filtered = filtered.stream()
                    .filter(l -> "Mixed".equals(l.getGenderPref()))
                    .collect(Collectors.toList());
        }

        if (cbWifi.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isWifiIncluded)
                    .collect(Collectors.toList());

        if (cbAircon.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isAircon)
                    .collect(Collectors.toList());

        if (cbWater.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isWaterIncluded)
                    .collect(Collectors.toList());

        if (cbElec.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isElectricityIncluded)
                    .collect(Collectors.toList());

        if (cbPets.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isPetsAllowed)
                    .collect(Collectors.toList());

        if (cbVisitors.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isVisitorsAllowed)
                    .collect(Collectors.toList());

        if (cbCCTV.isSelected())
            filtered = filtered.stream()
                    .filter(Listing::isCctv)
                    .collect(Collectors.toList());

        Toggle bSel = bathGroup.getSelectedToggle();

        if (bSel == bathShared) {
            filtered = filtered.stream()
                    .filter(l -> "Shared CR".equals(l.getBathroom()))
                    .collect(Collectors.toList());
        }

        else if (bSel == bathPrivate) {
            filtered = filtered.stream()
                    .filter(l -> "Private CR".equals(l.getBathroom()))
                    .collect(Collectors.toList());
        }

        String sort = sortCombo.getValue();

        if ("Price: Low to High".equals(sort)) {
            filtered.sort(Comparator.comparingDouble(Listing::getPrice));
        }

        else if ("Price: High to Low".equals(sort)) {
            filtered.sort(
                    Comparator.comparingDouble(Listing::getPrice).reversed()
            );
        }

        renderListings(filtered);
        initMap(filtered);
    }

    @FXML
    private void clearFilters() {

        cbBedspace.setSelected(false);
        cbSingleRoom.setSelected(false);
        cbSelfContained.setSelected(false);
        cbStudio.setSelected(false);

        barangayFilter.setValue("All Barangays");

        priceAll.setSelected(true);
        genderAll.setSelected(true);
        bathAll.setSelected(true);

        cbWifi.setSelected(false);
        cbAircon.setSelected(false);
        cbWater.setSelected(false);
        cbElec.setSelected(false);
        cbPets.setSelected(false);
        cbVisitors.setSelected(false);
        cbCCTV.setSelected(false);

        sortCombo.setValue("Default");

        renderListings(allListings);
        initMap(allListings);
    }

    @FXML
    private void showMessages() {
        SceneManager.switchTo("/fxml/Chat.fxml");
    }

    @FXML
    private void showMapView() {
    }

    @FXML
    private void handleLogout() {

        Session.logout();

        SceneManager.switchTo("/fxml/Login.fxml");
    }
}