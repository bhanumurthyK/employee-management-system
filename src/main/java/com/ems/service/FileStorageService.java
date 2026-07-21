package com.ems.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Service to handle file upload operations.
 * Saves files to the local 'uploads' directory and returns the relative path.
 */
@Service
public class FileStorageService {

    private final Path uploadDir;

    public FileStorageService(@Value("${file.upload-dir}") String uploadDirStr) {
        this.uploadDir = Paths.get(uploadDirStr).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directory: " + this.uploadDir, ex);
        }
    }

    /**
     * Stores the file with a unique name and returns its relative URL path.
     */
    public String storeFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        try {
            Path targetLocation = this.uploadDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + uniqueFilename;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file. Please try again.", ex);
        }
    }

    /**
     * Deletes a file given its URL path (e.g., /uploads/xyz.jpg).
     */
    public void deleteFile(String fileUrlPath) {
        if (fileUrlPath != null && fileUrlPath.startsWith("/uploads/")) {
            String filename = fileUrlPath.substring("/uploads/".length());
            try {
                Path filePath = this.uploadDir.resolve(filename).normalize();
                Files.deleteIfExists(filePath);
            } catch (IOException ex) {
                // Log warning but don't fail the operation
                System.err.println("Warning: Could not delete file: " + fileUrlPath);
            }
        }
    }
}
