package com.squadyatra.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("squadyatra.auth")
public record AuthValidationProperties(String validationUrl) {}
