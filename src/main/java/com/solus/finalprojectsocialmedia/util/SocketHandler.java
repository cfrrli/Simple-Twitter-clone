package com.solus.finalprojectsocialmedia.util;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.corundumstudio.socketio.annotation.OnEvent;
import com.solus.finalprojectsocialmedia.dto.request.MessageCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.NotificationDto;
import com.solus.finalprojectsocialmedia.model.Message;
import com.solus.finalprojectsocialmedia.repository.NotificationRepository;
import com.solus.finalprojectsocialmedia.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Log4j2
@Component
public class SocketHandler {
    private final SocketIOServer server;
    private final StringRedisTemplate redisTemplate;
    private final MessageService messageService;
    private final NotificationRepository notificationService;
    private final JwtUtil jwtUtil;

    public boolean isOnline(Long userId) {
        return redisTemplate.hasKey("client-user-id:" + userId);
    }

    @OnConnect
    public void onConnect(SocketIOClient client) {
        String token = client.getHandshakeData().getHttpHeaders().get("token").toString();
        Long userId = jwtUtil.extractUserId(token);
        log.info("Socket connected. userId: {}", userId);
        if (userId != null) {
            redisTemplate.opsForValue().set("client-user-id:" + userId, client.getSessionId().toString());
            List<MessageCreateDto> messageList = messageService.getUnsentMessage(userId);
            List<NotificationDto> notificationList = notificationService.findUnsendNotificationByUserId(userId);
            if (!messageList.isEmpty()) {
                log.debug("Sending offline messages. userId: {}, count: {}", userId, messageList.size());
                oflineMessage(messageList, userId);
                messageService.changeUserMessageStatus(userId, Instant.now());
            }
            if (!notificationList.isEmpty()) {
                log.debug("Sending offline notifications. userId: {}, count: {}", userId, notificationList.size());
                oflineNotification(notificationList, userId);
                notificationService.makeSendTrueAllNotificationByUserId(userId, Instant.now());
            }
        }
    }

    @OnDisconnect
    public void onDisconnet(SocketIOClient client) {
        String token = client.getHandshakeData().getHttpHeaders().get("token").toString();
        Long userId = jwtUtil.extractUserId(token);
        if (userId != null) {
            redisTemplate.delete("client-user-id:" + userId);
            log.info("Socket disconnected. userId: {}", userId);
        }
    }

    @OnEvent("direct-message")
    public void directMessage(SocketIOClient client, MessageCreateDto messageCreateDto) {
        String token = client.getHandshakeData().getHttpHeaders().get("token").toString();
        Long senderId = jwtUtil.extractUserId(token);
        messageCreateDto.setSenderId(senderId);
        log.debug("Direct message received. senderId: {}, targetId: {}", senderId, messageCreateDto.getTargetId());
        String targetSessionId = redisTemplate.opsForValue()
                .get("client-user-id:" + messageCreateDto.getTargetId());
        Message message = messageService.saveMessage(messageCreateDto, senderId);
        if (targetSessionId != null) {
            server.getClient(UUID.fromString(targetSessionId))
                    .sendEvent("receive_message", messageCreateDto);
            messageService.changeSendStatus(message);
            log.info("Message delivered. senderId: {}, targetId: {}", senderId, messageCreateDto.getTargetId());
        }
    }

    public void oflineMessage(List<MessageCreateDto> messageList, Long userId) {
        String targetSessionId = redisTemplate.opsForValue().get("client-user-id:" + userId);
        if (targetSessionId != null) {
            server.getClient(UUID.fromString(targetSessionId))
                    .sendEvent("offline_message", messageList);
            log.debug("Offline messages sent. userId: {}, count: {}", userId, messageList.size());
        }
    }

    public void oflineNotification(List<NotificationDto> notificationList, Long userId) {
        String targetSessionId = redisTemplate.opsForValue().get("client-user-id:" + userId);
        if (targetSessionId != null) {
            server.getClient(UUID.fromString(targetSessionId))
                    .sendEvent("notification_list", notificationList);
            log.debug("Offline notifications sent. userId: {}, count: {}", userId, notificationList.size());
        }
    }


    public void sendNotification(NotificationDto notificationDto, Long userId) {
        String targetSessionId = redisTemplate.opsForValue().get("client-user-id:" + userId);
        if (targetSessionId != null) {
            server.getClient(UUID.fromString(targetSessionId))
                    .sendEvent("notification", notificationDto);
            notificationService.makeSendTrueById(notificationDto.getId());
            log.info("Notification sent. notificationId: {}, userId: {}", notificationDto.getId(), userId);
        }
    }


}
