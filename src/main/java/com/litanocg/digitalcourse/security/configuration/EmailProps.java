package com.litanocg.digitalcourse.security.configuration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public class EmailProps {
    @Email
    @NotBlank
    private String from;
    @NotBlank
    @URL
    private String frontendVerifyUrl;
    private int tokenTtlMinutes = 30;

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    public String getFrontendVerifyUrl() { return frontendVerifyUrl; }
    public void setFrontendVerifyUrl(String url) { this.frontendVerifyUrl = url; }
    public int getTokenTtlMinutes() { return tokenTtlMinutes; }
    public void setTokenTtlMinutes(int m) { this.tokenTtlMinutes = m; }
}