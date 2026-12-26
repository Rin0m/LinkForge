package com.github.rin0m.linkforge.service;

import com.github.rin0m.linkforge.exception.ShortUrlNotFoundException;
import com.github.rin0m.linkforge.model.ShortUrl;
import com.github.rin0m.linkforge.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class ShortUrlService {

  private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
  private static final int CODE_LENGTH = 6;

  private final ShortUrlRepository repository;
  private final SecureRandom random = new SecureRandom();

  public ShortUrlService(ShortUrlRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public ShortUrl createShortUrl(String originalUrl) {
    String shortCode = generateUniqueCode();
    ShortUrl shortUrl = new ShortUrl(shortCode, originalUrl);
    return repository.save(shortUrl);
  }

  @Transactional
  public ShortUrl resolveAndTrack(String shortCode) {
    ShortUrl shortUrl = repository.findByShortCode(shortCode)
        .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
    shortUrl.incrementClickCount();
    return shortUrl;
  }

  @Transactional(readOnly = true)
  public ShortUrl getStats(String shortCode) {
    return repository.findByShortCode(shortCode)
        .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
  }

  private String generateUniqueCode() {
    String code;
    do {
      code = generateRandomCode();
    } while (repository.existsByShortCode(code));
    return code;
  }

  private String generateRandomCode() {
    StringBuilder sb = new StringBuilder(CODE_LENGTH);
    for (int i = 0; i < CODE_LENGTH; i++) {
      int index = random.nextInt(ALPHABET.length());
      sb.append(ALPHABET.charAt(index));
    }
    return sb.toString();
  }
}