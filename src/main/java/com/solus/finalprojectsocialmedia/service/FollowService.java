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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Slf4j
@Service
public class FollowService {
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public Page<UserBasicDto> findFollowers(Long userId, int page, int size) {
        log.debug("findFollowers method started by id: {}, page:{}, size: {}", userId, page, size);

        if (!userRepository.existsById(userId)) throw new NotFoundException("User tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Follow> followPage = followRepository.findByFollowingId(userId, pageable);
        if (followPage.isEmpty()) {
            log.debug("Empty page was successfully sent to id: {}", userId);
            return Page.empty(pageable);
        }
        Page<UserBasicDto> dtoPage = followPage.map(Follow::getFollower).map(userMapper::userToBasicDto);
        log.debug("The full page was successfully sent to id: {}", userId);
        return dtoPage;
    } //test ok

    public Page<UserBasicDto> findFollowings(Long userId, int page, int size) {
        log.debug("findFollowings method started by id: {}, page:{}, size: {}", userId, page, size);

        if (!userRepository.existsById(userId)) throw new NotFoundException("User tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Follow> followPage = followRepository.findByFollowerId(userId, pageable);
        if (followPage.isEmpty()) {
            log.debug("Empty page was successfully sent to id: {}", userId);
            return Page.empty(pageable);
        }
        Page<UserBasicDto> dtoPage = followPage.map(Follow::getFollowing).map(userMapper::userToBasicDto);
        log.debug("The full page was successfully sent to id: {}", userId);
        return dtoPage;
    } //test ok

    @Transactional
    public void followUserById(Long userId, Long targetId) {
        log.info("followUserById method started by id: {}", userId);

        if (userId.equals(targetId))
            throw new SelfServiceException("Ozunu izleye bilmezsen");
        if (followRepository.existsByFollowerIdAndFollowingId(userId, targetId))
            throw new FollowingException("useri izleyirsen");

        User follower = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        User following = userRepository.findById(targetId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowing(following);
        followRepository.save(follow);
        log.info("The operation was completed successfully by id: {}", userId);

        notificationService.createNotification(userId, targetId, NotificationType.FOLLOW, null);
        log.info("Notification sent successfully to id: {}", targetId);

    } //test ok
    @Transactional
    public void unfollowUserById(Long userId, Long targetId) {
        log.info("unfollowUserById method started by id: {}", userId);

        if (userId.equals(targetId)) throw new SelfServiceException("Ozunu unfollow ede bilmezsen");
        if (followRepository.existsByFollowerIdAndFollowingId(userId, targetId)) {
            followRepository.deleteByFollowerIdAndFollowingId(userId, targetId);
            log.info("Follow with id {} successfully deleted by id: {}", targetId, userId);
        } else {
            throw new FollowingException("useri izlemirsen");
        }

    } //test ok

    public boolean checkFollow(Long userId, Long targetId) {
        log.debug("checkFollow method started by id: {}", userId);
        boolean status = followRepository.existsByFollowerIdAndFollowingId(userId, targetId);
        return status;
    }
}
