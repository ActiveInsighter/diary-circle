package com.diarycircle.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Auth auth = new Auth();
    private Wx wx = new Wx();
    private Storage storage = new Storage();

    @Data
    public static class Auth {
        private boolean devLoginEnabled = false;
    }

    @Data
    public static class Wx {
        private boolean contentSecurityEnabled = false;
    }

    @Data
    public static class Storage {
        private String provider = "minio";
        private String endpoint;
        private String bucket;
        private String accessKey;
        private String secretKey;
        private int presignExpireSeconds = 900;
    }
}
