package com.solus.finalprojectsocialmedia.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Data
@Entity
@Table(name = "message")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "target_id")
    private User target;

    private boolean isSend;

    private Instant createOn;

    @PrePersist
    private void createAt() {
        createOn = Instant.now();
    }


}
