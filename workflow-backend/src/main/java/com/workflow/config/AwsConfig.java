package com.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.net.URI;
import java.util.Map;

@Configuration
public class AwsConfig {

    @Value("${aws.accessKeyId:}")
    private String accessKeyId;

    @Value("${aws.secretAccessKey:}")
    private String secretAccessKey;

    @Value("${aws.region:us-east-2}")
    private String region;

    @Value("${aws.s3.endpoint:}")
    private String s3Endpoint;

    @Bean
    public AwsCredentialsProvider awsCredentialsProvider() {
        File credsFile = new File("aws-credentials.json");
        if (credsFile.exists()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> creds = mapper.readValue(credsFile, Map.class);
                String keyId = (String) creds.get("accessKeyId");
                String secret = (String) creds.get("secretAccessKey");
                if (keyId != null && secret != null) {
                    System.out.println("[AWS] Cargando credenciales desde aws-credentials.json local");
                    return StaticCredentialsProvider.create(AwsBasicCredentials.create(keyId, secret));
                }
            } catch (Exception e) {
                System.err.println("[AWS] Error al leer aws-credentials.json: " + e.getMessage());
            }
        }

        if (accessKeyId == null || accessKeyId.trim().isEmpty()) {
            System.out.println("[AWS] Intentando cargar credenciales por DefaultCredentialsProvider (IAM/Env)");
            return DefaultCredentialsProvider.create();
        }
        
        System.out.println("[AWS] Cargando credenciales desde propiedades de la aplicacion");
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKeyId, secretAccessKey));
    }

    @Bean
    public S3Client s3Client(AwsCredentialsProvider credentialsProvider) {
        String effectiveRegion = region;
        
        File credsFile = new File("aws-credentials.json");
        if (credsFile.exists()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> creds = mapper.readValue(credsFile, Map.class);
                if (creds.containsKey("region")) {
                    effectiveRegion = (String) creds.get("region");
                }
            } catch (Exception e) {
                // ignore
            }
        }

        var builder = S3Client.builder()
                .credentialsProvider(credentialsProvider)
                .region(Region.of(effectiveRegion));
        
        if (s3Endpoint != null && !s3Endpoint.trim().isEmpty()) {
            builder.endpointOverride(URI.create(s3Endpoint));
        }
        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner(AwsCredentialsProvider credentialsProvider) {
        String effectiveRegion = region;
        
        File credsFile = new File("aws-credentials.json");
        if (credsFile.exists()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> creds = mapper.readValue(credsFile, Map.class);
                if (creds.containsKey("region")) {
                    effectiveRegion = (String) creds.get("region");
                }
            } catch (Exception e) {
                // ignore
            }
        }

        var builder = S3Presigner.builder()
                .credentialsProvider(credentialsProvider)
                .region(Region.of(effectiveRegion));
        
        if (s3Endpoint != null && !s3Endpoint.trim().isEmpty()) {
            builder.endpointOverride(URI.create(s3Endpoint));
        }
        return builder.build();
    }
}
