package com.litanocg.digitalcourse.cloudinary.configuration;


import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@EnableConfigurationProperties(CloudinaryProperties.class)
public class CloudinaryConfig {

//    @Bean
//    public Cloudinary cloudinary(@Value("${cloudinary.url}") String cloudinaryUrl) {
//        return new Cloudinary(cloudinaryUrl);
//    }

    @Bean
    public Cloudinary cloudinary(CloudinaryProperties p) {
        return new Cloudinary(Map.of(
                "cloud_name", p.getCloudName(),
                "api_key",p.getApiKey(),
                "api_secret",p.getApiSecret(),
                "secure",p.isSecure()
        ));
    }
}
