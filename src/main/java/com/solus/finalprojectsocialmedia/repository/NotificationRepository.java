package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.dto.response.NotificationDto;
import com.solus.finalprojectsocialmedia.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
            select new com.solus.finalprojectsocialmedia.dto.response.NotificationDto(n.id, n.text, n.type
                        ,coalesce(n.postId, '') , r.username, coalesce(r.profilePic, ''))
                        from Notification n join n.referenceUser r where n.user.id = :userId
            """)
    Page<NotificationDto> findByUserId(@Param("userId") Long userId, Pageable pageable);


    @Modifying
    @Transactional
    @Query("update Notification n set n.seen = true where n.user.id = :userId and n.createOn <=:now")
    void makeSeenTrueAllNotificationByUserId(@Param("userId") Long userId, @Param("now") Instant now);


    @Modifying
    @Transactional
    @Query("update Notification n set n.send = true where n.id = :notificationId ")
    void makeSendTrueById(@Param("notificationId") Long notificationId);

    @Query("""
            select new com.solus.finalprojectsocialmedia.dto.response.NotificationDto(n.id, n.text, n.type
                        ,coalesce(n.postId, '') , r.username, coalesce(r.profilePic, ''))
                        from Notification n  join n.referenceUser r where n.user.id = :userId and n.send = false
            """)
    List<NotificationDto> findUnsendNotificationByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("update Notification n set n.send = true where n.user.id = :userId and n.createOn <=:now")
    void makeSendTrueAllNotificationByUserId(@Param("userId") Long userId, @Param("now") Instant now);
}
