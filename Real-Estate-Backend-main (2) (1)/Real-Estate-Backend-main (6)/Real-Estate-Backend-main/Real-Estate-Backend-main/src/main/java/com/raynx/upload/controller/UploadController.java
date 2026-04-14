package com.raynx.upload.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.raynx.upload.dto.UploadResponseDTO;
import com.raynx.upload.service.UploadService;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    //  USER PROFILE
    @PostMapping("/user/{userId}")
    public UploadResponseDTO uploadUserFile(
            @PathVariable String userId,
            @RequestParam MultipartFile file) {

        return uploadService.uploadFile(file, "users", userId);
    }

    // PROPERTY
    @PostMapping("/property/{propertyId}")
    public UploadResponseDTO uploadPropertyFile(
            @PathVariable String propertyId,
            @RequestParam MultipartFile file) {

        return uploadService.uploadFile(file, "properties", propertyId);
    }

    // KYC
    @PostMapping("/kyc/{userId}")
    public UploadResponseDTO uploadKycFile(
            @PathVariable String userId,
            @RequestParam MultipartFile file) {

        return uploadService.uploadFile(file, "kyc", userId);
    }

    // DOCUMENTS
    @PostMapping("/document/{type}")
    public UploadResponseDTO uploadDocument(
            @PathVariable String type,
            @RequestParam MultipartFile file) {

        return uploadService.uploadFile(file, "documents", type);
    }

    //  MEDIA
    @PostMapping("/media/{type}")
    public UploadResponseDTO uploadMedia(
            @PathVariable String type,
            @RequestParam MultipartFile file) {

        return uploadService.uploadFile(file, "media", type);
    }
    //Delete
    @DeleteMapping
    public String deleteFile(@RequestParam String filePath) {

        uploadService.deleteFile(filePath);

        return "File deleted successfully";
    }
}
