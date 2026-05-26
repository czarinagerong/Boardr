package com.boardr.controller;

import com.boardr.model.Listing;
import com.boardr.model.Message;
import com.boardr.model.User;
import com.boardr.util.DataManager;
import com.boardr.util.SceneManager;
import com.boardr.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.*;
import java.util.stream.Collectors;

public class ChatController {

    @FXML private Label userLabel;
    @FXML private VBox conversationList;
    @FXML private VBox messageContainer;
    @FXML private Label chatTitleLabel;
    @FXML private Label chatSubtitleLabel;
    @FXML private TextField messageInput;
    @FXML private ScrollPane messageScrollPane;
    @FXML private HBox inputBar;

    private String currentPeerEmail;
    private String currentListingId;

    @FXML
    public void initialize() {
        userLabel.setText(Session.getCurrentUser().getName());
        inputBar.setVisible(false);
        loadConversations();
    }

    private void loadConversations() {
        conversationList.getChildren().clear();
        String myEmail = Session.getCurrentUser().getEmail();
        List<Message> messages = DataManager.getAllMessages().stream()
            .filter(m -> m.getSenderEmail().equals(myEmail) || m.getReceiverEmail().equals(myEmail))
            .collect(Collectors.toList());

        // Group by peer + listing
        Map<String, Message> latest = new LinkedHashMap<>();
        for (Message m : messages) {
            String peer = m.getSenderEmail().equals(myEmail) ? m.getReceiverEmail() : m.getSenderEmail();
            String key = peer + "|" + m.getListingId();
            latest.put(key, m);
        }

        if (latest.isEmpty()) {
            Label empty = new Label("No messages yet.");
            empty.getStyleClass().add("no-result-label");
            empty.setPadding(new Insets(20));
            conversationList.getChildren().add(empty);
            return;
        }

        for (Map.Entry<String, Message> entry : latest.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            String peerEmail = parts[0];
            String listingId = parts[1];
            Message lastMsg = entry.getValue();

            User peer = DataManager.findUserByEmail(peerEmail);
            String peerName = peer != null ? peer.getName() : peerEmail;

            // Find listing name
            List<Listing> listings = DataManager.getAllListings();
            String listingName = listings.stream().filter(l -> l.getId().equals(listingId))
                .findFirst().map(Listing::getName).orElse("Unknown listing");

            VBox item = new VBox(4);
            item.getStyleClass().add("convo-item");
            item.setPadding(new Insets(12, 16, 12, 16));

            Label nameLabel = new Label(peerName);
            nameLabel.getStyleClass().add("convo-peer-name");

            Label listingLabel = new Label("Re: " + listingName);
            listingLabel.getStyleClass().add("convo-listing");

            Label preview = new Label(lastMsg.getContent());
            preview.getStyleClass().add("convo-preview");
            preview.setMaxWidth(220);

            item.getChildren().addAll(nameLabel, listingLabel, preview);
            item.setOnMouseClicked(e -> openConversation(peerEmail, listingId));
            conversationList.getChildren().add(item);
        }
    }

    public void openConversation(String peerEmail, String listingId) {
        this.currentPeerEmail = peerEmail;
        this.currentListingId = listingId;

        User peer = DataManager.findUserByEmail(peerEmail);
        String peerName = peer != null ? peer.getName() : peerEmail;

        List<Listing> listings = DataManager.getAllListings();
        String listingName = listings.stream().filter(l -> l.getId().equals(listingId))
            .findFirst().map(Listing::getName).orElse("Unknown listing");

        chatTitleLabel.setText(peerName);
        chatSubtitleLabel.setText("Re: " + listingName);
        inputBar.setVisible(true);

        renderMessages();
        loadConversations(); // refresh sidebar
    }

    private void renderMessages() {
        messageContainer.getChildren().clear();
        String myEmail = Session.getCurrentUser().getEmail();
        List<Message> messages = DataManager.getConversation(myEmail, currentPeerEmail, currentListingId);

        for (Message m : messages) {
            boolean isMe = m.getSenderEmail().equals(myEmail);
            HBox row = new HBox();
            row.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            VBox bubble = new VBox(4);
            bubble.getStyleClass().add(isMe ? "bubble-me" : "bubble-them");
            bubble.setMaxWidth(280);

            Label content = new Label(m.getContent());
            content.getStyleClass().add("bubble-text");
            content.setWrapText(true);

            Label time = new Label(m.getTimestamp());
            time.getStyleClass().add("bubble-time");

            bubble.getChildren().addAll(content, time);
            row.getChildren().add(bubble);
            messageContainer.getChildren().add(row);
        }

        // Scroll to bottom
        messageScrollPane.layout();
        messageScrollPane.setVvalue(1.0);
    }

    @FXML
    private void sendMessage() {
        String text = messageInput.getText().trim();
        if (text.isEmpty() || currentPeerEmail == null) return;

        String myEmail = Session.getCurrentUser().getEmail();
        Message msg = new Message(myEmail, currentPeerEmail, currentListingId, text, DataManager.now());
        DataManager.sendMessage(msg);
        messageInput.clear();
        renderMessages();
        loadConversations();
    }

    @FXML
    private void goBack() {
        if (Session.getCurrentUser().getRole().equals("Landlord")) {
            SceneManager.switchTo("/fxml/LandlordDashboard.fxml");
        } else {
            SceneManager.switchTo("/fxml/TenantDashboard.fxml");
        }
    }

    @FXML
    private void handleLogout() {
        Session.logout();
        SceneManager.switchTo("/fxml/Login.fxml");
    }
}
