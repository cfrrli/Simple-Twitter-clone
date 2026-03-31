package com.solus.finalprojectsocialmedia.dto.response;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.solus.finalprojectsocialmedia.enums.PostType;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class PostDto {

    private String id;
    private String mainPostId;
    private String repostPostId;
    private String text;
    private List<String> mediaList;
    private Long commentCount;
    private Long likeCount;
    private PostType postType;
    private IsoCode639_1 textLanguage;


    private Long userId;
    private String username;
    private String profilePic;
    private String name;

    private Instant createOn;


}
