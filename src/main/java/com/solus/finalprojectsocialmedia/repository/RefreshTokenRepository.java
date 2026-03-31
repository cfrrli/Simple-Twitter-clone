package com.solus.finalprojectsocialmedia.repository;


import com.solus.finalprojectsocialmedia.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {


    Optional<RefreshToken> findByToken(String token);


    @Query("select rt from RefleshToken rt where rt.username = :username and rt.isUsed = false")
    Optional<RefreshToken> findByUsernameAndIsUsedFalse(@Param("username") String username);


    @Modifying
    @Transactional
    @Query("delete from RefleshToken rt where rt.expiryDate < :now")
    void deleteExpiredTokens(@Param("now") LocalDateTime now);


    @Modifying
    @Transactional
    @Query("update RefleshToken  rt set rt.isUsed = true where rt.username = :username")
    void markAllUsedByUsername(@Param("username") String username);


    void deleteAllByUsername(String username);
}
