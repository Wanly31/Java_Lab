package ua.model;

import ua.util.FriendRequestUtils;

import java.time.LocalDate;

public class  FriendRequest {
    private User sender;
    private User receiver;
    private LocalDate sendDate;
    private String content;
    public FriendRequest(User sender, User receiver, LocalDate sendDate, String content) {

        if(sender==null||receiver==null||sendDate==null||content==null){
            throw new IllegalArgumentException("Arguments can't be null");
        }

        this.sender = sender;
        this.receiver = receiver;
        this.sendDate = sendDate;
        this.content = content;

    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        if (sender == null) {
            throw new IllegalArgumentException("Sender can't be null");
        }
        this.sender = sender;
    }

    public User getReceiver(){
        return receiver;
    }

    public void setReceiver(User receiver) {
        if(receiver==null){
            throw new IllegalArgumentException("Receiver can't be null");
        }
        this.receiver = receiver;
    }

    public LocalDate getSendDate() {
        return sendDate;
    }

    public void setSendDate(LocalDate sendDate) {
        if(sendDate==null){
            throw new IllegalArgumentException("Send date can't be null");
        }
        this.sendDate = sendDate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content){
        if(content==null){
            throw new IllegalArgumentException("Content can't be null");
        }
        this.content = content;
    }

    public enum FriendRequestStatus{
        PENDING,
        ACCEPTED,
        DECLINED,
        CANCELED
    }

    @Override
    public String toString() {
        return "Sender" + sender + "receiver" + receiver + "sendDate" + sendDate + "content" + content;
    }
}