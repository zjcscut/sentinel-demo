package cn.vlts;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/17 23:20
 */
@Configuration
@EnableConfigurationProperties(TokenServerProperties.class)
public class TokenServerAutoConfiguration {
}
