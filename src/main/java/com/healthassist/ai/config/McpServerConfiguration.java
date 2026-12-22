package com.healthassist.ai.config;

import com.healthassist.ai.tool.InsuranceTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfiguration {

    @Bean
    public ToolCallbackProvider insuranceToolProvider(
            InsuranceTools insuranceTools) {

        return MethodToolCallbackProvider.builder()
                .toolObjects(insuranceTools)
                .build();
    }
}