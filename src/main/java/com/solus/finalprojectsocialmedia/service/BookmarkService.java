package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.BookmarkDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.exception.AlreadyExistsException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.PostMapper;
import com.solus.finalprojectsocialmedia.model.Bookmark;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.BookmarkRepository;
import com.solus.finalprojectsocialmedia.repository.PostRepository;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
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
public class BookmarkService {
    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostMapper postMapper;


    public Page<PostDto> findBookmarks(Long userId, int page, int size) {
        log.debug("findBookmarks method started by user id: {}, page:{}, size: {}",userId, page, size);

        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        Pageable pageable = PageRequest.of(page, size);
        Page<Bookmark> bookmarkPage = bookmarkRepository.findAllByUser(user, pageable);

        if (bookmarkPage.isEmpty()) {
            log.debug("Empty page sent to id: {}", userId);

            return Page.empty();
        }

        List<String> postIdList = bookmarkPage.stream().map(Bookmark::getPostId).toList();
        List<PostDto> postDtoList = postRepository.findAllById(postIdList).stream().map(postMapper::postToPostDto).toList();
        Page<PostDto> postDtoPage = new PageImpl<>(postDtoList, pageable, bookmarkPage.getTotalElements());
        log.debug("Bookmarks were sent to user id: {}", userId);
        return postDtoPage;
    }  //test ok

    @Transactional
    public void createBookmark(Long userId, BookmarkDto bookmarkDto) {
        log.debug("createBookmark method started by user id: {}",userId);

        if (!userRepository.existsById(userId)) throw new NotFoundException("user tapilmadi");
        if (!postRepository.existsById(bookmarkDto.getPostId())) throw new NotFoundException("post tapilmadi");
        if (bookmarkRepository.existsByUserIdAndPostId(userId, bookmarkDto.getPostId())) throw new AlreadyExistsException("bele bir bookmark var");
        Bookmark bookmark = new Bookmark();
        bookmark.setUser(userRepository.getReferenceById(userId));
        bookmark.setPostId(bookmarkDto.getPostId());
        bookmarkRepository.save(bookmark);
        log.debug("Bookmark successfully saved by user id: {}",userId);
    }  //test ok


    public void deleteBookmark(Long userId, String postId) {
        log.debug("deleteBookmark method started by user id: {}",userId);
        Bookmark bookmark = bookmarkRepository.findByUserIdAndPostId(userId, postId).orElseThrow(() -> new NotFoundException("bookmark tapilmadi"));
        if (bookmark.getUser().getId().equals(userId)) {
            bookmarkRepository.delete(bookmark);
            log.debug("Bookmark successfully deleted user by id: {}",userId);
        }
    }  //test et


    public boolean checkBookmark(Long userId, String postId) {
        log.debug("checkBookmark method started by user id: {}",userId);

        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("user tapilmadi");
        }
        return bookmarkRepository.existsByUserIdAndPostId(userId, postId);
    }  //test ok
}
