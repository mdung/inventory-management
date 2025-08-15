package com.inventory.common.infrastructure.controller;

import com.inventory.common.domain.entity.FileUpload;
import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * REST Controller for File Upload functionality.
 * Provides endpoints for uploading, downloading, and managing files.
 */
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "File Upload", description = "File upload and management endpoints")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    /**
     * Upload a file.
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('FILE_UPLOAD')")
    @Operation(summary = "Upload file", description = "Upload a file and store its metadata")
    public ResponseEntity<ApiResponse<FileUpload>> uploadFile(
            @Parameter(description = "File to upload")
            @RequestParam("file") MultipartFile file,
            
            @Parameter(description = "Type of file (e.g., PRODUCT_IMAGE, DOCUMENT)")
            @RequestParam("fileType") String fileType,
            
            @Parameter(description = "Entity type (e.g., Product, PurchaseOrder)")
            @RequestParam("entityType") String entityType,
            
            @Parameter(description = "Entity ID")
            @RequestParam("entityId") UUID entityId,
            
            @Parameter(description = "File description")
            @RequestParam(value = "description", required = false) String description,
            
            @Parameter(description = "File tags (comma-separated)")
            @RequestParam(value = "tags", required = false) String tags,
            
            @Parameter(description = "Whether file is public")
            @RequestParam(value = "isPublic", required = false, defaultValue = "false") Boolean isPublic,
            
            HttpServletRequest request) throws IOException {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        String uploadedBy = request.getHeader("X-User-ID"); // Assuming user ID is passed in header
        
        log.info("File upload request for tenant: {}, entity: {} {}", tenantId, entityType, entityId);
        
        FileUpload fileUpload = fileUploadService.uploadFile(
                file, fileType, entityType, entityId, description, tags, isPublic, uploadedBy, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(fileUpload, "File uploaded successfully"));
    }

    /**
     * Download a file.
     */
    @GetMapping("/download/{fileId}")
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "Download file", description = "Download a file by its ID")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "File ID")
            @PathVariable UUID fileId,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("File download request for file: {} in tenant: {}", fileId, tenantId);
        
        Resource resource = fileUploadService.loadFileAsResource(fileId, tenantId);
        FileUpload fileUpload = fileUploadService.findFileUploadsByTenant(tenantId, Pageable.unpaged())
                .getContent().stream()
                .filter(fu -> fu.getId().equals(fileId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found"));
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fileUpload.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + fileUpload.getOriginalFilename() + "\"")
                .body(resource);
    }

    /**
     * View a file (inline).
     */
    @GetMapping("/view/{fileId}")
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "View file", description = "View a file inline by its ID")
    public ResponseEntity<Resource> viewFile(
            @Parameter(description = "File ID")
            @PathVariable UUID fileId,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("File view request for file: {} in tenant: {}", fileId, tenantId);
        
        Resource resource = fileUploadService.loadFileAsResource(fileId, tenantId);
        FileUpload fileUpload = fileUploadService.findFileUploadsByTenant(tenantId, Pageable.unpaged())
                .getContent().stream()
                .filter(fu -> fu.getId().equals(fileId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found"));
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fileUpload.getContentType()))
                .body(resource);
    }

    /**
     * Get file uploads for the current tenant with pagination.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "Get file uploads", description = "Retrieves file uploads for the current tenant")
    public ResponseEntity<ApiResponse<Page<FileUpload>>> getFileUploads(
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving file uploads for tenant: {}", tenantId);
        
        Page<FileUpload> fileUploads = fileUploadService.findFileUploadsByTenant(tenantId, pageable);
        return ResponseEntity.ok(ApiResponse.success(fileUploads, "File uploads retrieved successfully"));
    }

    /**
     * Search file uploads with criteria.
     */
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "Search file uploads", description = "Search file uploads with multiple criteria")
    public ResponseEntity<ApiResponse<Page<FileUpload>>> searchFileUploads(
            @Parameter(description = "Entity type to filter by")
            @RequestParam(required = false) String entityType,
            
            @Parameter(description = "Entity ID to filter by")
            @RequestParam(required = false) UUID entityId,
            
            @Parameter(description = "File type to filter by")
            @RequestParam(required = false) String fileType,
            
            @Parameter(description = "Content type to filter by")
            @RequestParam(required = false) String contentType,
            
            @Parameter(description = "Uploaded by user to filter by")
            @RequestParam(required = false) String uploadedBy,
            
            @Parameter(description = "Start date for filtering")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for filtering")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Searching file uploads for tenant: {} with criteria", tenantId);
        
        Page<FileUpload> fileUploads = fileUploadService.searchFileUploads(
                tenantId, entityType, entityId, fileType, contentType, uploadedBy, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(fileUploads, "File uploads search completed"));
    }

    /**
     * Get file uploads for a specific entity.
     */
    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "Get entity files", description = "Retrieves file uploads for a specific entity")
    public ResponseEntity<ApiResponse<Page<FileUpload>>> getEntityFiles(
            @Parameter(description = "Entity type")
            @PathVariable String entityType,
            
            @Parameter(description = "Entity ID")
            @PathVariable UUID entityId,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving files for entity {} {} in tenant: {}", entityType, entityId, tenantId);
        
        Page<FileUpload> fileUploads = fileUploadService.searchFileUploads(
                tenantId, entityType, entityId, null, null, null, null, null, pageable);
        return ResponseEntity.ok(ApiResponse.success(fileUploads, "Entity files retrieved successfully"));
    }

    /**
     * Update file metadata.
     */
    @PutMapping("/{fileId}/metadata")
    @PreAuthorize("hasAuthority('FILE_UPDATE')")
    @Operation(summary = "Update file metadata", description = "Update metadata for a specific file")
    public ResponseEntity<ApiResponse<FileUpload>> updateFileMetadata(
            @Parameter(description = "File ID")
            @PathVariable UUID fileId,
            
            @Parameter(description = "File description")
            @RequestParam(value = "description", required = false) String description,
            
            @Parameter(description = "File tags (comma-separated)")
            @RequestParam(value = "tags", required = false) String tags,
            
            @Parameter(description = "Whether file is public")
            @RequestParam(value = "isPublic", required = false) Boolean isPublic,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Updating metadata for file: {} in tenant: {}", fileId, tenantId);
        
        FileUpload updatedFile = fileUploadService.updateFileMetadata(fileId, description, tags, isPublic, tenantId);
        return ResponseEntity.ok(ApiResponse.success(updatedFile, "File metadata updated successfully"));
    }

    /**
     * Delete a file.
     */
    @DeleteMapping("/{fileId}")
    @PreAuthorize("hasAuthority('FILE_DELETE')")
    @Operation(summary = "Delete file", description = "Delete a file and its metadata")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @Parameter(description = "File ID")
            @PathVariable UUID fileId,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Deleting file: {} in tenant: {}", fileId, tenantId);
        
        fileUploadService.deleteFile(fileId, tenantId);
        return ResponseEntity.ok(ApiResponse.success(null, "File deleted successfully"));
    }

    /**
     * Get file upload statistics for the current tenant.
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('FILE_READ')")
    @Operation(summary = "Get file statistics", description = "Retrieves file upload statistics for the current tenant")
    public ResponseEntity<ApiResponse<FileUploadService.FileUploadStatistics>> getFileStatistics(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving file statistics for tenant: {}", tenantId);
        
        FileUploadService.FileUploadStatistics statistics = fileUploadService.getFileUploadStatistics(tenantId);
        return ResponseEntity.ok(ApiResponse.success(statistics, "File statistics retrieved successfully"));
    }
}
