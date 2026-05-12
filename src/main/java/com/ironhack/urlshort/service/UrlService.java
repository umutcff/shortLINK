package com.ironhack.urlshort.service;


import com.ironhack.urlshort.entity.Url;
import com.ironhack.urlshort.repo.UrlRepository;
import com.ironhack.urlshort.util.Base62Util;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository urlRepository;
    private final Base62Util base62Util;

    public String shortenUrl(String originalUrl) {
        Url url = new Url(originalUrl);
        url = urlRepository.save(url);
        return base62Util.encode(url.getId());
    }

    public String getOriginalUrl(String shortCode) {
        long id = base62Util.decode(shortCode);
        Url url = urlRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("URL tapılmadı!"));
        return url.getOriginalUrl();
    }
}
