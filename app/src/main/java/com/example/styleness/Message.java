package com.example.styleness;

public class Message {
    private String senderName;
    private String lastMessage;
    private String time;
    private String imageUrl;

    public Message(String senderName, String lastMessage, String time, String imageUrl) {
        this.senderName = senderName;
        this.lastMessage = lastMessage;
        this.time = time;
        this.imageUrl = imageUrl;
    }

    public String getSenderName() { return senderName; }
    public String getLastMessage() { return lastMessage; }
    public String getTime() { return time; }
    public String getImageUrl() { return imageUrl; }
}