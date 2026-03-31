package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.PostCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.MediaPathDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.service.listener.PostCreateEvent;
import com.solus.finalprojectsocialmedia.enums.PostType;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.exception.UnauthorizedRequestException;
import com.solus.finalprojectsocialmedia.mapper.PostMapper;
import com.solus.finalprojectsocialmedia.model.Post;
import com.solus.finalprojectsocialmedia.repository.PostRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Log4j2
@RequiredArgsConstructor
@Service
public class PostService {
    private final LanguageService languageService;
    private final PostRepository postRepository;
    private final CustomMongoTemplate mongoTemplate;
    private final PostMapper postMapper;
    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;
    private final ImageService imageService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher applicationEventPublisher;
    @Value("${app.postMedia.temp.dir}")
    private String postMediaTempPath;
    @Value("${app.postMedia.used.dir}")
    private String postMediaUsedPath;

    public Page<PostDto> findAll(int page, int size) {
        log.debug("findAll method started. Page:{}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAll(pageable);
        if (postPage.isEmpty()) {
            log.debug("Empty page sent");
            return Page.empty();
        }
        Page<PostDto> dtoPage = postPage.map(postMapper::postToPostDto);
        log.debug("Posts were sent");
        return dtoPage;

    }

    public PostDto findById(String postId) {
        log.debug("findById method started. Post id: {}", postId);
        Post post = postRepository.findById(postId).orElseThrow(() -> new NotFoundException("post tapilmadi"));
        PostDto postDto = postMapper.postToPostDto(post);
        log.debug("post finded: Post id: {}", postId);
        return postDto;
    }

    public Post primalPostCreate(PostCreateDto createDto, UserBasicDto userBasicDto) {
        log.info("primalPostCreate method started");
        Post post = new Post();
        post.setUserId(userBasicDto.getId());
        post.setUsername(userBasicDto.getUsername());
        post.setName(userBasicDto.getName());
        post.setProfilePic(userBasicDto.getProfilePic());
        post.setText(createDto.getText());
        post.setLikeCount(0L);
        post.setCommentCount(0L);
        post.setPostType(PostType.CASUAL);
        post.setTextLanguage(languageService.detect(createDto.getText()));
        log.info("text language found");
        if (createDto.getPathKey() != null) {
            List<String> mediaPathList = redisTemplate.opsForList().range(createDto.getPathKey(), 0, -1);
            post.setMediaList(mediaPathList);
            log.info("media list from Redis key {}: {}", createDto.getPathKey(), mediaPathList);
        }
        return post;
    }

    @Transactional
    public void createPost(Long userId, PostCreateDto createDto) {
        log.info("createPost method started by user id: {}", userId);
        UserBasicDto userBasicDto = userRepository.convertDtoUser(userId).orElseThrow(() -> new NotFoundException("user tapilamdi"));
        log.info("user found and convert to UserBasicDto bu user id: {}", userId);
        Post post = primalPostCreate(createDto, userBasicDto);
        post.setPostType(createDto.getPostType());
        Long targetId = null;
        switch (post.getPostType()) {
            case COMMENT -> {
                post.setMainPostId(createDto.getMainPostId());
                targetId = mongoTemplate.findUserIdByPostId(createDto.getMainPostId());
                log.info("target user id: {} found for comment notification", targetId);
            }
            case REPOST -> {
                post.setRepostPostId(createDto.getRepostPostId());
                targetId = mongoTemplate.findUserIdByPostId(createDto.getRepostPostId());
                log.info("target user id: {} found for repost notification", targetId);
            }
        }
        post = postRepository.save(post);
        log.info("post saved by user id: {}", userId);
        applicationEventPublisher.publishEvent(PostCreateEvent.builder()
                .senderId(userId)
                .targetId(targetId)
                .mainPostId(post.getMainPostId())
                .repostPostId(post.getRepostPostId())
                .savedPostId(post.getId())
                .postType(post.getPostType())
                .mediaList(post.getMediaList())
                .pathKey(createDto.getPathKey())
                .build()

        );
        log.info("event published, user id: {}", userId);

    }


    public MediaPathDto uploadMedia(List<MultipartFile> mediaList) {
        log.debug("uploadMedia method started");
        List<String> mediaPathList = imageService.addMediaList(mediaList, postMediaTempPath);
        log.debug("medias saved to local storage and path list returned");
        String pathKey = UUID.randomUUID().toString();
        redisTemplate.opsForList().rightPushAll(pathKey, mediaPathList);
        log.debug("Path list redise kaydedildi");
        redisTemplate.expire(pathKey, 2, TimeUnit.MINUTES);
        MediaPathDto pathDto = new MediaPathDto();
        pathDto.setPathKey(pathKey);
        log.debug("path key sent");
        return pathDto;
    }

    @Transactional
    public void deletePost(Long userId, String postId) {
        log.debug("deletePost method started bu iser id: {}", userId);
        if (!userRepository.existsById(userId)) throw new NotFoundException("User tapilmadi");
        Post post = postRepository.findById(postId).orElseThrow(() -> new NotFoundException("post tapilmadi"));
        if (post.getUserId().equals(userId)) {

            if (post.getPostType().equals(PostType.COMMENT)) mongoTemplate.decrementCommentCount(post.getMainPostId());
            List<String> mediaList = post.getMediaList();
            postRepository.delete(post);
            log.debug("post deleted");
            imageService.deleteImage(postMediaUsedPath, mediaList);
            log.debug("medias of post are deleted");
        } else {
            throw new UnauthorizedRequestException("post usere aid deyil");
        }

    }


    public Page<PostDto> findUserPosts(Long userId, int page, int size) {
        log.debug("findUserPosts started. userId: {}, page: {}, size: {}", userId, page, size);
        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAllByUserId(userId, pageable);

        Page<PostDto> dtoPage = postPage.map(postMapper::postToPostDto);
        log.debug("User posts fetched successfully. userId: {}, totalPosts: {}", userId, dtoPage.getTotalElements());

        return dtoPage;
    }

    public Page<PostDto> findPostReposts(String postId, int page, int size) {
        log.debug("findPostReposts started. postId: {}, page: {}, size: {}", postId, page, size);
        if (!postRepository.existsById(postId)) throw new NotFoundException("post tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAllByRepostPostId(postId, pageable);
        Page<PostDto> postDtoPage = postPage.map(postMapper::postToPostDto);
        log.debug("Reposts fetched successfully. postId: {}, totalReposts: {}", postId, postDtoPage.getTotalElements());

        return postDtoPage;
    }

    public Page<PostDto> findPostComments(String postId, int page, int size) {
        log.debug("findPostComments started. postId: {}, page: {}, size: {}", postId, page, size);
        if (!postRepository.existsById(postId)) throw new NotFoundException("post tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAllByMainPostId(postId, pageable);
        Page<PostDto> postDtoPage = postPage.map(postMapper::postToPostDto);
        log.debug("Comments fetched successfully. postId: {}, totalComments: {}", postId, postDtoPage.getTotalElements());

        return postDtoPage;
    }

    @Transactional
    public void deletePostByAdmin(Long userId, String postId) {
        log.info("Admin delete request. adminId: {}, postId: {}", userId, postId);
        Post post = postRepository.findById(postId).orElseThrow(() -> new NotFoundException("post tapilmadi"));
        List<String> mediaList = post.getMediaList();
        if (!mediaList.isEmpty()) imageService.deleteImage(postMediaUsedPath, mediaList);

        postRepository.deleteById(postId);
        log.info("Post deleted by admin. adminId: {}, postId: {}", userId, postId);
    }

    public Page<PostDto> getMyPosts(Long userId, int page, int size) {
        log.debug("getMyPosts started by user id: {}", userId);
        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAllByUserId(userId, pageable);
        Page<PostDto> postDtoPage = postPage.map(postMapper::postToPostDto);
        log.debug("Posts fetched successfully.user id: {}, posts size: {}", userId, postDtoPage.getTotalElements());

        return postDtoPage;
    }
}
