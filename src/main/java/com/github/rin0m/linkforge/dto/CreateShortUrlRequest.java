package com.github.rin0m.linkforge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateShortUrlRequest(
    @NotBlank(message = "URL must not be blank")
    @Size(max = 2048, message = "URL is too long (max 2048 characters)")
    @Pattern(
        regexp = "^https?://.+",
        message = "URL must start with http:// or https://"
    )
    String originalUrl
) {
}