package example.micronaut.lesson16.controller;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.*;
import io.micronaut.http.multipart.CompletedFileUpload;
import io.micronaut.http.server.types.files.StreamedFile;
import io.micronaut.http.server.types.files.SystemFile;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * Controller for file upload and download operations.
 *
 * Endpoints:
 * - POST /api/files/upload - Single file upload
 * - POST /api/files/upload/multiple - Multiple files upload
 * - GET /api/files/{filename} - Download file
 * - GET /api/files - List all files
 * - DELETE /api/files/{filename} - Delete file
 */
@Slf4j
@Controller("/api/files")
public class FileUploadController {

    private static final String UPLOAD_DIR = "uploads";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("txt", "pdf", "jpg", "png", "gif");

    public FileUploadController() {
        // Create upload directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
            log.info("Upload directory created/verified: {}", UPLOAD_DIR);
        } catch (IOException e) {
            log.error("Failed to create upload directory", e);
        }
    }

    /**
     * Upload a single file.
     *
     * Example: curl -F "file=@test.txt" http://localhost:8080/api/files/upload
     */
    @Post(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA)
    public HttpResponse<Map<String, Object>> uploadFile(CompletedFileUpload file) {
        log.info("Uploading file: {}", file.getFilename());

        try {
            // Validate file
            validateFile(file);

            // Save file
            String savedFilename = saveFile(file);

            Map<String, Object> response = new HashMap<>();
            response.put("filename", savedFilename);
            response.put("size", file.getSize());
            response.put("contentType", file.getContentType().orElse("unknown"));
            response.put("message", "File uploaded successfully");

            log.info("File uploaded: {} ({} bytes)", savedFilename, file.getSize());
            return HttpResponse.ok(response);

        } catch (IllegalArgumentException e) {
            log.warn("File validation failed: {}", e.getMessage());
            return HttpResponse.badRequest(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            log.error("Failed to save file", e);
            return HttpResponse.serverError(Map.of("error", "Failed to save file"));
        }
    }

    /**
     * Upload multiple files.
     *
     * Example: curl -F "files=@file1.txt" -F "files=@file2.txt" http://localhost:8080/api/files/upload/multiple
     */
    @Post(value = "/upload/multiple", consumes = MediaType.MULTIPART_FORM_DATA)
    public HttpResponse<Map<String, Object>> uploadMultipleFiles(List<CompletedFileUpload> files) {
        log.info("Uploading {} files", files.size());

        List<Map<String, Object>> uploadedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (CompletedFileUpload file : files) {
            try {
                validateFile(file);
                String savedFilename = saveFile(file);

                uploadedFiles.add(Map.of(
                        "filename", savedFilename,
                        "size", file.getSize(),
                        "status", "success"
                ));
            } catch (Exception e) {
                log.warn("Failed to upload file {}: {}", file.getFilename(), e.getMessage());
                errors.add(file.getFilename() + ": " + e.getMessage());
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("uploaded", uploadedFiles);
        response.put("uploadedCount", uploadedFiles.size());
        response.put("failedCount", errors.size());
        if (!errors.isEmpty()) {
            response.put("errors", errors);
        }

        return HttpResponse.ok(response);
    }

    /**
     * Download a file.
     *
     * Example: curl -O http://localhost:8080/api/files/test.txt
     */
    @Get("/{filename}")
    public HttpResponse<StreamedFile> downloadFile(String filename) {
        log.info("Downloading file: {}", filename);

        Path filePath = Paths.get(UPLOAD_DIR, filename);

        if (!Files.exists(filePath)) {
            log.warn("File not found: {}", filename);
            return HttpResponse.notFound();
        }

        try {
            File file = filePath.toFile();
            return HttpResponse.ok(new StreamedFile(file).attach(filename));
        } catch (Exception e) {
            log.error("Failed to download file", e);
            return HttpResponse.serverError();
        }
    }

    /**
     * List all uploaded files.
     *
     * Example: curl http://localhost:8080/api/files
     */
    @Get
    public HttpResponse<Map<String, Object>> listFiles() {
        log.info("Listing all files");

        try {
            List<Map<String, Object>> fileList = new ArrayList<>();

            Files.list(Paths.get(UPLOAD_DIR))
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            fileList.add(Map.of(
                                    "filename", path.getFileName().toString(),
                                    "size", Files.size(path),
                                    "lastModified", Files.getLastModifiedTime(path).toString()
                            ));
                        } catch (IOException e) {
                            log.warn("Failed to read file info: {}", path);
                        }
                    });

            return HttpResponse.ok(Map.of(
                    "files", fileList,
                    "count", fileList.size()
            ));
        } catch (IOException e) {
            log.error("Failed to list files", e);
            return HttpResponse.serverError(Map.of("error", "Failed to list files"));
        }
    }

    /**
     * Delete a file.
     *
     * Example: curl -X DELETE http://localhost:8080/api/files/test.txt
     */
    @Delete("/{filename}")
    public HttpResponse<Map<String, String>> deleteFile(String filename) {
        log.info("Deleting file: {}", filename);

        Path filePath = Paths.get(UPLOAD_DIR, filename);

        if (!Files.exists(filePath)) {
            log.warn("File not found: {}", filename);
            return HttpResponse.notFound(Map.of("error", "File not found"));
        }

        try {
            Files.delete(filePath);
            log.info("File deleted: {}", filename);
            return HttpResponse.ok(Map.of("message", "File deleted successfully"));
        } catch (IOException e) {
            log.error("Failed to delete file", e);
            return HttpResponse.serverError(Map.of("error", "Failed to delete file"));
        }
    }

    /**
     * Validate uploaded file.
     */
    private void validateFile(CompletedFileUpload file) {
        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size (10 MB)");
        }

        // Check file extension
        String filename = file.getFilename();
        String extension = getFileExtension(filename);

        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("File type not allowed: " + extension);
        }

        // Check if file is empty
        if (file.getSize() == 0) {
            throw new IllegalArgumentException("File is empty");
        }
    }

    /**
     * Save file to upload directory.
     */
    private String saveFile(CompletedFileUpload file) throws IOException {
        // Generate unique filename to avoid conflicts
        String originalFilename = file.getFilename();
        String extension = getFileExtension(originalFilename);
        String nameWithoutExt = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
        String uniqueFilename = nameWithoutExt + "_" + System.currentTimeMillis() + "." + extension;

        Path destinationPath = Paths.get(UPLOAD_DIR, uniqueFilename);

        // Save file
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return uniqueFilename;
    }

    /**
     * Get file extension.
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }
}
