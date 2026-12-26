package com.github.rin0m.linkforge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "short_urls")
public class ShortUrl {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 16)
  private String shortCode;

  @Column(nullable = false, length = 2048)
  private String originalUrl;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @Column(nullable = false)
  private long clickCount;

  // JPA braucht einen leeren Konstruktor
  protected ShortUrl() {
  }

  public ShortUrl(String shortCode, String originalUrl) {
    this.shortCode = shortCode;
    this.originalUrl = originalUrl;
    this.createdAt = LocalDateTime.now();
    this.clickCount = 0L;
  }

  public Long getId() {
    return id;
  }

  public String getShortCode() {
    return shortCode;
  }

  public String getOriginalUrl() {
    return originalUrl;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public long getClickCount() {
    return clickCount;
  }

  public void incrementClickCount() {
    this.clickCount++;
  }
}