package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.response.NotificationDto;
import com.solus.finalprojectsocialmedia.enums.NotificationType;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.model.Notification;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.NotificationRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.SocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SocketHandler socketHandler;

    public Page<NotificationDto> getUserNotifications(Long userId, int page, int size) {
        log.debug("findBookmarks method started by user id: {}, page:{}, size: {}",userId, page, size);
        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDto> notificationPage = notificationRepository.findByUserId(userId, pageable);
        notificationRepository.makeSeenTrueAllNotificationByUserId(userId, Instant.now());
        log.debug("The user's notifications were sent successfully. User id: {}",userId);

        return notificationPage;
    }

    public void createNotification(Long referenceUserId, Long targetUserId, NotificationType type, String postId) {
        log.info("createBookmark method started. Reference user id: {}, Target user id: {}",referenceUserId, targetUserId);

        User reference = userRepository.findById(referenceUserId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        User target = userRepository.findById(targetUserId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        String text = null;
        switch (type) {
            case LIKE -> text = reference.getUsername() + " liked your post";
            case REPOST -> text = reference.getUsername() + " reposted your post";
            case COMMENT -> text = reference.getUsername() + " commented your post";
            case FOLLOW -> text = reference.getUsername() + " follow you";
        }

        log.info("Notification type set. Type: {}", type);

        Notification notification = Notification.builder()
                .type(type)
                .text(text)
                .referenceUser(reference)
                .user(target)
                .postId(postId)
                .build();

        notificationRepository.save(notification);
        log.info("Notification saved. Notificaion id: {}", notification.getId());


        if (socketHandler.isOnline(targetUserId)) {
            log.info("Target is online. Notification is being prepared to be sent. Target id: {}", targetUserId);
            NotificationDto notificationDto = mapToDto(notification, reference);
            socketHandler.sendNotification(notificationDto, targetUserId);
        }


    } //test ok

    public void makeSendTrueById(Long notificationId) {
        notificationRepository.makeSendTrueById(notificationId);
    }

    public void makeSendTrueAllNotificationByUserId(Long userId, Instant now) {notificationRepository.makeSendTrueAllNotificationByUserId(userId, now);}

    public List<NotificationDto> findUnsendNotificationByUserId(Long userId) {
        List<NotificationDto> notificationDtoList = notificationRepository.findUnsendNotificationByUserId(userId);
        return notificationDtoList;
    }

    public NotificationDto mapToDto (Notification notification, User referenceUser) {
        NotificationDto dto = NotificationDto.builder()
                .id(notification.getId())
                .text(notification.getText())
                .type(notification.getType())
                .postId(notification.getPostId())
                .username(referenceUser.getUsername())
                .userProfilePic(referenceUser.getProfilePic())
                .build();

        return dto;
    }


}
