package com.amber.gkamber.config;

import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;

@Configuration
@Slf4j
public class GcsConfig {

    private final String credentialsPath;
    private final String projectId;

    @Autowired
    public GcsConfig( @Value("${gcp.credentials.path}")String credentialsPath, @Value("${gcp.project-id}")String projectId){

        this.credentialsPath = credentialsPath;
        this.projectId = projectId;
    }

    @Bean
    public Storage storage() throws IOException {
        try (FileInputStream serviceAccount = new FileInputStream(credentialsPath)) {
            return StorageOptions.newBuilder()
                    .setProjectId(projectId)
                    .setCredentials(ServiceAccountCredentials.fromStream(serviceAccount))
                    .build()
                    .getService();
        }
    }

    @PostConstruct
    public void logConfig() {
        log.info("Initialized Google Cloud Storage with project: {}", projectId);
    }
}
