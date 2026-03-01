package com.eatclub.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "eatclub")
public class ApplicationConfig {

    private String upstreamUrl;
}
