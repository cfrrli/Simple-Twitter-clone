package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.request.MailOtpDto;
import com.solus.finalprojectsocialmedia.exception.AlreadyExistsException;
import com.solus.finalprojectsocialmedia.exception.EmailException;
import com.solus.finalprojectsocialmedia.exception.UsernameAlreadyExistsException;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Slf4j
@Service
public class EmailService {
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisTemplate<String, User> redisTemplate;
    private final MailSender mailSender;
    private final UserRepository userRepository;


    public void sendOtpForRegister(String email) {
        log.info("sendOtpForRegister method worked for: {}",email);
        if (userRepository.existsByEmail(email)) throw new AlreadyExistsException("bu email artiq istifade olunur");
        if (stringRedisTemplate.hasKey("register:" + email))
            throw new AlreadyExistsException("bu email hazirda basqa bir registerde istifade olunur");
        String otpCode = UUID.randomUUID().toString().substring(0, 6);
        log.info("OTP code generated");
        sendEmail(email, otpCode);
        log.info("Email was sent to: {}", email);
        stringRedisTemplate.opsForValue().set("register:" + email, otpCode, 5, TimeUnit.MINUTES);
        log.info("OTP code awaiting approval have been saved to redis");

    } // test ok

    public void sendOtpForChangeEmail(String email) {
        log.info("sendOtpForChangeEmail method worked for: {}",email);
        if (stringRedisTemplate.hasKey("changeEmail:" + email))
            throw new AlreadyExistsException("bu email hazirda basqa bir prosesde istifade olunur");
        String otpCode = UUID.randomUUID().toString().substring(0, 6);
        log.info("OTP code generated");
        sendEmail(email, otpCode);
        log.info("Email was sent to: {}", email);
        stringRedisTemplate.opsForValue().set("changeEmail:" + email, otpCode, 5, TimeUnit.MINUTES);
        log.info("OTP code awaiting approval have been saved to redis");

    } // test ok

    private void sendEmail(String email, String content) {
        log.info("sendEmail method worked for: {}",email);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setText(content);
        mailSender.send(message);
        log.info("Email sendded");
    }

    public void checkOtpCode(MailOtpDto otpDto) {
        log.info("sendEmail method worked for: {}",otpDto.getEmail());

        switch (otpDto.getOtpCodeType()) {
            case REGISTER -> {
                log.info("check for register");

                String otpCode = stringRedisTemplate.opsForValue().get("register:" + otpDto.getEmail());
                if (otpDto.getOtpCode().equals(otpCode)) {
                    log.info("otp code is correct");
                    saveUser(otpDto.getEmail());
                    stringRedisTemplate.delete("register:" + otpDto.getEmail());
                } else {
                    blocked(otpDto.getEmail());
                    log.warn("email: {} blocked for 5 minutes", otpDto.getEmail());
                    throw new EmailException("yanlis kod daxil etdiniz");
                }
            }

            case CHANGE_EMAIL -> {
                log.info("check for change email");

                String otpCode = stringRedisTemplate.opsForValue().get("changeEmail:" + otpDto.getEmail());
                if (otpDto.getOtpCode().equals(otpCode)) {
                    log.info("otp code is correct");
                    changeEmail(otpDto.getEmail());
                    stringRedisTemplate.delete("changeEmail:" + otpDto.getEmail());
                } else {
                    blocked(otpDto.getEmail());
                    log.warn("email: {} blocked for 5 minutes", otpDto.getEmail());
                    throw new EmailException("yanlis kod daxil etdiniz");
                }


            }
        }


    }

    private void blocked(String email) {
        log.info("blocked method worked for: {}",email);
        stringRedisTemplate.opsForValue().set("Blocked:" + email, email, 5, TimeUnit.MINUTES);
    }

    public boolean isBlocked(String email) {
        log.debug("isBlocked method worked for: {}",email);

        boolean isBlocked = stringRedisTemplate.hasKey("Blocked:" + email);
        log.debug("Email {} isBlocked: {}", email, isBlocked);
        return isBlocked;
    }


    public void saveUser(String email) {
        log.info("saveUser method worked for: {}",email);
        User user = redisTemplate.opsForValue().get("user:" + email);
        if ( user != null && !userRepository.existsByUsername(user.getUsername())) {
            userRepository.save(user);
            log.info("The user has successfully registered and been saved. Username: {}", user.getUsername());
        } else {
            throw new UsernameAlreadyExistsException("username artiq istifade edilir");
        }
    }

    private void changeEmail(String email) {
        log.info("changeEmail method worked for: {}",email);
        MyUserDetails myUserDetails = (MyUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = myUserDetails.getUser();
        user.setEmail(email);
        userRepository.save(user);
        log.info("Email changed");


    }


}
