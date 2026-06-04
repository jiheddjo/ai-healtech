package com.example.healthcareapp;


public class Message {
    public static final int TYPE_USER = 0;
    public static final int TYPE_BOT = 1;

    public String text;
    public int type;

    public Message(String text, int type) {
        this.text = text;
        this.type = type;
    }
}
