package com.java.recetayarecetas.config;

import com.java.recetayarecetas.messaging.ReservaSqsPublisher;
import com.java.recetayarecetas.repository.EventoReservaRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.time.Duration;

@Configuration
@EnableScheduling
@ConditionalOnProperty(
    name = "recetaya.sqs.enabled",
    havingValue = "true"
)
public class SqsConfig {

    @Bean(destroyMethod = "close")
    public SqsClient sqsClient(
        @Value("${recetaya.sqs.region}") String region
    ) {

        if (region.isBlank()) {
            throw new IllegalStateException(
                "AWS_REGION es obligatorio"
            );
        }

        return SqsClient.builder()
            .region(Region.of(region))
            .overrideConfiguration(config -> config
                .apiCallAttemptTimeout(Duration.ofSeconds(4))
                .apiCallTimeout(Duration.ofSeconds(10)))
            .build();
    }

    @Bean
    public ReservaSqsPublisher reservaSqsPublisher(
        EventoReservaRepository repository,
        SqsClient sqsClient,
        @Value("${recetaya.sqs.queue-url}") String queueUrl
    ) {

        if (queueUrl.isBlank()) {
            throw new IllegalStateException(
                "SQS_QUEUE_URL es obligatorio"
            );
        }

        return new ReservaSqsPublisher(
            repository, sqsClient, queueUrl
        );
    }
}
