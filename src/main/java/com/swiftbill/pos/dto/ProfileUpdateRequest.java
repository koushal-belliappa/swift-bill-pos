package com.swiftbill.pos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "Display name cannot be empty")
    @Size(min = 2, max = 60, message = "Name must be between 2 and 60 characters")
    private String displayName;

    private String currentPassword;
    private String newPassword;
}
