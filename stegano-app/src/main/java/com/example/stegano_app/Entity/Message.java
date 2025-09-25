package com.example.stegano_app.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "msg_id")
    private Long msgId;

    // Sender user
    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // Receiver user
    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    // Receiver email
    @Column(name = "receiver_mail", nullable = false)
    private String receiverMail;

    // Message text
    @Column(name = "message")
    private String msg;

    // Path of encoded image
    @Column(name = "encoded_img_path")
    private String encodedImgPath;

    // Shared key for encoding/decoding
    @Column(name = "shared_key")
    private String key;

    // When message was created
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Default constructor
    public Message() {}

    // Full constructor
    public Message(User sender, User receiver, String msg, String encodedImgPath, String key) {
        this.sender = sender;
        this.receiver = receiver;
        this.msg = msg;
        this.encodedImgPath = encodedImgPath;
        this.key = key;
        if (receiver != null) {
            this.receiverMail = receiver.getMail();
        }
    }

    // Set createdAt automatically before persisting
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return msgId;
    }
}
