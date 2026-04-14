
package com.raynx.upload.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadResponseDTO {

    private String fileId;
    private String fileName;
    private String fileType;
    private long size;
    private String url;

}