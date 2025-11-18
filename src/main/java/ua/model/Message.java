package ua.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Message {
    private static final Logger logger = LoggerFactory.getLogger(Message.class);

    private User sender;
    private User receiver;
    private String content;
    private LocalDate sendDate;

    public Message(User sender, User receiver, String content, LocalDate sendDate) throws InvalidDataException {
        logger.info("Attempting to create Message from '{}' to '{}'",
                sender != null ? sender.getName() : "null",
                receiver != null ? receiver.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(sender, errors, "sender");
        ValidationUtils.validateUser(receiver, errors, "receiver");
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateDate(sendDate, errors, "sendDate");

        // Additional business rule validation
        if (sender != null && receiver != null && sender.equals(receiver)) {
            errors.add("sender and receiver cannot be the same user");
        }

        ValidationUtils.validateAndThrow(errors, "Message creation");

        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.sendDate = sendDate != null ? sendDate : LocalDate.now();

        logger.info("Successfully created Message: {}", this);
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

        ValidationUtils.validateAndThrow(errors, "Message sender update");

        User oldSender = this.sender;
        this.sender = sender;
        logger.info("Successfully updated Message sender from '{}' to '{}'",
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

        ValidationUtils.validateAndThrow(errors, "Message receiver update");

        User oldReceiver = this.receiver;
        this.receiver = receiver;
        logger.info("Successfully updated Message receiver from '{}' to '{}'",
                oldReceiver != null ? oldReceiver.getName() : "null",
                receiver.getName());
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) throws InvalidDataException {
        logger.debug("Attempting to update content, new length: {}", content != null ? content.length() : 0);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateAndThrow(errors, "Message content update");

        this.content = content;
        logger.info("Successfully updated Message content, new length: {}", content.length());
    }

    public enum MessagesStatus {
        SENT,
        DELIVERED,
        READ
    }

    public LocalDate getSendDate() {
        return sendDate;
    }

    public void setSendDate(LocalDate sendDate) throws InvalidDataException {
        logger.debug("Attempting to update send date to '{}'", sendDate);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateDate(sendDate, errors, "sendDate");
        ValidationUtils.validateAndThrow(errors, "Message send date update");

        LocalDate oldDate = this.sendDate;
        this.sendDate = sendDate;
        logger.info("Successfully updated Message send date from '{}' to '{}'", oldDate, sendDate);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Message message = (Message) obj;
        return Objects.equals(sender, message.sender) &&
                Objects.equals(receiver, message.receiver) &&
                Objects.equals(content, message.content) &&
                Objects.equals(sendDate, message.sendDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sender, receiver, content, sendDate);
    }

    @Override
    public String toString() {
        return String.format("Message{sender=%s, receiver=%s, content='%s', sendDate=%s}",
                sender, receiver,
                content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content,
                sendDate);
    }
}