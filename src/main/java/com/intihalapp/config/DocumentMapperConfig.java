package com.intihalapp.config;

import com.intihalapp.mapper.DocumentMapper;
import com.intihalapp.mapper.DocumentMapperManual;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DocumentMapperConfig {

    @Bean
    public DocumentMapper documentMapper() {
        return new DocumentMapperManual();
    }
}
