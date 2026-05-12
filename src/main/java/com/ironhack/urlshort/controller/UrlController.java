package com.ironhack.urlshort.controller;


import com.ironhack.urlshort.dto.UrlRequest;
import com.ironhack.urlshort.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/api/urls")
    public ResponseEntity<String> createShortUrl(@RequestBody UrlRequest request) {
        String shortCode = urlService.shortenUrl(request.getUrl());
        String fullShortUrl = "http://localhost:8080/" + shortCode;
        return ResponseEntity.ok(fullShortUrl);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String shortCode) {
        String originalUrl = urlService.getOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}
