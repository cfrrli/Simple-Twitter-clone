package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.BookmarkDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.exception.AlreadyExistsException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.PostMapper;
import com.solus.finalprojectsocialmedia.model.Bookmark;
import com.solus.finalprojectsocialmedia.model.Post;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.BookmarkRepository;
import com.solus.finalprojectsocialmedia.repository.PostRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookmarkServiceTest {
    @Mock
    private BookmarkRepository bookmarkRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PostRepository postRepository;
    @Mock
    private PostMapper postMapper;

    @InjectMocks
    private BookmarkService bookmarkService;



    // FINDBOOKMARKS

    @Test
    void findBookmarks_success() {
        Long userId = 1L;
        int page = 0;
        int size = 2;
        User user = new User();
        user.setId(userId);

        Bookmark b1 = new Bookmark();
        b1.setPostId("post1");
        b1.setUser(user);
        Bookmark b2 = new Bookmark();
        b2.setPostId("post2");
        b2.setUser(user);
        List<Bookmark> bookmarks = List.of(b1, b2);

        Page<Bookmark> bookmarkPage = new PageImpl<>(bookmarks, PageRequest.of(page, size), bookmarks.size());

        Post post1 = new Post();
        post1.setId("post1");
        Post post2 = new Post();
        post2.setId("post2");

        PostDto dto1 = new PostDto();
        dto1.setId("post1");
        PostDto dto2 = new PostDto();
        dto2.setId("post2");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(bookmarkRepository.findAllByUser(eq(user), any(Pageable.class))).thenReturn(bookmarkPage);
        when(postRepository.findAllById(List.of("post1", "post2"))).thenReturn(List.of(post1, post2));
        when(postMapper.postToPostDto(post1)).thenReturn(dto1);
        when(postMapper.postToPostDto(post2)).thenReturn(dto2);

        Page<PostDto> result = bookmarkService.findBookmarks(userId, page, size);

        assertEquals(2, result.getContent().size());
        assertEquals("post1", result.getContent().get(0).getId());
        assertEquals("post2", result.getContent().get(1).getId());
        assertEquals(bookmarks.size(), result.getTotalElements());
    }

    @Test
    void findBookmarks_emptyBookmarks_returnsEmptyPage() {
        Long userId = 1L;
        int page = 0;
        int size = 10;
        User user = new User();
        user.setId(userId);

        Page<Bookmark> emptyBookmarkPage = new PageImpl<>(List.of(), PageRequest.of(page, size), 0);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(bookmarkRepository.findAllByUser(eq(user), any(Pageable.class))).thenReturn(emptyBookmarkPage);

        Page<PostDto> result = bookmarkService.findBookmarks(userId, page, size);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void findBookmarks_userNotFound_throwsNotFoundException() {
        Long userId = 999L;
        int page = 0;
        int size = 10;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookmarkService.findBookmarks(userId, page, size));

        assertEquals("user tapilmadi", exception.getMessage());
    }

    @Test
    void findBookmarks_paginationTest() {
        Long userId = 1L;
        int page = 1;
        int size = 1;
        User user = new User();
        user.setId(userId);

        Bookmark b1 = new Bookmark();
        b1.setPostId("post1");
        b1.setUser(user);
        List<Bookmark> bookmarks = List.of(b1);

        Page<Bookmark> bookmarkPage = new PageImpl<>(bookmarks, PageRequest.of(page, size), 3);

        Post post1 = new Post();
        post1.setId("post1");
        PostDto dto1 = new PostDto();
        dto1.setId("post1");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(bookmarkRepository.findAllByUser(eq(user), any(Pageable.class))).thenReturn(bookmarkPage);
        when(postRepository.findAllById(List.of("post1"))).thenReturn(List.of(post1));
        when(postMapper.postToPostDto(post1)).thenReturn(dto1);

        Page<PostDto> result = bookmarkService.findBookmarks(userId, page, size);

        assertEquals(1, result.getContent().size());
        assertEquals("post1", result.getContent().get(0).getId());
        assertEquals(3, result.getTotalElements()); // totalElements should reflect total bookmarks
    }


    //CRETE BOOKMARK


    @Test
    void createBookmark_success() {
        Long userId = 1L;
        BookmarkDto dto = new BookmarkDto();
        dto.setPostId("postId");

        User user = new User();

        Bookmark bookmark = new Bookmark();
        bookmark.setId(1L);
        bookmark.setUser(user);
        bookmark.setPostId(dto.getPostId());


        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.existsById(dto.getPostId())).thenReturn(true);
        when(bookmarkRepository.existsByUserIdAndPostId(userId, dto.getPostId())).thenReturn(false);
        when(userRepository.getReferenceById(userId)).thenReturn(user);

        bookmarkService.createBookmark(userId, dto);

        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(dto.getPostId());
        verify(bookmarkRepository).existsByUserIdAndPostId(userId, dto.getPostId());
        verify(bookmarkRepository).save(any(Bookmark.class));

    }

    @Test
    void createBookmark_userNotFound_shouldThrowNotFoundException() {
        Long userId = 1L;
        BookmarkDto dto = new BookmarkDto();
        dto.setPostId("postId");

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookmarkService.createBookmark(userId, dto));

        assertEquals("user tapilmadi", exception.getMessage());


        verify(userRepository).existsById(userId);
        verify(postRepository, never()).existsById(dto.getPostId());
        verify(bookmarkRepository, never()).existsByUserIdAndPostId(userId, dto.getPostId());
        verify(bookmarkRepository, never()).save(any(Bookmark.class));

    }

    @Test
    void createBookmark_postNotFound_shouldThrowNotFoundException() {
        Long userId = 1L;
        BookmarkDto dto = new BookmarkDto();
        dto.setPostId("postId");

        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.existsById(dto.getPostId())).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookmarkService.createBookmark(userId, dto));

        assertEquals("post tapilmadi", exception.getMessage());


        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(dto.getPostId());
        verify(bookmarkRepository, never()).existsByUserIdAndPostId(userId, dto.getPostId());
        verify(bookmarkRepository, never()).save(any(Bookmark.class));

    }

    @Test
    void createBookmark_alreadyExists_shouldThrowAlreadyExistsException() {
        Long userId = 1L;
        BookmarkDto dto = new BookmarkDto();
        dto.setPostId("postId");

        when(userRepository.existsById(userId)).thenReturn(true);
        when(postRepository.existsById(dto.getPostId())).thenReturn(true);
        when(bookmarkRepository.existsByUserIdAndPostId(userId, dto.getPostId())).thenReturn(true);

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> bookmarkService.createBookmark(userId, dto));

        assertEquals("bele bir bookmark var", exception.getMessage());


        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(dto.getPostId());
        verify(bookmarkRepository).existsByUserIdAndPostId(userId, dto.getPostId());
        verify(bookmarkRepository, never()).save(any(Bookmark.class));


    }


    //DELETE BOOKMARK

    @Test
    void deleteBookmark_success() {
        Long userId = 1L;
        String postId = "postId";

        User user = new User();
        user.setId(userId);

        Bookmark bookmark = new Bookmark();
        bookmark.setId(1L);
        bookmark.setPostId(postId);
        bookmark.setUser(user);

        when(bookmarkRepository.findByUserIdAndPostId(userId, postId)).thenReturn(Optional.of(bookmark));
        bookmarkService.deleteBookmark(userId, postId);

        verify(bookmarkRepository).findByUserIdAndPostId(userId, postId);
        verify(bookmarkRepository).delete(bookmark);

    }

    @Test
    void deleteBookmark_notFound_shouldThrowNotFoundException() {
        Long userId = 1L;
        String postId = "postId";

        User user = new User();
        user.setId(userId);

        Bookmark bookmark = new Bookmark();
        bookmark.setPostId(postId);
        bookmark.setId(1L);
        bookmark.setUser(user);

        when(bookmarkRepository.findByUserIdAndPostId(userId, postId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookmarkService.deleteBookmark(userId, postId));

        assertEquals("bookmark tapilmadi", exception.getMessage());
        verify(bookmarkRepository).findByUserIdAndPostId(userId, postId);
        verify(bookmarkRepository, never()).delete(bookmark);

    }

    @Test
    void deleteBookmark_notOwner_shouldNotDelete() {
        Long userId = 1L;
        String postId = "postId";

        User user = new User();
        user.setId(userId);

        Bookmark bookmark = new Bookmark();
        bookmark.setId(2L);
        bookmark.setPostId(postId);
        bookmark.setUser(user);

        when(bookmarkRepository.findByUserIdAndPostId(userId, postId)).thenReturn(Optional.of(bookmark));
        bookmarkService.deleteBookmark(userId, postId);

        verify(bookmarkRepository).findByUserIdAndPostId(userId, postId);

    }


    // CHECK BOOKMARK


    @Test
    void checkBookmark() {
        Long userId = 1L;
        String postId = "postId";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(bookmarkRepository.existsByUserIdAndPostId(userId, postId)).thenReturn(true);

        boolean check = bookmarkService.checkBookmark(userId, postId);

        assertTrue(check);
        verify(userRepository).existsById(userId);
        verify(bookmarkRepository).existsByUserIdAndPostId(userId, postId);

    }


    @Test
    void checkBookmark_userNotFound_shouldThrowNotFoundException() {
        Long userId = 1L;
        String postId = "postId";

        when(userRepository.existsById(userId)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookmarkService.checkBookmark(userId, postId));

        assertEquals("user tapilmadi", exception.getMessage());
        verify(userRepository).existsById(userId);
        verify(bookmarkRepository,never()).existsByUserIdAndPostId(userId, postId);


    }

    @Test
    void checkBookmark_bookmarkNotExists_shouldReturnFalse() {
        Long userId = 1L;
        String postId = "postId";

        when(userRepository.existsById(userId)).thenReturn(true);
        when(bookmarkRepository.existsByUserIdAndPostId(userId, postId)).thenReturn(false);

        boolean check = bookmarkService.checkBookmark(userId, postId);

        assertFalse(check);
        verify(userRepository).existsById(userId);
        verify(bookmarkRepository).existsByUserIdAndPostId(userId, postId);




    }


}