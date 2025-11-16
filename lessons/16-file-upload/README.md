# Lesson 16: File Upload and Download

## Overview

Learn how to handle file uploads and downloads in Micronaut applications.

**Topics Covered:**
- Multipart file upload
- File download with streaming
- File validation (size, type)
- Temporary file handling
- Progress tracking

## Key Concepts

### File Upload
```java
@Post(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA)
public HttpResponse<String> upload(CompletedFileUpload file) {
    // Handle file upload
    return HttpResponse.ok("Uploaded: " + file.getFilename());
}
```

### File Download
```java
@Get("/download/{filename}")
public HttpResponse<StreamedFile> download(String filename) {
    File file = new File(UPLOAD_DIR, filename);
    return HttpResponse.ok(new StreamedFile(file));
}
```

## Example Implementation

See `example/` directory for:
- `FileUploadController.java` - Upload/download endpoints
- `FileValidationService.java` - File validation logic
- Configuration for max file sizes

## Running the Example

```bash
cd example
./mvnw mn:run
```

Test upload:
```bash
curl -F "file=@test.txt" http://localhost:8080/api/files/upload
```

## Next Steps

Continue to Lesson 17: WebSockets
