package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.MessageCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.MessageDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.Message;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.MessageRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public Message saveMessage(MessageCreateDto messageCreateDto, Long senderId) {
        log.info("saveMessage method started bu user id: {}", senderId);
        User target = userRepository.findById(messageCreateDto.getTargetId()).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        log.info("Target user found");
        User sender = userRepository.findById(senderId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        log.info("Sender user found");
        Message message = new Message();
        message.setTarget(target);
        message.setSender(sender);
        message.setText(messageCreateDto.getText());
        message.setSend(false);
        messageRepository.save(message);
        log.info("Message saved. Sender id: {}, Target id: {}", senderId, messageCreateDto.getTargetId());
        return message;
    }

    public void changeSendStatus(Message message) {
        log.debug("changeSendStatus method started");
        message.setSend(true);
        messageRepository.save(message);
        log.debug("status changed. Message id: {}", message.getId());
    }

    public void changeUserMessageStatus(Long userId, Instant time) {
        log.debug("changeUserMessageStatus method started");
        messageRepository.changeUserMessageStatus(userId, time);
        log.debug("User messages status changed. User id: {}", userId);

    }

    public List<MessageCreateDto> getUnsentMessage(Long userId) {
        log.debug("getUnsentMessage method started");
        List<MessageCreateDto> messageList = messageRepository.findUnsentMessages(userId);
        log.debug("Unsent messages send. User id: {}", userId);
        return messageList;
    }

    public Page<UserBasicDto> getChatList(Long userId, int page, int size) {
        log.debug("getChatList method started");
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = messageRepository.findChatUsers(userId, pageable);
        Page<UserBasicDto> dtoPage = userPage.map(userMapper::userToBasicDto);
        log.debug("Chat list send. User id: {}", userId);
        return dtoPage;
    }

    public Page<MessageDto> getChat(Long userId, Long targetId, int page, int size) {
        log.debug("getChat method started");
        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageDto> messageDtoPage = messageRepository.findMessageBySenderAndTarget(userId, targetId, pageable);
        log.debug("Chat list send. Sender id: {}, Target id: {}", userId, targetId);
        return messageDtoPage;
    }

    public void deleteMessage(Long userId, Long messageId) {
        log.debug("deleteMessage method started. Message id{}", messageId);
        messageRepository.deleteByIdAndSenderId(messageId, userId);
        log.info("message deleted. Message id: {}", messageId);
    }
}
