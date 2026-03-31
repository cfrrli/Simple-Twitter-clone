package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.model.Bookmark;
import com.solus.finalprojectsocialmedia.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    Page<Bookmark> findAllByUser(User user, Pageable pageable);

    boolean existsByUserIdAndPostId(Long userId, String postId);


    Optional<Bookmark> findByUserIdAndPostId(Long userId, String postId);
}
