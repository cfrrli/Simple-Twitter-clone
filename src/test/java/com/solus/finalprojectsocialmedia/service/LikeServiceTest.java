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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {
    @Mock
    private  LikeRepository likeRepository;
    @Mock
    private  UserMapper userMapper;
    @Mock
    private  UserRepository userRepository;
    @Mock
    private  PostRepository postRepository;
    @Mock
    private  CustomMongoTemplate mongoTemplate;
    @Mock
    private  PostMapper postMapper;
    @Mock
    private  NotificationService notificationService;

    @InjectMocks
    private LikeService likeService;

    // find posts liked bu user

    @Test
    void findPostsLikedByUser_UserExistsWithLikes_ReturnsPostDtoPage(){
        Long userId = 1L;
        int page = 0;
        int size =2;
        Pageable pageable = PageRequest.of(page, size);
        User user = new User();
        Like likeOne = new Like();
        likeOne.setPostId("postOne");
        Like likeTwo = new Like();
        likeTwo.setPostId("postTwo");
        List<Like> likeList = List.of(likeOne, likeTwo);
        Page<Like> likePage = new PageImpl<> (likeList, pageable, likeList.size());
        List<String> postIdList = List.of("postOne" , "postTwo");
        Post postOne = new Post();
        Post postTwo = new Post();
        List<Post> postList = List.of(postOne, postTwo);
        PostDto dtoOne = new PostDto();
        PostDto dtoTwo = new PostDto();
        List<PostDto> dtoList = List.of(dtoOne, dtoTwo);
        Page<PostDto> dtoPage = new PageImpl<> (dtoList, pageable, dtoList.size());


        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(likeRepository.findLikesByUserIs(user, pageable)).thenReturn(likePage);
        when(postRepository.findAllById(postIdList)).thenReturn(postList);
        when(postMapper.postToPostDto(postOne)).thenReturn(dtoOne);
        when(postMapper.postToPostDto(postTwo)).thenReturn(dtoTwo);


        Page<PostDto> result = likeService.findPostsLikedByUser(userId, page, size);

        assertEquals(2, result.getTotalElements());
        assertEquals(dtoPage, result);
        verify(userRepository).findById(userId);
        verify(likeRepository).findLikesByUserIs(user, pageable);
        verify(postRepository).findAllById(postIdList);
        verify(postMapper, times(2)).postToPostDto(any(Post.class));

    }

    @Test
    void findPostsLikedByUser_UserExistsWithNoLikes_ReturnsEmptyPage() {
        Long userId = 1L;
        int page = 0;
        int size =2;
        Pageable pageable = PageRequest.of(page, size);
        User user = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(likeRepository.findLikesByUserIs(user, pageable)).thenReturn(Page.empty());

        Page<PostDto> result = likeService.findPostsLikedByUser(userId, page, size);

        assertEquals(0, result.getTotalElements());
        assertEquals(Page.empty(), result);
        verify(userRepository).findById(userId);
        verify(likeRepository).findLikesByUserIs(user, pageable);

    }

    @Test
    void findPostsLikedByUser_UserDoesNotExist_ThrowsNotFoundException() {
        Long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> likeService.findPostsLikedByUser(userId, 0, 2));

        assertEquals("user tapilmadi", exception.getMessage());
        verify(userRepository).findById(userId);



    }


    //findUsersWhoLikedPost

    @Test
    void findUsersWhoLikedPost_PostExistsWithLikes_ReturnsUserBasicDtoPage() {
        String postId = "post";
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);
        Like likeOne = new Like();
        User userOne = new User();
        likeOne.setUser(userOne);
        Like likeTwo = new Like();
        User userTwo = new User();
        likeTwo.setUser(userTwo);
        List<Like> likeList = List.of(likeOne, likeTwo);
        Page<Like> likePage = new PageImpl<>(likeList, pageable, likeList.size());
        UserBasicDto dtoOne = new UserBasicDto();
        UserBasicDto dtoTwo = new UserBasicDto();
        List<UserBasicDto> dtoList = List.of(dtoOne, dtoTwo);
        Page<UserBasicDto> dtoPage = new PageImpl<>(dtoList, pageable, dtoList.size());

        when(postRepository.existsById(postId)).thenReturn(true);
        when(likeRepository.findLikesByPostId(postId, pageable)).thenReturn(likePage);
        when(userMapper.userToBasicDto(userOne)).thenReturn(dtoOne);
        when(userMapper.userToBasicDto(userTwo)).thenReturn(dtoTwo);

        Page<UserBasicDto> result = likeService.findUsersWhoLikedPost(postId, page, size);

        assertEquals(dtoPage.getTotalElements(), result.getTotalElements());
        verify(postRepository).existsById(postId);
        verify(likeRepository).findLikesByPostId(postId, pageable);
        verify(userMapper, times(2)).userToBasicDto(any(User.class));

    }

    @Test
    void findUsersWhoLikedPost_PostExistsButNoLikes_ReturnsEmptyPage() {

        String postId = "post";
        int page = 0;
        int size = 2;

        Pageable pageable = PageRequest.of(page, size);

        Page<Like> emptyLikePage =Page.empty();

        when(postRepository.existsById(postId)).thenReturn(true);
        when(likeRepository.findLikesByPostId(postId, pageable)).thenReturn(emptyLikePage);

        Page<UserBasicDto> result = likeService.findUsersWhoLikedPost(postId, page, size);

        assertTrue(result.isEmpty());

        verify(postRepository).existsById(postId);
        verify(likeRepository).findLikesByPostId(postId, pageable);
        verify(userMapper, never()).userToBasicDto(any());
    }

    @Test
    void findUsersWhoLikedPost_PostNotFound_ThrowsNotFoundException() {

        String postId = "post";

        when(postRepository.existsById(postId)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> likeService.findUsersWhoLikedPost(postId, 0, 2));

        verify(postRepository).existsById(postId);
        verify(likeRepository, never()).findLikesByPostId(any(), any());
    }

    // likePost

    @Test
    void likePost_Success() {

        Long userId = 1L;
        String postId = "post";

        User user = new User();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(likeRepository.existsByUserIdAndPostId(userId, postId)).thenReturn(false);
        when(postRepository.existsById(postId)).thenReturn(true);
        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(mongoTemplate.findUserIdByPostId(postId)).thenReturn(2L);

        likeService.likePost(userId, postId);

        verify(userRepository).existsById(userId);
        verify(likeRepository).existsByUserIdAndPostId(userId, postId);
        verify(postRepository).existsById(postId);

        verify(mongoTemplate).incrementLike(postId);

        verify(likeRepository).save(any(Like.class));

        verify(notificationService)
                .createNotification(userId, 2L, NotificationType.LIKE, postId);
    }

    @Test
    void likePost_UserNotFound_ThrowsNotFoundException() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> likeService.likePost(userId, postId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).existsById(userId);
        verify(likeRepository, never()).existsByUserIdAndPostId(any(), any());
    }


    @Test
    void likePost_AlreadyLiked_ThrowsAlreadyLikedException() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(likeRepository.existsByUserIdAndPostId(userId, postId)).thenReturn(true);

        AlreadyLikedException exception =  assertThrows(AlreadyLikedException.class,
                () -> likeService.likePost(userId, postId));

        assertEquals ("like etmisen", exception.getMessage());
        verify(userRepository).existsById(userId);
        verify(likeRepository).existsByUserIdAndPostId(userId, postId);

        verify(postRepository, never()).existsById(any());
    }

    @Test
    void likePost_PostNotFound_ThrowsNotFoundException() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(likeRepository.existsByUserIdAndPostId(userId, postId)).thenReturn(false);
        when(postRepository.existsById(postId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> likeService.likePost(userId, postId));

        assertEquals("post tapilmadi", exception.getMessage());

        verify(userRepository).existsById(userId);
        verify(likeRepository).existsByUserIdAndPostId(userId, postId);
        verify(postRepository).existsById(postId);

        verify(mongoTemplate, never()).incrementLike(any());
    }


    // unlikePost

    @Test
    void unlikePost_Success() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(likeRepository.deleteByUserIdAndPostId(userId, postId)).thenReturn(1);

        likeService.unlikePost(userId, postId);

        verify(userRepository).existsById(userId);
        verify(likeRepository).deleteByUserIdAndPostId(userId, postId);
        verify(mongoTemplate).decrementLike(postId);
    }


    @Test
    void unlikePost_UserNotFound_ThrowsNotFoundException() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> likeService.unlikePost(userId, postId));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository).existsById(userId);
        verify(likeRepository, never()).deleteByUserIdAndPostId(any(), any());
    }

    @Test
    void unlikePost_LikeNotFound_ThrowsNotFoundException() {

        Long userId = 1L;
        String postId = "post";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(likeRepository.deleteByUserIdAndPostId(userId, postId)).thenReturn(0);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> likeService.unlikePost(userId, postId));

        assertEquals("like tapilmadi", exception.getMessage());

        verify(userRepository).existsById(userId);
        verify(likeRepository).deleteByUserIdAndPostId(userId, postId);
        verify(mongoTemplate, never()).decrementLike(any());
    }



























}