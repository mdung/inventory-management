package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.entity.FileUpload;
import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.infrastructure.repository.FileUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing file uploads, storage, and retrieval.
 * Handles file storage, metadata management, and file serving.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FileUploadService {

    private final FileUploadRepository fileUploadRepository;

    @Value("${app.file-upload.storage-path:./uploads}")
    private String storagePath;

    @Value("${app.file-upload.max-file-size:10485760}") // 10MB default
    private long maxFileSize;

    @Value("${app.file-upload.allowed-extensions:jpg,jpeg,png,gif,pdf,doc,docx,xls,xlsx,txt}")
    private String allowedExtensions;

    /**
     * Upload a file and store its metadata.
     */
    @Transactional
    public FileUpload uploadFile(
            MultipartFile file,
            String fileType,
            String entityType,
            UUID entityId,
            String description,
            String tags,
            Boolean isPublic,
            String uploadedBy,
            String tenantId
    ) throws IOException {
        log.info("Uploading file: {} for entity {} {} in tenant: {}", 
                file.getOriginalFilename(), entityType, entityId, tenantId);

        // Validate file
        validateFile(file);

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String storedFilename = generateStoredFilename(fileExtension);
        String relativePath = buildRelativePath(fileType, storedFilename);

        // Create storage directory if it doesn't exist
        Path storageDir = Paths.get(storagePath, tenantId, fileType);
        Files.createDirectories(storageDir);

        // Store file
        Path filePath = storageDir.resolve(storedFilename);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // Calculate checksum
        String checksum = calculateChecksum(filePath);

        // Check for duplicates
        List<FileUpload> duplicates = fileUploadRepository.findByChecksumAndTenantId(checksum, tenantId);
        if (!duplicates.isEmpty()) {
            log.warn("Duplicate file detected with checksum: {}", checksum);
            // Optionally delete the duplicate file
            Files.deleteIfExists(filePath);
            throw new BusinessException("File already exists in the system");
        }

        // Create file upload record
        FileUpload fileUpload = FileUpload.builder()
                .tenantId(tenantId)
                .originalFilename(originalFilename)
                .storedFilename(storedFilename)
                .filePath(relativePath)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .fileExtension(fileExtension)
                .fileType(fileType)
                .entityType(entityType)
                .entityId(entityId)
                .uploadedBy(uploadedBy)
                .uploadedAt(LocalDateTime.now())
                .isPublic(isPublic != null ? isPublic : false)
                .description(description)
                .tags(tags)
                .checksum(checksum)
                .isActive(true)
                .build();

        FileUpload savedFileUpload = fileUploadRepository.save(fileUpload);
        log.info("File uploaded successfully: {} -> {}", originalFilename, storedFilename);

        return savedFileUpload;
    }

    /**
     * Retrieve a file as a resource.
     */
    public Resource loadFileAsResource(UUID fileId, String tenantId) {
        FileUpload fileUpload = fileUploadRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException("File not found"));

        if (!fileUpload.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to file");
        }

        try {
            Path filePath = Paths.get(storagePath, fileUpload.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BusinessException("File not found or not readable");
            }
        } catch (MalformedURLException e) {
            throw new BusinessException("File not found", e);
        }
    }

    /**
     * Delete a file and its metadata.
     */
    @Transactional
    public void deleteFile(UUID fileId, String tenantId) {
        FileUpload fileUpload = fileUploadRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException("File not found"));

        if (!fileUpload.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to file");
        }

        try {
            // Delete physical file
            Path filePath = Paths.get(storagePath, fileUpload.getFilePath());
            Files.deleteIfExists(filePath);

            // Delete metadata
            fileUploadRepository.delete(fileUpload);
            log.info("File deleted successfully: {}", fileUpload.getOriginalFilename());
        } catch (IOException e) {
            log.error("Failed to delete physical file: {}", e.getMessage());
            throw new BusinessException("Failed to delete file", e);
        }
    }

    /**
     * Update file metadata.
     */
    @Transactional
    public FileUpload updateFileMetadata(
            UUID fileId,
            String description,
            String tags,
            Boolean isPublic,
            String tenantId
    ) {
        FileUpload fileUpload = fileUploadRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException("File not found"));

        if (!fileUpload.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to file");
        }

        if (description != null) {
            fileUpload.setDescription(description);
        }
        if (tags != null) {
            fileUpload.setTags(tags);
        }
        if (isPublic != null) {
            fileUpload.setIsPublic(isPublic);
        }

        return fileUploadRepository.save(fileUpload);
    }

    /**
     * Find file uploads by tenant ID with pagination.
     */
    public Page<FileUpload> findFileUploadsByTenant(String tenantId, Pageable pageable) {
        return fileUploadRepository.findByTenantIdOrderByUploadedAtDesc(tenantId, pageable);
    }

    /**
     * Find file uploads by entity.
     */
    public List<FileUpload> findFileUploadsByEntity(String tenantId, String entityType, UUID entityId) {
        return fileUploadRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByUploadedAtDesc(
                entityType, entityId, tenantId);
    }

    /**
     * Search file uploads with multiple criteria.
     */
    public Page<FileUpload> searchFileUploads(
            String tenantId,
            String entityType,
            UUID entityId,
            String fileType,
            String contentType,
            String uploadedBy,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {
        return fileUploadRepository.findBySearchCriteria(
                tenantId, entityType, entityId, fileType, contentType, uploadedBy, startDate, endDate, pageable);
    }

    /**
     * Get file upload statistics for a tenant.
     */
    public FileUploadStatistics getFileUploadStatistics(String tenantId) {
        long totalFiles = fileUploadRepository.countByTenantId(tenantId);
        long imageFiles = fileUploadRepository.countByFileTypeAndTenantId("PRODUCT_IMAGE", tenantId);
        long documentFiles = fileUploadRepository.countByFileTypeAndTenantId("DOCUMENT", tenantId);

        return new FileUploadStatistics(totalFiles, imageFiles, documentFiles);
    }

    // Private helper methods

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new BusinessException("File size exceeds maximum allowed size of " + (maxFileSize / 1024 / 1024) + "MB");
        }

        String fileExtension = getFileExtension(file.getOriginalFilename());
        if (!isAllowedExtension(fileExtension)) {
            throw new BusinessException("File extension not allowed: " + fileExtension);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    private boolean isAllowedExtension(String extension) {
        if (StringUtils.hasText(allowedExtensions)) {
            String[] allowed = allowedExtensions.split(",");
            for (String allowedExt : allowed) {
                if (allowedExt.trim().equalsIgnoreCase(extension)) {
                    return true;
                }
            }
            return false;
        }
        return true; // If no restrictions specified, allow all
    }

    private String generateStoredFilename(String extension) {
        return UUID.randomUUID().toString() + (StringUtils.hasText(extension) ? "." + extension : "");
    }

    private String buildRelativePath(String fileType, String storedFilename) {
        return fileType + "/" + storedFilename;
    }

    private String calculateChecksum(Path filePath) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int bytesRead;

            try (InputStream inputStream = Files.newInputStream(filePath)) {
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            byte[] hashBytes = digest.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte hashByte : hashBytes) {
                String hex = Integer.toHexString(0xff & hashByte);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("Failed to calculate file checksum", e);
        }
    }

    // Statistics record
    public record FileUploadStatistics(
            long totalFiles,
            long imageFiles,
            long documentFiles
    ) {}
}
