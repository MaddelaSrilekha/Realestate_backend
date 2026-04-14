package com.raynx.trust.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest{

    @Size(max = 500, message = "Bio cannot exceed 500 characters")
    private String bio;

    @Size(max = 150, message = "Company name cannot exceed 150 characters")
    private String companyName;

}