package com.ironhack.urlshort.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ironhack.urlshort.dto.UrlRequest;
import com.ironhack.urlshort.dto.UrlResponse;
import com.ironhack.urlshort.entity.IpLog;
import com.ironhack.urlshort.entity.Url;
import com.ironhack.urlshort.service.IpLogService;
import com.ironhack.urlshort.service.UrlService;
import com.ironhack.urlshort.util.Base62Util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final IpLogService ipLogService;
    private final Base62Util base62Util;

    /**
     * 1. Yeni qısa URL yaradır.
     */
    @PostMapping("/api/urls")
    public ResponseEntity<UrlResponse> createShortUrl(@RequestBody UrlRequest request, HttpServletRequest httpRequest) {

        String clientIp = ipLogService.getClientIpAddress(httpRequest);
        Url savedUrl = urlService.shortenUrl(request.getUrl(), clientIp);
        String shortCode = base62Util.encode(savedUrl.getId());

        UrlResponse response = new UrlResponse(
                savedUrl.getId(),
                savedUrl.getOriginalUrl(),
                shortCode,
                clientIp
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 2. Qısa kod əsasında yönləndirir VƏ İSTİFADƏÇİ (KLİK) İP-SİNİ YAZIR.
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String shortCode, HttpServletRequest request) {

        long urlId = base62Util.decode(shortCode);

        Url url;
        try {

            url = urlService.getUrlById(urlId);
        } catch (RuntimeException e) {

            return ResponseEntity.notFound().build();
        }

        // BAX BURA: Sənin istədiyin əsas məntiq! Kimsə linkə girəndə IP-si və cihazı loglanır
        ipLogService.logClickContext(url, request);

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url.getOriginalUrl())
                .build();
    }

    /**
     * 3. Qısa kodun bütün klik tarixçəsini (İP-lər, cihazlar və s.) gətirir.
     */
    @GetMapping("/api/urls/{shortCode}/ip-logs")
    public ResponseEntity<List<IpLog>> getIpLogs(@PathVariable String shortCode) {
        long urlId = base62Util.decode(shortCode);
        List<IpLog> logs = ipLogService.getAllLogsByUrlId(urlId);
        return ResponseEntity.ok(logs);
    }

    /**
     * 4. Qısa kodun ümumi neçə dəfə klikləndiyini gətirir.
     */
    @GetMapping("/api/urls/{shortCode}/clicks")
    public ResponseEntity<Long> getClickCount(@PathVariable String shortCode) {
        long urlId = base62Util.decode(shortCode);
        long count = ipLogService.getTotalClicksForUrl(urlId);
        return ResponseEntity.ok(count);
    }
}