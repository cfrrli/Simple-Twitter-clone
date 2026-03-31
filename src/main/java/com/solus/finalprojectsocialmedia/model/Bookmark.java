package com.solus.finalprojectsocialmedia.model;

import jakarta.persistence.*;
import lombok.Data;


import java.time.Instant;
import java.util.List;

@Data
@Table(name = "bookmark")
@Entity
public class Bookmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String postId;
    private Instant createOn;

    @PrePersist
    private void createAt() {
      createOn = Instant.now();
    }
}
