package com.tradehub.marketplace.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.net.URL;

public interface StorageService {
    String store(MultipartFile file, String path);
    InputStream load(String path);
    void delete(String path);
    String generateSignedUrl(String path, int expiryMinutes);
}
