package com.github.rin0m.linkforge.dto;

import java.time.LocalDateTime;

public record ShortUrlResponse(
    String shortCode,
    String shortUrl,
    String originalUrl,
    LocalDateTime createdAt,
    long clickCount
) {
}