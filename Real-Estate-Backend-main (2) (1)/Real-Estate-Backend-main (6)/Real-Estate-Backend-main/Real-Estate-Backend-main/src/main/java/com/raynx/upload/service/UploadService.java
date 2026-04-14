package com.raynx.upload.service;

import org.springframework.web.multipart.MultipartFile;
import com.raynx.upload.dto.UploadResponseDTO;

import java.util.List;

public interface UploadService {

    UploadResponseDTO uploadFile(MultipartFile file, String folder, String subFolder);

    void deleteFile(String filePath);
    List<String> uploadMultipleFiles(MultipartFile[] files, String folder, String subFolder);
}
