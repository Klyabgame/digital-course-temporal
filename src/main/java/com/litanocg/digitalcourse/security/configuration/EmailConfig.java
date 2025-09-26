package com.litanocg.digitalcourse.security.configuration;


import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EmailProps.class)
public class EmailConfig {
}
