package com.solus.finalprojectsocialmedia.exception;

import com.solus.finalprojectsocialmedia.dto.response.ExceptionDto;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class CustomExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ExceptionDto handler(Exception ex) {
        log.error("Unexpected system error", ex);
        return new ExceptionDto("INTERNAL_ERROR");
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ExceptionDto handler(UsernameAlreadyExistsException ex) {
        log.warn("Username already exists: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ExceptionDto handler(NotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(SelfServiceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(SelfServiceException ex) {
        log.warn("Self service action error: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(FollowingException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ExceptionDto handler(FollowingException ex) {
        log.warn("Following operation error: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(InvalidPasswordException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(InvalidPasswordException ex) {
        log.warn("Invalid password attempt: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(AlreadyLikedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(AlreadyLikedException ex) {
        log.warn("Post already liked: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ExceptionDto handleBadCredentials(BadCredentialsException ex) {
        log.warn("Login failed: {}", ex.getMessage());
        return new ExceptionDto("Username ve ya password yanlisdir");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ExceptionDto handleAccessDenied(AccessDeniedException ex) {
        log.error("Access denied: {}", ex.getMessage());
        return new ExceptionDto("Icazen yoxdur");
    }

    @ExceptionHandler(AlreadyExistsException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(AlreadyExistsException ex) {
        log.warn("Already exists: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(FileTypeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(FileTypeException ex) {
        log.warn("Invalid file type: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(EmailException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(EmailException ex) {
        log.warn("Email operation error: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(JwtException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(JwtException ex) {
        log.warn("JWT error: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ExceptionDto handler(NullPointerException ex) {
        log.error("Null pointer error", ex);
        return new ExceptionDto("ERROR");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return new ExceptionDto("ERROR");
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ExceptionDto handler(SecurityException ex) {
        log.warn("Security error: {}", ex.getMessage());
        return new ExceptionDto("ERROR");
    }

    @ExceptionHandler(UnauthorizedRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handler(UnauthorizedRequestException ex) {
        log.warn("Unauthorized request: {}", ex.getMessage());
        return new ExceptionDto(ex.getMessage());
    }

}