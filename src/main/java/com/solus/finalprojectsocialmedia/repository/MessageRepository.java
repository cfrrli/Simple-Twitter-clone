package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.dto.request.MessageCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.MessageDto;
import com.solus.finalprojectsocialmedia.model.Message;
import com.solus.finalprojectsocialmedia.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {


    @Query("""
        select distinct u
        from User u
        join Message m on u.id = m.sender.id or u.id = m.target.id
        where :userId in (m.sender.id, m.target.id)
          and u.id <> :userId
        """)
    Page<User> findChatUsers(@Param("userId") Long userId, Pageable pageable);

    @Query(""" 
            select new com.solus.finalprojectsocialmedia.dto.response.MessageDto(m.id, m.text, s.id, t.id, m.createOn)
                from Message m  join  m.sender s join  m.target t 
                where (t.id = ?1 and s.id =?2) or (t.id = ?2 and s.id =?1) order by m.createOn desc 
            """)
    Page<MessageDto> findMessageBySenderAndTarget(Long senderId, Long targetId, Pageable pageable);

    void deleteByIdAndSenderId(Long id, Long senderId);

    @Query("""
            select new com.solus.finalprojectsocialmedia.dto.request.MessageCreateDto(m.text, t.id, s.id, m.createOn) 
                from Message m join m.target t
                join m.sender s where m.isSend = false and t.id = :userId""")
    List<MessageCreateDto> findUnsentMessages(@Param("userId") Long userId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Message m set m.isSend = true where m.target.id = :userId and m.createOn <= :time")
    void changeUserMessageStatus (@Param("userId") Long userId,@Param("time") Instant time);
}
