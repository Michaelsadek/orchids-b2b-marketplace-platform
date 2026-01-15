package com.tradehub.marketplace.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Primary
@Slf4j
public class S3CompatibleStorageService implements StorageService {

    @Value("${document.storage.path:./uploads}")
    private String rootLocation;

    @Override
    public String store(MultipartFile file, String path) {
        try {
            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path destinationFile = Paths.get(rootLocation, path).resolve(filename);
            
            Files.createDirectories(destinationFile.getParent());
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            
            return path + "/" + filename;
        } catch (Exception e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Override
    public InputStream load(String path) {
        try {
            return Files.newInputStream(Paths.get(rootLocation, path));
        } catch (Exception e) {
            log.error("Failed to load file", e);
            throw new RuntimeException("Failed to load file", e);
        }
    }

    @Override
    public void delete(String path) {
        try {
            Files.deleteIfExists(Paths.get(rootLocation, path));
        } catch (Exception e) {
            log.error("Failed to delete file", e);
        }
    }

    @Override
    public String generateSignedUrl(String path, int expiryMinutes) {
        // In a real S3 implementation, this would use AWS SDK to generate a presigned URL.
        // For this monolith, we simulate it with a secure internal link.
        return "/api/documents/download?path=" + path + "&expires=" + expiryMinutes;
    }
}
