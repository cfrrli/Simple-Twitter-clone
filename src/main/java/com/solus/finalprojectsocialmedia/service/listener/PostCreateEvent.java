package com.solus.finalprojectsocialmedia.service.listener;

import com.solus.finalprojectsocialmedia.enums.PostType;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Builder
@Data
public class PostCreateEvent {
    private final List<String> mediaList;
    private final String pathKey;
    private final String mainPostId;
    private final String repostPostId;
    private final Long senderId;
    private final Long targetId;
    private final String savedPostId;
    private final PostType postType;
}
