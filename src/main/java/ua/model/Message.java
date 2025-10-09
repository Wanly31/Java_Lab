package ua.model;

import ua.util.MessageUtils;

import java.time.LocalDate;

public class Message {
    private User sender;
    private User receiver;
    private String content;
    private LocalDate sendDate;

    public Message(User sender, User receiver, String content, LocalDate sendDate){
        if (sender == null || receiver == null || content == null){
            throw new IllegalArgumentException("Arguments can't be null");
        }

        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.sendDate = sendDate;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender){
        if(sender==null){
            throw new IllegalArgumentException("Arguments can't be null");
        }
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver){
        if(receiver==null){
            throw new IllegalArgumentException("Arguments can't be null");
        }

        this.receiver = receiver;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        if(content==null){
            throw new IllegalArgumentException("Arguments can't be null");
        }
        this.content = content;
    }

    public enum MessagesStatus{
        SENT,
        DELIVERED,
        READ
    }
    public LocalDate getSendDate() {
        return sendDate;
    }
    public void setSendDate(LocalDate sendDate) {
        this.sendDate = sendDate;
    }



    @Override
    public String toString() {
        return "Sender" + sender + ", receiver" + receiver + ", content" + content + ", sendDate" + sendDate;
    }
}