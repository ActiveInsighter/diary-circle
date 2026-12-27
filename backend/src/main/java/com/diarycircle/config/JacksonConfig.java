package com.diarycircle.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Serialize boxed Long IDs (64-bit Snowflake IDs) as JSON strings to prevent
 * JavaScript Number.MAX_SAFE_INTEGER precision loss, while keeping primitive long
 * counters (pagination total/page/size, memberCount, timestamp) as JSON numbers.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longIdToStringCustomizer() {
        return builder -> builder.serializerByType(Long.class, ToStringSerializer.instance);
    }
}
