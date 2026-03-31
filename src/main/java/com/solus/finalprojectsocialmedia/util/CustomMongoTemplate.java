package com.solus.finalprojectsocialmedia.util;

import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.model.Post;
import lombok.Data;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Data
@Component
public class CustomMongoTemplate {
    private final MongoTemplate mongoTemplate;

    public void updateProfilePic(Long userId, String pictureUrl) {
        Query query = new Query(Criteria.where("userId").is(userId));
        Update update = new Update().set("profilePic", pictureUrl);
        mongoTemplate.updateMulti(query, update, Post.class);
    }

    public void updateUsername(Long userId, String username) {
        Query query = new Query(Criteria.where("userId").is(userId));
        Update update = new Update().set("username", username);
        mongoTemplate.updateMulti(query, update, Post.class);
    }

    public void updateName(Long userId, String name) {
        Query query = new Query(Criteria.where("userId").is(userId));
        Update update = new Update().set("name", name);
        mongoTemplate.updateMulti(query, update, Post.class);

    }

    public void detelePostOfUser(Long userId) {
        Query query = new Query(Criteria.where("userId").is(userId));
        mongoTemplate.remove(query, Post.class);

    }

    public void incrementLike(String postId) {
        Query query = new Query(Criteria.where("id").is(postId));
        Update update = new Update().inc("likeCount", 1);
        mongoTemplate.updateFirst(query, update, Post.class);
    }

    public void decrementLike(String postId) {
        Query query = new Query(Criteria.where("id").is(postId));
        Update update = new Update().inc("likeCount", -1);
        mongoTemplate.updateFirst(query, update, Post.class);
    }

    public void incrementCommentCount(String postId) {
        Query query = new Query(Criteria.where("id").is(postId));
        Update update = new Update().inc("commentCount", 1);
        mongoTemplate.updateFirst(query, update, Post.class);
    }

    public void decrementCommentCount(String postId) {
        Query query = new Query(Criteria.where("id").is(postId));
        Update update = new Update().inc("commentCount", -1);
        mongoTemplate.updateFirst(query, update, Post.class);
    }

    public Long findUserIdByPostId(String postId) {

        Query query = new Query(Criteria.where("id").is(postId));
        query.fields().include("userId");

        Post post = mongoTemplate.findOne(query, Post.class);

        if (post == null) {
            throw new NotFoundException("Post not found");
        }

        return post.getUserId();
    }



}
