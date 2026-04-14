package com.raynx.upload.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final String BASE_DIR = "uploads";

    public String storeFile(MultipartFile file, String folder, String subFolder) {

        try {
            String fileId = UUID.randomUUID().toString();
            String fileName = fileId + "_" + file.getOriginalFilename();

            Path path = Paths.get(BASE_DIR, folder, subFolder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path filePath = path.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + folder + "/" + subFolder + "/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("File storage failed: " + e.getMessage());
        }
    }
}