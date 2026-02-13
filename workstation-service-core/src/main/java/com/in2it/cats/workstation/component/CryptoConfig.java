package com.in2it.cats.workstation.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {

    @Value("${security.encryption.key}")
    private String base64Key;

    @Bean
    public CryptoUtil cryptoUtil() {
        return new CryptoUtil(base64Key);
    }
}
