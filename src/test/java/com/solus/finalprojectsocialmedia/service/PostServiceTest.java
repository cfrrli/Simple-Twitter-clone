package com.solus.finalprojectsocialmedia.service;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.solus.finalprojectsocialmedia.dto.request.PostCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.MediaPathDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.enums.PostType;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.PostMapper;
import com.solus.finalprojectsocialmedia.model.Post;
import com.solus.finalprojectsocialmedia.repository.PostRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private LanguageService languageService;

    @Mock
    private PostRepository postRepository;

    @Mock
    private CustomMongoTemplate mongoTemplate;

    @Mock
    private PostMapper postMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ListOperations<String, String> listOperations;

    @Mock
    private ImageService imageService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Spy
    @InjectMocks
    private PostService postService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(postService, "postMediaTempPath", "path");
        ReflectionTestUtils.setField(postService, "postMediaUsedPath", "pathUsed");
    }

    //createPost

    @Test
    void createPost_shouldCreateCasualPostSuccessfully() {
        Long userId = 1L;
        PostCreateDto createDto = new PostCreateDto();
        createDto.setPostType(PostType.CASUAL);
        UserBasicDto userBasicDto = new UserBasicDto();
        Post post = new Post();

        when(userRepository.convertDtoUser(userId)).thenReturn(Optional.of(userBasicDto));
        doReturn(post).when(postService).primalPostCreate(createDto, userBasicDto);
        when(postRepository.save(post)).thenReturn(post);

        postService.createPost(userId, createDto);

        verify(userRepository).convertDtoUser(userId);
        verify(postService).primalPostCreate(createDto, userBasicDto);
        verify(postRepository).save(post);
    }

    @Test
    void createPost_shouldCreateCommentPostSuccessfully(){
        Long userId = 1L;
        PostCreateDto createDto = new PostCreateDto();
        createDto.setMainPostId("mainPostId");
        createDto.setPostType(PostType.COMMENT);
        UserBasicDto userBasicDto = new UserBasicDto();
        Post post = new Post();
//        post.setPostType(PostType.COMMENT);
        Long targetId = 2L;

        when(userRepository.convertDtoUser(userId)).thenReturn(Optional.of(userBasicDto));
        doReturn(post).when(postService).primalPostCreate(createDto, userBasicDto);
        when(mongoTemplate.findUserIdByPostId(createDto.getMainPostId())).thenReturn(targetId);
        when(postRepository.save(post)).thenReturn(post);

        postService.createPost(userId, createDto);

        verify(userRepository).convertDtoUser(userId);
        verify(postService).primalPostCreate(createDto, userBasicDto);
        verify(mongoTemplate).findUserIdByPostId(createDto.getMainPostId());
        verify(postRepository).save(post);
    }

 @Test
    void createPost_shouldCreateRepostSuccessfully(){
        Long userId = 1L;
        PostCreateDto createDto = new PostCreateDto();
        createDto.setMainPostId("mainPostId");
        createDto.setPostType(PostType.REPOST);
        UserBasicDto userBasicDto = new UserBasicDto();
        Post post = new Post();
        Long targetId = 2L;

        when(userRepository.convertDtoUser(userId)).thenReturn(Optional.of(userBasicDto));
        doReturn(post).when(postService).primalPostCreate(createDto, userBasicDto);
        when(mongoTemplate.findUserIdByPostId(createDto.getRepostPostId())).thenReturn(targetId);
        when(postRepository.save(post)).thenReturn(post);

        postService.createPost(userId, createDto);

        verify(userRepository).convertDtoUser(userId);
        verify(postService).primalPostCreate(createDto, userBasicDto);
        verify(mongoTemplate).findUserIdByPostId(createDto.getRepostPostId());
        verify(postRepository).save(post);
    }


    @Test
    void createPost_shouldThrowNotFoundException_whenUserNotFound(){
        Long userId = 1L;
        PostCreateDto createDto = new PostCreateDto();

        when(userRepository.convertDtoUser(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                ()-> postService.createPost(userId, createDto)) ;

        assertEquals("user tapilamdi", exception.getMessage());
        verify(userRepository).convertDtoUser(userId);




    }


    //primal post create
    @Test
    void shouldCreatePostWithMediaList() {
        PostCreateDto dto = new PostCreateDto();
        dto.setText("Hello world");
        dto.setPathKey("mediaKey");

        UserBasicDto user = new UserBasicDto();
        user.setId(1L);
        user.setUsername("testuser");
        user.setName("Test User");
        user.setProfilePic("pic.jpg");

        List<String> mediaList = List.of("img1.jpg", "img2.jpg");

        when(languageService.detect("Hello world")).thenReturn(IsoCode639_1.EN);
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(listOperations.range("mediaKey", 0, -1))
                .thenReturn(List.of("img1.jpg", "img2.jpg"));

        Post result = postService.primalPostCreate(dto, user);

        assertEquals(1L, result.getUserId());
        assertEquals("testuser", result.getUsername());
        assertEquals("Test User", result.getName());
        assertEquals("pic.jpg", result.getProfilePic());
        assertEquals("Hello world", result.getText());
        assertEquals(IsoCode639_1.EN, result.getTextLanguage());
        assertEquals(mediaList, result.getMediaList());
        assertEquals(0L, result.getLikeCount());
        assertEquals(0L, result.getCommentCount());
    }

    @Test
    void shouldCreatePostWithoutMediaListWhenPathKeyIsNull() {
        PostCreateDto dto = new PostCreateDto();
        dto.setText("Hello");
        dto.setPathKey(null);

        UserBasicDto user = new UserBasicDto();
        user.setId(1L);

        when(languageService.detect("Hello")).thenReturn(IsoCode639_1.EN);

        Post result = postService.primalPostCreate(dto, user);

        assertNull(result.getMediaList());
    }

    @Test
    void shouldSetEmptyMediaListWhenRedisReturnsEmpty() {
        PostCreateDto dto = new PostCreateDto();
        dto.setText("Hello");
        dto.setPathKey("mediaKey");

        UserBasicDto user = new UserBasicDto();

        when(languageService.detect("Hello")).thenReturn(IsoCode639_1.EN);
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(listOperations.range("mediaKey", 0, -1))
                .thenReturn(Collections.emptyList());


        Post result = postService.primalPostCreate(dto, user);

        assertTrue(result.getMediaList().isEmpty());
    }

    //upload Media
    @Test
    void uploadMedia_success() {
        List<MultipartFile> mediaList = List.of(mock(MultipartFile.class), mock(MultipartFile.class));
        List<String> generatedPaths = List.of("img1.jpg", "img2.jpg");
        when(imageService.addMediaList(mediaList, "path")).thenReturn(generatedPaths);
        ListOperations<String, String> listOps = mock(ListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(listOps);

        MediaPathDto result = postService.uploadMedia(mediaList);

        verify(imageService).addMediaList(mediaList, "path");
        verify(listOps).rightPushAll(eq(result.getPathKey()), eq(generatedPaths));
        verify(redisTemplate).expire(eq(result.getPathKey()), eq(2L), eq(TimeUnit.MINUTES));
        assertNotNull(result.getPathKey());
    }

    @Test
    void deletePost_userNotFound_throwException() {
        Long userId = 1L;
        String postId = "post1";
        when(userRepository.existsById(userId)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> postService.deletePost(userId, postId));
        verify(postRepository, never()).delete(any());
        verify(imageService, never()).deleteImage(anyString(), anyList());
        verify(mongoTemplate, never()).decrementCommentCount(any());
    }

    @Test
    void deletePost_postNotFound_throwException() {
        Long userId = 1L;
        String postId = "post1";
        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.findById(postId)).thenReturn(java.util.Optional.empty());
        assertThrows(NotFoundException.class, () -> postService.deletePost(userId, postId));
        verify(postRepository, never()).delete(any());
        verify(imageService, never()).deleteImage(anyString(), anyList());
        verify(mongoTemplate, never()).decrementCommentCount(any());
    }

    @Test
    void deletePost_postNotBelongToUser_throwException() {
        Long userId = 1L;
        String postId = "post1";
        Post post = new Post();
        post.setUserId(2L);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.findById(postId)).thenReturn(java.util.Optional.of(post));
        assertThrows(RuntimeException.class, () -> postService.deletePost(userId, postId));
        verify(postRepository, never()).delete(any());
        verify(imageService, never()).deleteImage(anyString(), anyList());
        verify(mongoTemplate, never()).decrementCommentCount(any());
    }

    @Test
    void deletePost_casualPost_success() {
        Long userId = 1L;
        String postId = "post1";
        Post post = new Post();
        post.setUserId(userId);
        post.setPostType(PostType.CASUAL);
        post.setMediaList(List.of("img1", "img2"));
        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.findById(postId)).thenReturn(java.util.Optional.of(post));

        postService.deletePost(userId, postId);

        verify(postRepository).delete(post);
        verify(imageService).deleteImage("pathUsed", List.of("img1", "img2"));
        verify(mongoTemplate, never()).decrementCommentCount(any());
    }

    @Test
    void deletePost_commentPost_success() {
        Long userId = 1L;
        String postId = "post1";
        Post post = new Post();
        post.setUserId(userId);
        post.setPostType(PostType.COMMENT);
        post.setMediaList(List.of("img1", "img2"));
        post.setMainPostId("mainPost1");
        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.findById(postId)).thenReturn(java.util.Optional.of(post));

        postService.deletePost(userId, postId);

        verify(postRepository).delete(post);
        verify(imageService).deleteImage("pathUsed", List.of("img1", "img2"));
        verify(mongoTemplate).decrementCommentCount("mainPost1");
    }

    @Test
    void findUserPosts_userNotFound_throwException() {
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> postService.findUserPosts(userId, 0, 10));
        verify(postRepository, never()).findAllByUserId(anyLong(), any());
    }

    @Test
    void findUserPosts_userHasPosts_success() {
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Post post1 = new Post();
        post1.setId("p1");
        Post post2 = new Post();
        post2.setId("p2");

        Page<Post> postPage = new PageImpl<>(List.of(post1, post2));
        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.findAllByUserId(userId, pageable)).thenReturn(postPage);

        PostDto dto1 = new PostDto();
        dto1.setId("p1");
        PostDto dto2 = new PostDto();
        dto2.setId("p2");
        when(postMapper.postToPostDto(post1)).thenReturn(dto1);
        when(postMapper.postToPostDto(post2)).thenReturn(dto2);

        Page<PostDto> result = postService.findUserPosts(userId, 0, 10);

        assertEquals(2, result.getContent().size());
        assertEquals("p1", result.getContent().get(0).getId());
        assertEquals("p2", result.getContent().get(1).getId());
        verify(postRepository).findAllByUserId(userId, pageable);
    }

    @Test
    void findPostReposts_postNotFound_throwException() {
        String postId = "post1";
        when(postRepository.existsById(postId)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> postService.findPostReposts(postId, 0, 10));
        verify(postRepository, never()).findAllByRepostPostId(anyString(), any());
    }

    @Test
    void findPostReposts_postHasReposts_success() {
        String postId = "post1";
        Pageable pageable = PageRequest.of(0, 10);
        Post repost1 = new Post();
        repost1.setId("r1");
        Post repost2 = new Post();
        repost2.setId("r2");

        Page<Post> repostPage = new org.springframework.data.domain.PageImpl<>(List.of(repost1, repost2));
        when(postRepository.existsById(postId)).thenReturn(true);
        when(postRepository.findAllByRepostPostId(postId, pageable)).thenReturn(repostPage);

        PostDto dto1 = new PostDto();
        dto1.setId("r1");
        PostDto dto2 = new PostDto();
        dto2.setId("r2");
        when(postMapper.postToPostDto(repost1)).thenReturn(dto1);
        when(postMapper.postToPostDto(repost2)).thenReturn(dto2);

        Page<PostDto> result = postService.findPostReposts(postId, 0, 10);

        assertEquals(2, result.getContent().size());
        assertEquals("r1", result.getContent().get(0).getId());
        assertEquals("r2", result.getContent().get(1).getId());
        verify(postRepository).findAllByRepostPostId(postId, pageable);
    }

    @Test
    void findPostComments_postNotFound_throwException() {
        String postId = "post1";
        when(postRepository.existsById(postId)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> postService.findPostComments(postId, 0, 10));
        verify(postRepository, never()).findAllByMainPostId(anyString(), any());
    }

    @Test
    void findPostComments_postHasComments_success() {
        String postId = "post1";
        Pageable pageable = PageRequest.of(0, 10);
        Post comment1 = new Post();
        comment1.setId("c1");
        Post comment2 = new Post();
        comment2.setId("c2");

        Page<Post> commentPage = new org.springframework.data.domain.PageImpl<>(List.of(comment1, comment2));
        when(postRepository.existsById(postId)).thenReturn(true);
        when(postRepository.findAllByMainPostId(postId, pageable)).thenReturn(commentPage);

        PostDto dto1 = new PostDto();
        dto1.setId("c1");
        PostDto dto2 = new PostDto();
        dto2.setId("c2");
        when(postMapper.postToPostDto(comment1)).thenReturn(dto1);
        when(postMapper.postToPostDto(comment2)).thenReturn(dto2);

        Page<PostDto> result = postService.findPostComments(postId, 0, 10);

        assertEquals(2, result.getContent().size());
        assertEquals("c1", result.getContent().get(0).getId());
        assertEquals("c2", result.getContent().get(1).getId());
        verify(postRepository).findAllByMainPostId(postId, pageable);
    }
}