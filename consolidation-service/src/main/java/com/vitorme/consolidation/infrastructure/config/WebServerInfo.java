package com.vitorme.consolidation.infrastructure.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.vitorme.consolidation.SpringBootApp;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Component
public class WebServerInfo {

    public static final String VERSION_PREFIX = "v";
    public static final String LOCALHOST_URL_PREFIX = "http://localhost:";
    public static final String SWAGGER_PATH = "/swagger-ui/index.html";

    @Value("${spring.profiles.active:}")
    private List<String> profiles;

    @Value("${server.port:8080}")
    private int port;

    @Value("${server.servlet.context-path:}")
    private String basePath;

    private final ApplicationContext context;

    public WebServerInfo(ApplicationContext context) {
        this.context = context;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void afterStartup() {
        long startup = System.currentTimeMillis() - SpringBootApp.STARTUP_TIMESTAMP;
        String profiles = this.getProfiles().toString();
        String description = "STARTED!\n" + """

            ============================================================
            Application up and running!

            - Group       : {}
            - Name        : {}
            - Version     : {}

            - Startup     : {} ms
            - Profiles    : {}
            - Base URL    : {}
            - Swagger UI  : {}
            ============================================================
        """;
        log.info(
            description,
            getAppGroup(), getAppName(), getAppVersion(),
            startup, profiles, getBaseUrl(), getSwaggerUrl()
        );
    }

    public String getAppName() {
        return this.context.getBean(BuildProperties.class).getName();
    }

    public String getAppGroup() {
        return this.context.getBean(BuildProperties.class).getGroup();
    }

    public String getAppVersion() {
        return VERSION_PREFIX + this.context.getBean(BuildProperties.class).getVersion();
    }

    public String getBaseUrl() {
        return LOCALHOST_URL_PREFIX + port + basePath;
    }

    public String getSwaggerUrl() {
        return getBaseUrl() + SWAGGER_PATH;
    }

}
