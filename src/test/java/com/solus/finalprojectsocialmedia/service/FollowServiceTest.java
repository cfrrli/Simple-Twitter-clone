package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.enums.NotificationType;
import com.solus.finalprojectsocialmedia.exception.FollowingException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.exception.SelfServiceException;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.Follow;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.FollowRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class FollowServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private FollowRepository followRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FollowService followService;


    //FIND FOLLOWERS

    @Test
    void findFollowers_ShouldReturnPagedDto_WhenFollowersExist() {
        Long userId = 1L;
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);
        Follow followOne = new Follow();
        User userOne = new User();
        followOne.setFollower(userOne);

        Follow followTwo = new Follow();
        User userTwo = new User();
        followTwo.setFollower(userTwo);

        List<Follow> followsList = List.of(followOne, followTwo);
        Page<Follow> followPage = new PageImpl<>(followsList, PageRequest.of(page, size), followsList.size());

        UserBasicDto dtoOne = new UserBasicDto();
        UserBasicDto dtoTwo = new UserBasicDto();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(followRepository.findByFollowingId(userId, pageable)).thenReturn(followPage);
        when(userMapper.userToBasicDto(followOne.getFollower())).thenReturn(dtoOne);
        when(userMapper.userToBasicDto(followTwo.getFollower())).thenReturn(dtoTwo);

        Page<UserBasicDto> userBasicDtoPage = followService.findFollowers(userId, page, size);

        assertEquals(2, userBasicDtoPage.getTotalElements());
        verify(userRepository).existsById(userId);
        verify(followRepository).findByFollowingId(userId, pageable);
        verify(userMapper, times(2)).userToBasicDto(any(User.class));

    }

    @Test
    void findFollowers_ShouldThrowNotFoundException_WhenUserDoesNotExist() {
        Long userId = 1L;

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> followService.findFollowers(userId, 0, 10));

        assertEquals("User tapilmadi", exception.getMessage());
        verify(userRepository).existsById(userId);
    }

    @Test
    void findFollowers_ShouldReturnEmptyPage_WhenNoFollowersExist() {
        Long userId = 1L;
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);

        when(userRepository.existsById(userId)).thenReturn(true);
        when(followRepository.findByFollowingId(userId, pageable)).thenReturn(Page.empty(pageable));

        Page<UserBasicDto> userBasicDtoPage = followService.findFollowers(userId, page, size);

        assertEquals(0, userBasicDtoPage.getTotalElements());
        verify(userRepository).existsById(userId);
        verify(followRepository).findByFollowingId(userId, pageable);

    }

    // FIND FOLLOWINGS

    @Test
    void findFollowings_Success(){
        Long userId = 1L;
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);
        Follow followOne = new Follow();
        User userOne = new User();
        followOne.setFollowing(userOne);

        Follow followTwo = new Follow();
        User userTwo = new User();
        followTwo.setFollowing(userTwo);

        List<Follow> followsList = List.of(followOne, followTwo);
        Page<Follow> followPage = new PageImpl<>(followsList, PageRequest.of(page, size), followsList.size());

        UserBasicDto dtoOne = new UserBasicDto();
        UserBasicDto dtoTwo = new UserBasicDto();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(followRepository.findByFollowerId(userId, pageable)).thenReturn(followPage);
        when(userMapper.userToBasicDto(followOne.getFollowing())).thenReturn(dtoOne);
        when(userMapper.userToBasicDto(followTwo.getFollowing())).thenReturn(dtoTwo);

        Page<UserBasicDto> userBasicDtoPage = followService.findFollowings(userId, page, size);

        assertEquals(2, userBasicDtoPage.getTotalElements());
        verify(userRepository).existsById(userId);
        verify(followRepository).findByFollowerId(userId, pageable);
        verify(userMapper, times(2)).userToBasicDto(any(User.class));

    }

    @Test
    void findFollowings_userNotFound_throwsException() {
        Long userId = 1L;

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> followService.findFollowings(userId, 0, 10));

        assertEquals("User tapilmadi", exception.getMessage());
        verify(userRepository).existsById(userId);

    }

    @Test
    void findFollowings_noFollowings_returnsEmptyPage(){
        Long userId = 1L;
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);

        when(userRepository.existsById(userId)).thenReturn(true);
        when(followRepository.findByFollowerId(userId, pageable)).thenReturn(Page.empty(pageable));

        Page<UserBasicDto> userBasicDtoPage = followService.findFollowings(userId, page, size);

        assertEquals(0, userBasicDtoPage.getTotalElements());
        verify(userRepository).existsById(userId);
        verify(followRepository).findByFollowerId(userId, pageable);
    }

    // FOLLOW USER BY ID

    @Test
    void followUserById_Success() {
        Long sourceId = 1L;
        Long targetId = 2L;

        User source = new User();
        User target = new User();

        Follow follow = new Follow();
        follow.setFollowing(source);
        follow.setFollower(target);

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(false);
        when(userRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));
        when(followRepository.save(follow)).thenReturn(follow);

        followService.followUserById(sourceId, targetId);

        verify(userRepository, times(2)).findById(anyLong());
        verify(followRepository).existsByFollowerIdAndFollowingId(sourceId, targetId);
        verify(followRepository).save(follow);
        verify(notificationService).createNotification(sourceId, targetId, NotificationType.FOLLOW, null);
    }


    @Test
    void followUserById_selfFollow_throwsException() {
        Long sourceId = 1L;
        Long targetId = 1L;

        SelfServiceException exception = assertThrows(SelfServiceException.class,
                () -> followService.followUserById(sourceId,targetId));

        assertEquals("Ozunu izleye bilmezsen", exception.getMessage());

    }

    @Test
    void followUserById_followerNotFound_throwsException(){
        Long sourceId = 1L;
        Long targetId = 2L;

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(false);
        when(userRepository.findById(sourceId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                ()-> followService.followUserById(sourceId, targetId));

        assertEquals("user tapilmadi", exception.getMessage());
        verify(userRepository).findById(sourceId);
    }


    @Test
    void followUserById_followingNotFound_throwsException () {
        Long sourceId = 1L;
        Long targetId = 2L;

        User source = new User();

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(false);
        when(userRepository.findById(sourceId)).thenReturn(Optional.of(source));
        when(userRepository.findById(targetId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                ()-> followService.followUserById(sourceId, targetId));

        assertEquals("user tapilmadi", exception.getMessage());
        verify(userRepository, times(2)).findById(anyLong());
    }

    @Test
    void followUserById_alreadyFollowing_throwsException () {
        Long sourceId = 1L;
        Long targetId = 2L;

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(true);

        FollowingException exception = assertThrows(FollowingException.class,
                ()-> followService.followUserById(sourceId, targetId));

        assertEquals("useri izleyirsen", exception.getMessage());

    }

    @Test
    void unfollowUserByIdSuccess() {
        Long sourceId = 1L;
        Long targetId = 2L;

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(true);

        followService.unfollowUserById(sourceId, targetId);

        verify(followRepository).existsByFollowerIdAndFollowingId(sourceId,targetId);
        verify(followRepository).deleteByFollowerIdAndFollowingId(sourceId, targetId);
    }

    @Test
    void unfollowUserById_selfUnfollow_throwsException() {
        Long sourceId = 1L;
        Long targetId = 1L;

        SelfServiceException exception = assertThrows(SelfServiceException.class,
                () -> followService.unfollowUserById(sourceId, targetId));

        assertEquals("Ozunu unfollow ede bilmezsen", exception.getMessage());
    }

    @Test
    void unfollowUserById_notFollowing_throwsException() {
        Long sourceId = 1L;
        Long targetId = 2L;

        when(followRepository.existsByFollowerIdAndFollowingId(sourceId, targetId)).thenReturn(false);

        FollowingException exception = assertThrows(FollowingException.class,
                () -> followService.unfollowUserById(sourceId, targetId)    )  ;

        assertEquals("useri izlemirsen", exception.getMessage());

        verify(followRepository).existsByFollowerIdAndFollowingId(sourceId,targetId);
    }

}