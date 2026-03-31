package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.model.Like;
import com.solus.finalprojectsocialmedia.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {

    Page<Like> findLikesByUserIs(User user, Pageable pageable);


    @Transactional
    @Modifying
    @Query("delete from Like l where l.postId =:postId and l.user.id = :userId")
    int deleteByUserIdAndPostId(@Param("userId") Long userId,@Param("postId") String postId);

    @Query("select l from Like l join fetch l.user where l.postId = :postId")
    Page<Like> findLikesByPostId(@Param("postId") String postId, Pageable pageable);

    boolean existsByUserIdAndPostId(Long userId, String postId);
}
