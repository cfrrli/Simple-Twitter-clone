package com.solus.finalprojectsocialmedia.dto.response;

import com.solus.finalprojectsocialmedia.enums.NotificationType;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
public class NotificationDto {

    public NotificationDto(Long id, String text, NotificationType type, String postId, String username, String userProfilePic) {
        this.id = id;
        this.text = text;
        this.type = type;
        this.postId = postId;
        this.username = username;
        this.userProfilePic = userProfilePic;

    }

    private Long id;
    private String text;
    private NotificationType type;
    private String postId;
    private String username;
    private String userProfilePic;

}
