package com.solus.finalprojectsocialmedia.model;

import com.solus.finalprojectsocialmedia.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notification")
public class Notification  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String text;
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    @Builder.Default
    private boolean seen = false;
    @Builder.Default
    private boolean send = false;
    private String postId;
    @ManyToOne
    @JoinColumn(name = "reference_id")
    private User referenceUser;

    private Instant createOn;

    @PrePersist
    private void createAt () {
        this.createOn = Instant.now();
    }



}
