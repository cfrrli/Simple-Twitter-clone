package com.solus.finalprojectsocialmedia.model;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.solus.finalprojectsocialmedia.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Builder
@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;
    private String email;
    private String name;
    private String biography;
    private String profilePic;
    private LocalDate birthDate;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private IsoCode639_1 language;
    private Instant createOn;

    // izledikleri
    @OneToMany(mappedBy = "follower", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Follow> followingList;

    // onu izleyenler
    @OneToMany(mappedBy = "following", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Follow> followerList;

    // like etdikleri
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Like> likeList;

    // bookmark etdikleri
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Bookmark> bookmarkList;

    // yolladigi mesajlar
    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL)
    private List<Message> sendMessageList;

    // ona yollanan mesajlar
    @OneToMany(mappedBy = "target", cascade = CascadeType.ALL)
    private List<Message> incomingMessageList;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notificationList;

    @OneToMany(mappedBy = "referenceUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> referenceNotificationList;

    @PrePersist
    private void createAt() {
        createOn = Instant.now();
    }


}
