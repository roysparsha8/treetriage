package org.microservicemanagement.treetriage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
@EnableScheduling
public class TreetriageApplication {
    private static final Logger logger = LoggerFactory.getLogger(TreetriageApplication.class);
    public static void main(String[] args) {
        SpringApplication.getShutdownHandlers().add(() -> {
            logger.info("Clearing MODEL files from /tmp directory");
            Path directory = Paths.get("/tmp");
            String pattern = "MODEL_*";
            try(DirectoryStream<Path> stream = Files.newDirectoryStream(directory, pattern)) {
                for(Path path : stream) {
                    if(Files.isRegularFile(path)) {
                        try {
                            Files.delete(path);
                            logger.info("{} file is deleted successfully", path);
                        } catch(IOException e) {
                            logger.info("Error in clearing file {} due to permission or input output error", path);
                        }
                    }
                }
            } catch(IOException e) {
                logger.info("Permission or input output error on searching in directory /tmp");
            }
        });
        SpringApplication.run(TreetriageApplication.class, args);
    }
}
