package com.raynx.upload.service.serviceimpl;

import com.raynx.upload.dto.UploadResponseDTO;
import com.raynx.upload.service.UploadService;
import com.raynx.upload.service.FileStorageService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {

    private final FileStorageService fileStorageService;
    private final S3FileStorageService s3FileStorageService;

    private static final String UPLOAD_DIR = "uploads";
    // @Value("${file.storage.type:s3}")
    // private String storageType;

    @Override
    public UploadResponseDTO uploadFile(MultipartFile file, String folder, String subFolder) {

        String url = s3FileStorageService.uploadFile(file, folder, subFolder);
       

        return UploadResponseDTO.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .size(file.getSize())
                .url(url)
                .build();
    }

    @Override
    public void deleteFile(String filePath) {

        try {
            Path path = Paths.get(UPLOAD_DIR).resolve(filePath);
            Files.deleteIfExists(path);

        } catch (Exception e) {
            throw new RuntimeException("Delete failed");
        }
    }

    public List<String> uploadMultipleFiles(MultipartFile[] files, String folder, String subFolder) {

        List<String> urls = new ArrayList<>();

        for (MultipartFile file : files) {

            String url = s3FileStorageService.uploadFile(file, folder, subFolder);
            

            urls.add(url);
        }

        return urls;
    }
}
