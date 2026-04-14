package com.raynx.search.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SaveSearchRequest {


    @NotBlank(message = "Search query cannot be empty")
    @Size(max = 200, message = "Search query too long")
    private String query;

}