package ua.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FriendRequest {
    private static final Logger logger = LoggerFactory.getLogger(FriendRequest.class);

    private User sender;
    private User receiver;
    private LocalDate sendDate;
    private String content;

    public FriendRequest(User sender, User receiver, LocalDate sendDate, String content) throws InvalidDataException {
        logger.info("Attempting to create FriendRequest from '{}' to '{}'",
                sender != null ? sender.getName() : "null",
                receiver != null ? receiver.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(sender, errors, "sender");
        ValidationUtils.validateUser(receiver, errors, "receiver");
        ValidationUtils.validateContent(content, errors, "content");

        if (sendDate == null) {
            errors.add("sendDate: cannot be null");
        } else {
            ValidationUtils.validateDate(sendDate, errors, "sendDate");
        }

        // Additional business rule validation
        if (sender != null && receiver != null && sender.equals(receiver)) {
            errors.add("sender and receiver cannot be the same user");
        }

        ValidationUtils.validateAndThrow(errors, "FriendRequest creation");

        this.sender = sender;
        this.receiver = receiver;
        this.sendDate = sendDate;
        this.content = content;

        logger.info("Successfully created FriendRequest: {}", this);
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) throws InvalidDataException {
        logger.debug("Attempting to update sender to '{}'", sender != null ? sender.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(sender, errors, "sender");

        if (sender != null && sender.equals(this.receiver)) {
            errors.add("sender cannot be the same as receiver");
        }

        ValidationUtils.validateAndThrow(errors, "FriendRequest sender update");

        User oldSender = this.sender;
        this.sender = sender;
        logger.info("Successfully updated FriendRequest sender from '{}' to '{}'",
                oldSender != null ? oldSender.getName() : "null",
                sender.getName());
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) throws InvalidDataException {
        logger.debug("Attempting to update receiver to '{}'", receiver != null ? receiver.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(receiver, errors, "receiver");

        if (receiver != null && receiver.equals(this.sender)) {
            errors.add("receiver cannot be the same as sender");
        }

        ValidationUtils.validateAndThrow(errors, "FriendRequest receiver update");

        User oldReceiver = this.receiver;
        this.receiver = receiver;
        logger.info("Successfully updated FriendRequest receiver from '{}' to '{}'",
                oldReceiver != null ? oldReceiver.getName() : "null",
                receiver.getName());
    }

    public LocalDate getSendDate() {
        return sendDate;
    }

    public void setSendDate(LocalDate sendDate) throws InvalidDataException {
        logger.debug("Attempting to update send date to '{}'", sendDate);

        List<String> errors = new ArrayList<>();
        if (sendDate == null) {
            errors.add("sendDate: cannot be null");
        } else {
            ValidationUtils.validateDate(sendDate, errors, "sendDate");
        }

        ValidationUtils.validateAndThrow(errors, "FriendRequest send date update");

        LocalDate oldDate = this.sendDate;
        this.sendDate = sendDate;
        logger.info("Successfully updated FriendRequest send date from '{}' to '{}'", oldDate, sendDate);
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) throws InvalidDataException {
        logger.debug("Attempting to update content, new length: {}", content != null ? content.length() : 0);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateAndThrow(errors, "FriendRequest content update");

        this.content = content;
        logger.info("Successfully updated FriendRequest content, new length: {}", content.length());
    }

    public enum FriendRequestStatus {
        PENDING,
        ACCEPTED,
        DECLINED,
        CANCELED
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        FriendRequest that = (FriendRequest) obj;
        return Objects.equals(sender, that.sender) &&
                Objects.equals(receiver, that.receiver) &&
                Objects.equals(sendDate, that.sendDate) &&
                Objects.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sender, receiver, sendDate, content);
    }

    @Override
    public String toString() {
        return String.format("FriendRequest{sender=%s, receiver=%s, sendDate=%s, content='%s'}",
                sender, receiver, sendDate,
                content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content);
    }
}