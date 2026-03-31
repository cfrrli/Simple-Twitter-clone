package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface PostRepository extends MongoRepository<Post, String> {
    Page<Post> findAllByUserId(Long userId, Pageable pageable);


    Page<Post> findAllByRepostPostId(String repostPostId, Pageable pageable);

    Page<Post> findAllByMainPostId(String mainPostId, Pageable pageable);
}