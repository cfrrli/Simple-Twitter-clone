package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.enums.NotificationType;
import com.solus.finalprojectsocialmedia.exception.AlreadyLikedException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.PostMapper;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.Like;
import com.solus.finalprojectsocialmedia.model.Post;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.LikeRepository;
import com.solus.finalprojectsocialmedia.repository.PostRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class LikeService {
    private final LikeRepository likeRepository;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CustomMongoTemplate mongoTemplate;
    private final PostMapper postMapper;
    private final NotificationService notificationService;

    public Page<PostDto> findPostsLikedByUser(Long userId, int page, int size) {
        log.debug("findPostsLikedByUser method started by user id: {}, page:{}, size: {}",userId, page, size);

        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Like> likePage = likeRepository.findLikesByUserIs(user, pageable);
        if (likePage.isEmpty()) {
            log.debug("Empty page sent to user id: {}", userId);
            return Page.empty();
        }
        List<String> postIdList = likePage.stream().map(Like::getPostId).toList();
        List<Post> postList = postRepository.findAllById(postIdList);
        List<PostDto> postDtoList = postList.stream().map(postMapper::postToPostDto).toList();
        Page<PostDto> postDtoPage = new PageImpl<>(postDtoList, pageable, likePage.getTotalElements());
        log.debug("Posts were sent to user id: {}", userId);

        return postDtoPage;
    }  //rest ok

    public Page<UserBasicDto> findUsersWhoLikedPost(String postId, int page, int size) {
        log.debug("findPostsLikedByUser method started by post id: {}, page:{}, size: {}",postId, page, size);

        if(!postRepository.existsById(postId)) throw new NotFoundException("post taplmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Like> likePage = likeRepository.findLikesByPostId(postId, pageable);
        if (likePage.isEmpty()) {
            log.debug("Empty page sent to post id: {}", postId);
            return Page.empty();
        }
        Page<UserBasicDto> dtoPage = likePage.map(like -> userMapper.userToBasicDto(like.getUser()));
        log.debug("UserBasicDtos were sent to post id: {}", postId);


        return dtoPage;
    }  // test ok

    @Transactional
    public void likePost(Long userId, String postId) {
        log.debug("likePost method started by user id: {}",userId);

        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        if (likeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new AlreadyLikedException("like etmisen");
        }
        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("post tapilmadi");
        }


        mongoTemplate.incrementLike(postId);
        log.debug("The number of likes of the post has been increased. Post id: {}", postId);

        Like like = new Like();
        like.setPostId(postId);
        like.setUser(userRepository.getReferenceById(userId));
        likeRepository.save(like);
        log.debug("Like, saved to repository. Post id: {}, User id: {}", postId, userId);
        Long targetUserId = mongoTemplate.findUserIdByPostId(postId);
        notificationService.createNotification(userId, targetUserId, NotificationType.LIKE, postId);
        log.debug("A notification has been sent to the post owner. Target id: {}, Sender id: {}", targetUserId, userId);
    }  //test ok

    @Transactional
    public void unlikePost(Long userId, String postId) {
        log.debug("unlikePost method started by user id: {}",userId);

        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        int deletedCount = likeRepository.deleteByUserIdAndPostId(userId, postId);
        if (deletedCount == 0) {
            throw new NotFoundException("like tapilmadi");
        }
        log.debug("Like deleted");
        mongoTemplate.decrementLike(postId);
        log.debug("The number of likes of the post has been secremented. Post id: {}", postId);

    }


    public boolean checkLike(Long userId, String postId) {
        log.debug("checkLike method started by user id: {}",userId);
        return likeRepository.existsByUserIdAndPostId(userId, postId);
    }
}
