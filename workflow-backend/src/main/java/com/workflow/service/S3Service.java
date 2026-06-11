package com.workflow.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import jakarta.annotation.PostConstruct;

@Service
public class S3Service {

    @Autowired
    private S3Client s3Client;

    @Autowired
    private S3Presigner s3Presigner;

    @Value("${aws.s3.bucket:flowgov-documents}")
    private String bucketName;

    @Value("${aws.s3.enabled:false}")
    private boolean s3Enabled;

    private final Path localStoragePath = Paths.get("target/storage");

    public S3Service() {
        try {
            Files.createDirectories(localStoragePath);
        } catch (Exception e) {
            System.err.println("Error al crear directorio de almacenamiento local: " + e.getMessage());
        }
    }

    @PostConstruct
    public void init() {
        File credsFile = new File("aws-credentials.json");
        if (credsFile.exists()) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.Map<?, ?> creds = mapper.readValue(credsFile, java.util.Map.class);
                if (creds.containsKey("bucket")) {
                    this.bucketName = (String) creds.get("bucket");
                    System.out.println("[S3] Bucket sobrescrito desde aws-credentials.json local: " + this.bucketName);
                }
            } catch (Exception e) {
                // ignore
            }
        }
    }

    public void uploadFile(String key, MultipartFile file) throws Exception {
        if (!s3Enabled) {
            Path destination = localStoragePath.resolve(key);
            Files.createDirectories(destination.getParent());
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[LOCAL] Archivo guardado localmente en: " + destination.toAbsolutePath());
            return;
        }

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        System.out.println("[S3] Archivo subido exitosamente a S3: " + key);
    }

    public String generatePresignedUrl(String key, String originalFilename) {
        if (!s3Enabled) {
            return "/api/tramites/local-download/" + key + "?filename=" + originalFilename;
        }

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .responseContentDisposition("attachment; filename=\"" + originalFilename + "\"")
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .getObjectRequest(getObjectRequest)
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();
    }

    public void deleteFile(String key) {
        if (!s3Enabled) {
            try {
                Path fileToDelete = localStoragePath.resolve(key);
                Files.deleteIfExists(fileToDelete);
                System.out.println("[LOCAL] Archivo eliminado localmente: " + fileToDelete.toAbsolutePath());
            } catch (Exception e) {
                System.err.println("Error al eliminar archivo local: " + e.getMessage());
            }
            return;
        }

        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3Client.deleteObject(deleteObjectRequest);
        System.out.println("[S3] Archivo eliminado de S3: " + key);
    }

    public byte[] getLocalFileBytes(String key) throws Exception {
        Path filePath = localStoragePath.resolve(key);
        if (Files.exists(filePath)) {
            return Files.readAllBytes(filePath);
        }
        throw new RuntimeException("Archivo no encontrado en almacenamiento local: " + key);
    }
}
