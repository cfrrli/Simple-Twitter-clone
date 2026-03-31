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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {
    @Mock
    private   MessageRepository messageRepository;
    @Mock
    private   UserRepository userRepository;
    @Mock
    private   UserMapper userMapper;

    @InjectMocks
    private MessageService messageService;



    // saveMessage
    @Test
    void saveMessage_Success_ReturnsMessage() {

        Long senderId = 1L;
        Long targetId = 2L;

        MessageCreateDto dto = new MessageCreateDto();
        dto.setTargetId(targetId);
        dto.setText("hello");

        User sender = new User();
        User target = new User();

        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));
        when(userRepository.findById(senderId)).thenReturn(Optional.of(sender));

        Message result = messageService.saveMessage(dto, senderId);

        assertEquals("hello", result.getText());
        assertEquals(sender, result.getSender());
        assertEquals(target, result.getTarget());
        assertFalse(result.isSend());

        verify(userRepository).findById(targetId);
        verify(userRepository).findById(senderId);
    }

    @Test
    void saveMessage_TargetUserNotFound_ThrowsNotFoundException() {

        Long senderId = 1L;
        Long targetId = 2L;

        MessageCreateDto dto = new MessageCreateDto();
        dto.setTargetId(targetId);
        dto.setText("hello");

        when(userRepository.findById(targetId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> messageService.saveMessage(dto, senderId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).findById(targetId);
        verify(userRepository, never()).findById(senderId);
    }

    @Test
    void saveMessage_SenderUserNotFound_ThrowsNotFoundException() {

        Long senderId = 1L;
        Long targetId = 2L;

        MessageCreateDto dto = new MessageCreateDto();
        dto.setTargetId(targetId);
        dto.setText("hello");

        User target = new User();

        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));
        when(userRepository.findById(senderId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> messageService.saveMessage(dto, senderId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).findById(targetId);
        verify(userRepository).findById(senderId);
    }


    // getChatList

    @Test
    void getChatList_Success_ReturnsUserBasicDtoPage() {

        Long userId = 1L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        User userOne = new User();
        User userTwo = new User();

        List<User> userList = List.of(userOne, userTwo);

        Page<User> userPage = new PageImpl<>(userList, pageable, userList.size());

        UserBasicDto dtoOne = new UserBasicDto();
        UserBasicDto dtoTwo = new UserBasicDto();

        when(messageRepository.findChatUsers(userId, pageable)).thenReturn(userPage);
        when(userMapper.userToBasicDto(userOne)).thenReturn(dtoOne);
        when(userMapper.userToBasicDto(userTwo)).thenReturn(dtoTwo);

        Page<UserBasicDto> result = messageService.getChatList(userId, page, size);

        assertEquals(2, result.getTotalElements());

        verify(messageRepository).findChatUsers(userId, pageable);
        verify(userMapper, times(2)).userToBasicDto(any(User.class));
    }

    @Test
    void getChatList_NoChats_ReturnsEmptyPage() {

        Long userId = 1L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        Page<User> emptyPage = Page.empty();

        when(messageRepository.findChatUsers(userId, pageable)).thenReturn(emptyPage);

        Page<UserBasicDto> result = messageService.getChatList(userId, page, size);

        assertTrue(result.isEmpty());

        verify(messageRepository).findChatUsers(userId, pageable);
        verify(userMapper, never()).userToBasicDto(any());
    }

    //getChat

    @Test
    void getChat_Success_ReturnsMessageDtoPage() {

        Long userId = 1L;
        Long targetId = 2L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        MessageDto dtoOne = new MessageDto();
        MessageDto dtoTwo = new MessageDto();

        List<MessageDto> dtoList = List.of(dtoOne, dtoTwo);

        Page<MessageDto> dtoPage = new PageImpl<>(dtoList, pageable, dtoList.size());

        when(userRepository.existsById(userId)).thenReturn(true);
        when(messageRepository.findMessageBySenderAndTarget(userId, targetId, pageable))
                .thenReturn(dtoPage);

        Page<MessageDto> result = messageService.getChat(userId, targetId, page, size);

        assertEquals(2, result.getTotalElements());
        assertEquals(dtoPage, result);

        verify(messageRepository).findMessageBySenderAndTarget(userId, targetId, pageable);
    }

    @Test
    void getChat_NoMessages_ReturnsEmptyPage() {

        Long userId = 1L;
        Long targetId = 2L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        Page<MessageDto> emptyPage = Page.empty();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(messageRepository.findMessageBySenderAndTarget(userId, targetId, pageable))
                .thenReturn(emptyPage);

        Page<MessageDto> result = messageService.getChat(userId, targetId, page, size);

        assertTrue(result.isEmpty());

        verify(messageRepository).findMessageBySenderAndTarget(userId, targetId, pageable);
    }


}