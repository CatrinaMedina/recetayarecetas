package com.java.recetayarecetas.config;

import com.java.recetayarecetas.messaging.ReservaSqsPublisher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@ConditionalOnProperty(
    name = "recetaya.sqs.enabled",
    havingValue = "true"
)
public class SqsConfig {

    @Bean
    public SqsClient sqsClient(
        @Value("${recetaya.sqs.region}") String region
    ) {
        return SqsClient.builder()
            .region(Region.of(region))
            .build();
    }

    @Bean
    public ReservaSqsPublisher reservaSqsPublisher(
        SqsClient sqsClient,
        JsonMapper jsonMapper,
        @Value("${recetaya.sqs.queue-url}") String queueUrl
    ) {
        return new ReservaSqsPublisher(
            sqsClient,
            jsonMapper,
            queueUrl
        );
    }
}
