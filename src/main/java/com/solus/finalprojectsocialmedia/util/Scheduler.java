package com.solus.finalprojectsocialmedia.util;

import com.solus.finalprojectsocialmedia.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Slf4j
@Component
public class Scheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    @Value("${app.postMedia.dir}")
    private String postMediaPath;

    @Scheduled(cron = "0 0 5 * * ?")
    public void deleteUnusedMedias() {
        log.info("Scheduled job started: deleteUnusedMedias");
        Path folder = Paths.get(postMediaPath, "temp");
        if (!Files.exists(folder) || !Files.isDirectory(folder)) return;

        try (Stream<Path> files = Files.list(folder)) {
            long deletedCount = files
                    .filter(f -> {
                        try {
                            FileTime fileTime = Files.getLastModifiedTime(f);
                            Instant lastTime = fileTime.toInstant();
                            return lastTime.isBefore(Instant.now().minus(1, ChronoUnit.HOURS));
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .map(f -> {
                        try {
                            Files.delete(f.toAbsolutePath());
                            return 1;
                        } catch (IOException e) {
                            return 0;
                        }
                    })
                    .reduce(0, Integer::sum);

            log.info("Unused media cleanup finished. Deleted files: {}", deletedCount);
        } catch (IOException e) {
            log.error("Temp folder could not be read: {}", folder, e);
        }
    }

    @Scheduled(cron = "0 0 3 * * ?")
    public void deleteUnlessRefleshTokens(){
        log.info("Scheduled job started: deleteExpiredRefreshTokens");
        refreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        log.info("Expired refresh tokens deleted");
    }


}
