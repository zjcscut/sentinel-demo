package cn.vlts;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/17 23:18
 */
@Data
@ConfigurationProperties(prefix = "token.server")
public class TokenServerProperties {

    private String nacosServerAddr;

    private String nacosNamespace;

    private String nacosUsername;

    private String nacosPassword;

    private String nacosGroupId;
}
