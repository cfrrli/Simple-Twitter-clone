package com.solus.finalprojectsocialmedia.util;

import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ResourceUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class ImageService {

    public String addMedia(MultipartFile file, String imageDir) {
        if (file.isEmpty()) throw new NotFoundException("Fayl boş ola bilməz");

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(imageDir).resolve(fileName);
        try {
            Files.write(filePath, file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("file save olunanda xeta bas verdi");
        }
        return fileName;
    }


    public List<String> addMediaList(List<MultipartFile> imageList, String meadiaDir) {
        List<String> fileNameList = new ArrayList<>();
        Path filePath = Paths.get(meadiaDir);

        for (MultipartFile file : imageList) {
            if (file.isEmpty()) throw new NotFoundException("file bos ola bilmez");
            String fileType = file.getContentType();
            if (fileType == null) throw new NotFoundException("desteklenmeyen file formati");

            if (fileType.startsWith("image/")) {
                String savedImage = saveImage(file, filePath);
                fileNameList.add(savedImage);

            } else if (fileType.startsWith("video/")) {
                String savedVideo = saveVideo(file, filePath);
                fileNameList.add(savedVideo);
            }

        }
        return fileNameList;
    }

    public String saveImage(MultipartFile image, Path filePath) {
        if (image.isEmpty()) {
            throw new NotFoundException("file bos olanmaz");
        }
        String fileName = UUID.randomUUID() + ".jpg";
        Path fullPath = filePath.resolve(fileName);

        try {
            if (Files.notExists(filePath)) {
                Files.createDirectories(filePath);
            }

            Files.copy(image.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new RuntimeException("file error: " + e.getMessage());
        }

        return fileName;
    }

    public String saveVideo(MultipartFile video, Path filePath) {
        if (video.isEmpty()) throw new NotFoundException("Fayl boş ola bilməz");

        String extension = getVideoExtension(video.getContentType());
        if (extension == null) throw new RuntimeException("desteklenmeyen video type");

        String fileName = UUID.randomUUID() + "." + extension;
        filePath = filePath.resolve(fileName);

        try {
            Files.write(filePath, video.getBytes());
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private String getVideoExtension(String contentType) {
        return switch (contentType) {
            case "video/mp4" -> "mp4";
            case "video/x-msvideo" -> "avi";
            case "video/quicktime" -> "mov";
            case "video/x-matroska" -> "mkv";
            case "video/webm" -> "webm";
            default -> null;
        };
    }


    public void moveMediaList(List<String> imageList, String imageDir) {
        Path usedDir = Paths.get(imageDir);
        try {
            Files.createDirectories(usedDir);
        } catch (IOException e) {
            throw new RuntimeException("used qovluğu yaradıla bilmədi: " + imageDir, e);
        }
        for (String image : imageList) {
            Path source = Paths.get(imageDir, "temp", image);
            Path tarhet = Paths.get(imageDir, "used", image);
            try {
                Files.move(source, tarhet);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }


    }

    public void deleteImage(String directory, String imagePath) {
        if (imagePath != null) {
            try {
                Path path = Paths.get(directory, imagePath);
                Files.deleteIfExists(path);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }

    public void deleteImage(String directory, List<String> mediaList) {
        if (mediaList != null && !mediaList.isEmpty()) {
            mediaList.forEach(media -> {
                try {
                    Path path = Paths.get(directory, media);
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

    }


}
