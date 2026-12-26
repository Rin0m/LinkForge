package com.github.rin0m.linkforge.controller;

import com.github.rin0m.linkforge.dto.CreateShortUrlRequest;
import com.github.rin0m.linkforge.dto.ShortUrlResponse;
import com.github.rin0m.linkforge.model.ShortUrl;
import com.github.rin0m.linkforge.service.ShortUrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
public class ShortUrlController {

  private final ShortUrlService service;

  public ShortUrlController(ShortUrlService service) {
    this.service = service;
  }

  @PostMapping("/api/urls")
  public ResponseEntity<ShortUrlResponse> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
    ShortUrl created = service.createShortUrl(request.originalUrl());
    ShortUrlResponse response = toResponse(created);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/api/urls/{shortCode}")
  public ResponseEntity<ShortUrlResponse> getStats(@PathVariable String shortCode) {
    ShortUrl shortUrl = service.getStats(shortCode);
    return ResponseEntity.ok(toResponse(shortUrl));
  }

  @GetMapping("/{shortCode}")
  public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
    ShortUrl shortUrl = service.resolveAndTrack(shortCode);
    HttpHeaders headers = new HttpHeaders();
    headers.setLocation(URI.create(shortUrl.getOriginalUrl()));
    return new ResponseEntity<>(headers, HttpStatus.FOUND);
  }

  private ShortUrlResponse toResponse(ShortUrl entity) {
    String fullShortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
        .path("/{code}")
        .buildAndExpand(entity.getShortCode())
        .toUriString();

    return new ShortUrlResponse(
        entity.getShortCode(),
        fullShortUrl,
        entity.getOriginalUrl(),
        entity.getCreatedAt(),
        entity.getClickCount()
    );
  }
}