package com.solus.finalprojectsocialmedia.repository;

import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.model.User;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);



    @Query("select u.password from User u where u.id = :userId")
    String getPassword (@Param("userId") Long userId);

    Optional<User> findByUsername(String username);


    @Query("""
            select new com.solus.finalprojectsocialmedia.dto.response.UserBasicDto(u.id, u.name,  u.username, u.profilePic)
            from User u where u.id = :userId
            """)
    Optional<UserBasicDto> convertDtoUser(@Param("userId") Long userId);

    boolean existsByEmail(String email);

}
