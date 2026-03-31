package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.util.SocketHandler;
import com.solus.finalprojectsocialmedia.dto.response.NotificationDto;
import com.solus.finalprojectsocialmedia.enums.NotificationType;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.Notification;
import com.solus.finalprojectsocialmedia.repository.NotificationRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;


import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;

import com.solus.finalprojectsocialmedia.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private SocketHandler socketHandler;

    @InjectMocks
    private NotificationService notificationService;

    NotificationService notificationServiceSpy;

    @BeforeEach
    void setUp() {
        notificationServiceSpy = Mockito.spy(notificationService);
    }

    // getUserNotifications

    @Test
    void getUserNotifications_Success_ReturnsNotificationPage() {

        Long userId = 1L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        User user = new User();

        NotificationDto dtoOne = new NotificationDto();
        NotificationDto dtoTwo = new NotificationDto();

        List<NotificationDto> dtoList = List.of(dtoOne, dtoTwo);

        Page<NotificationDto> dtoPage = new PageImpl<>(dtoList, pageable, dtoList.size());

     when(userRepository.existsById(userId)).thenReturn(true);
        when(notificationRepository.findByUserId(userId, pageable)).thenReturn(dtoPage);
       doNothing().when(notificationRepository).makeSeenTrueAllNotificationByUserId(eq(userId), any());

        Page<NotificationDto> result =
                notificationService.getUserNotifications(userId, page, size);

        assertEquals(dtoPage, result);

        verify(userRepository).existsById(userId);
        verify(notificationRepository).findByUserId(userId, pageable);
        verify(notificationRepository)
                .makeSeenTrueAllNotificationByUserId(eq(userId), any());
    }


    @Test
    void getUserNotifications_UserNotFound_ThrowsNotFoundException() {

        Long userId = 1L;

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> notificationService.getUserNotifications(userId, 0, 2));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).existsById(userId);
        verify(notificationRepository, never()).findByUserId(any(), any());
    }

    @Test
    void getUserNotifications_NoNotifications_ReturnsEmptyPage() {

        Long userId = 1L;
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        User user = new User();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(notificationRepository.findByUserId(userId, pageable)).thenReturn(Page.empty());


        Page<NotificationDto> result =
                notificationService.getUserNotifications(userId, page, size);

        assertTrue(result.isEmpty());

        verify(userRepository).existsById(userId);
        verify(notificationRepository).findByUserId(userId, pageable);

    }

    // createNotification

    @Test
    void createNotification_ReferenceAndTargetExist_UserOffline_SavesNotification() {

        Long referenceUserId = 1L;
        Long targetUserId = 2L;
        String postId = "post123";
        NotificationType type = NotificationType.LIKE;

        User reference = new User();
        reference.setUsername("refUser");
        User target = new User();

        when(userRepository.findById(referenceUserId)).thenReturn(Optional.of(reference));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(target));
        when(socketHandler.isOnline(targetUserId)).thenReturn(false);

        notificationService.createNotification(referenceUserId, targetUserId, type, postId);

        verify(notificationRepository).save(any());
        verify(socketHandler, never()).sendNotification(any(), eq(targetUserId));
    }

    @Test
    void createNotification_ReferenceAndTargetExist_UserOnline_SendsNotification() {

        Long referenceUserId = 1L;
        Long targetUserId = 2L;
        String postId = "post123";
        NotificationType type = NotificationType.LIKE;

        User reference = new User();
        reference.setUsername("refUser");
        User target = new User();
        NotificationDto dto = new NotificationDto();



        when(userRepository.findById(referenceUserId)).thenReturn(Optional.of(reference));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(target));
        when(socketHandler.isOnline(targetUserId)).thenReturn(true);
        doReturn(dto).when(notificationServiceSpy).mapToDto(any(), any());

        notificationServiceSpy.createNotification(referenceUserId, targetUserId, type, postId);

        verify(notificationRepository).save(any(Notification.class));
        verify(socketHandler).sendNotification(dto, targetUserId);
    }

    @Test
    void createNotification_ReferenceUserNotFound_ThrowsNotFoundException() {

        Long referenceUserId = 1L;
        Long targetUserId = 2L;
        String postId = "post123";
        NotificationType type = NotificationType.LIKE;

        when(userRepository.findById(referenceUserId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> notificationService.createNotification(referenceUserId, targetUserId, type, postId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).findById(referenceUserId);
        verify(notificationRepository, never()).save(any());
        verify(socketHandler, never()).sendNotification(any(), any());
    }

    @Test
    void createNotification_TargetUserNotFound_ThrowsNotFoundException() {

        Long referenceUserId = 1L;
        Long targetUserId = 2L;
        String postId = "post123";
        NotificationType type = NotificationType.LIKE;

        User reference = new User();
        when(userRepository.findById(referenceUserId)).thenReturn(Optional.of(reference));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> notificationService.createNotification(referenceUserId, targetUserId, type, postId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).findById(referenceUserId);
        verify(userRepository).findById(targetUserId);
        verify(notificationRepository, never()).save(any());
        verify(socketHandler, never()).sendNotification(any(), any());
    }


}