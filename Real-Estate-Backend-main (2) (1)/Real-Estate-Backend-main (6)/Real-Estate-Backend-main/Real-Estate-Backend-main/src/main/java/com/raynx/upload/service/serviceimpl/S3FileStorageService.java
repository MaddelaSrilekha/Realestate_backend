package com.raynx.upload.service.serviceimpl;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class S3FileStorageService {

    private final S3Client s3Client;
    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.cloudfront.domain}")
    private String cloudFrontDomain;

    public String uploadFile(MultipartFile file, String folder,String subFolder) {

        try {

            String originalName = file.getOriginalFilename();

            String cleanName = originalName
                    .replaceAll("\\s+", "_")
                    .replaceAll("[^a-zA-Z0-9._-]", "_");

            String fileName = System.currentTimeMillis() + "_" + cleanName;



            return uploadToS3(file, fileName,folder,subFolder);

        } catch (Exception e) {
            log.error("File upload failed", e);
            throw new RuntimeException("File upload failed");
        }
    }

    private String uploadToLocal(MultipartFile file, String fileName, String subFolder) throws IOException {

        Path uploadPath = Paths.get(uploadDir, subFolder).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        Path targetLocation = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    private String uploadToS3(MultipartFile file, String fileName, String folder,String subFolder) throws IOException {

        String key = folder +"/" +subFolder +"/"+ fileName;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

        // ✅ FINAL FIX
         return cloudFrontDomain + "/" + key;
    }


    public String generatePresinedUrl(String storedValue) {

        if (storedValue == null || storedValue.isBlank()) {
            return null;
        }

        // Remove starting slash if present
        if (storedValue.startsWith("/")) {
            storedValue = storedValue.substring(1);
        }

        // If already a full URL, return it
        if (storedValue.startsWith("http://") || storedValue.startsWith("https://")) {
            return storedValue;
        }

        // Ensure cloudFrontDomain doesn't end with /
        String domain = cloudFrontDomain.endsWith("/")
                ? cloudFrontDomain.substring(0, cloudFrontDomain.length() - 1)
                : cloudFrontDomain;

        return domain + "/" + storedValue;
    }


}
