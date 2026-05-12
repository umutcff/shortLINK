package com.ironhack.urlshort.service;

import org.springframework.stereotype.Service;

import com.ironhack.urlshort.entity.Url;
import com.ironhack.urlshort.repo.UrlRepository;
import com.ironhack.urlshort.util.Base62Util;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository urlRepository;
    private final Base62Util base62Util;

    public Url shortenUrl(String originalUrl, String clientIp) {
        Url url = new Url(originalUrl);
        return urlRepository.save(url);
    }

    public String getOriginalUrl(String shortCode) {
        long id = base62Util.decode(shortCode);

        // Kod təkrarı olmasın deyə birbaşa aşağıdakı metodu çağırırıq
        Url url = getUrlById(id);
        return url.getOriginalUrl();
    }

    public Url getUrlById(long id) {
        return urlRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Axtardığınız URL tapılmadı!"));
    }
}
