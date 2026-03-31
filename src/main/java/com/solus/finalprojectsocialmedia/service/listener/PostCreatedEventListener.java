package com.solus.finalprojectsocialmedia.service.listener;

import com.solus.finalprojectsocialmedia.enums.NotificationType;
import com.solus.finalprojectsocialmedia.enums.PostType;
import com.solus.finalprojectsocialmedia.service.NotificationService;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class PostCreatedEventListener {
    @Value("${app.postMedia.used.dir}")
    private String postMediaUsedPath;
    private final RedisTemplate<String, String> redisTemplate;
    private final ImageService imageService;
    private final CustomMongoTemplate mongoTemplate;
    private final NotificationService notificationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(PostCreateEvent event) {
        if (event.getPathKey() != null) {
            redisTemplate.delete(event.getPathKey());
            imageService.moveMediaList(event.getMediaList(), postMediaUsedPath);
        }

        if (event.getPostType().equals(PostType.COMMENT)) {
            mongoTemplate.incrementCommentCount(event.getMainPostId());
            notificationService.createNotification(
                    event.getSenderId(),
                    event.getTargetId(),
                    NotificationType.COMMENT,
                    event.getSavedPostId()
            );
        } else if (event.getPostType().equals(PostType.REPOST)) {
            notificationService.createNotification(
                    event.getSenderId(),
                    event.getTargetId(),
                    NotificationType.REPOST,
                    event.getSavedPostId()
            );
        }


    }
}
