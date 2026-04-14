package com.raynx.dispute.dto;

import com.raynx.common.enums.ResolutionAction;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResolveDisputeRequest {

    @NotNull(message = "Resolution action is required")
    private ResolutionAction resolutionAction;
}