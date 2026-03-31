package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.model.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    // useri izleyenler
    @Query("select f from Follow f join fetch f.follower where f.following.id = :userId")
    Page<Follow> findByFollowingId(@Param("userId") Long userId, Pageable pageable);

    //userin ziledikleri
    @Query("select f from Follow f join fetch f.following where f.follower.id = :userId")
    Page<Follow> findByFollowerId(@Param("userId") Long userId, Pageable pageable);

    // izleyir ya yox
    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);


    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
}
