package com.grama.waste.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.complaint-images}")
    private String complaintImageDir;

    @Value("${app.upload.completion-images}")
    private String completionImageDir;

    public String storeComplaintImage(MultipartFile file) throws IOException {
        return storeFile(file, complaintImageDir);
    }

    public String storeCompletionImage(MultipartFile file) throws IOException {
        return storeFile(file, completionImageDir);
    }

    private String storeFile(MultipartFile file, String dirPath) throws IOException {
        if (file == null || file.isEmpty()) return null;

        Path dir = Paths.get(dirPath);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        String ext = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString() + ext;
        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return dirPath + filename;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf("."));
    }

    public void deleteFile(String filePath) {
        if (filePath != null) {
            try {
                Files.deleteIfExists(Paths.get(filePath));
            } catch (IOException ignored) {}
        }
    }
}
