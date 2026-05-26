package com.boardr.model;

public class Message {
    private String senderEmail;
    private String receiverEmail;
    private String listingId;
    private String content;
    private String timestamp;

    public Message(String senderEmail, String receiverEmail, String listingId, String content, String timestamp) {
        this.senderEmail = senderEmail;
        this.receiverEmail = receiverEmail;
        this.listingId = listingId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getSenderEmail() { return senderEmail; }
    public String getReceiverEmail() { return receiverEmail; }
    public String getListingId() { return listingId; }
    public String getContent() { return content; }
    public String getTimestamp() { return timestamp; }

    public String toCSV() {
        return senderEmail + "," + receiverEmail + "," + listingId + ","
            + content.replace(",", ";;") + "," + timestamp;
    }

    public static Message fromCSV(String csv) {
        String[] p = csv.split(",", 5);
        if (p.length < 5) return null;
        return new Message(p[0], p[1], p[2], p[3].replace(";;", ","), p[4]);
    }
}
