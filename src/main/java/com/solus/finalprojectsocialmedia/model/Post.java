package com.solus.finalprojectsocialmedia.model;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.solus.finalprojectsocialmedia.enums.PostType;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Document(collection = "post")
public class Post {

    @Id
    private String id;
    private String mainPostId;
    private String repostPostId;
    private String text;
    private List<String> mediaList;
    private Long commentCount;
    private Long likeCount;
    private Long userId;
    private String username;
    private String profilePic;
    private String name;
    private PostType postType;
    private IsoCode639_1 textLanguage;

    @CreatedDate
    private Instant createOn;




}
