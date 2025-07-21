package com.example.a_to_c_appuser_service.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class MinioStartupRunner {

    @Bean
    public ApplicationRunner runMinioShellScript() {
        return args -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start-minio.bat");
                pb.inheritIO(); // Shows script logs in app console
                Process process = pb.start();
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    System.out.println("✅ MinIO startup script ran successfully.");
                } else {
                    System.err.println("❌ MinIO startup script failed with exit code: " + exitCode);
                }
            } catch (IOException | InterruptedException e) {
                System.err.println("⚠️ Failed to run MinIO startup script.");
                e.printStackTrace();
            }
        };
    }
}

