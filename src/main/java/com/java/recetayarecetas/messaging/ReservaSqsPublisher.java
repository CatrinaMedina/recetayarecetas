package com.java.recetayarecetas.messaging;

import com.java.recetayarecetas.repository.EventoReservaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class ReservaSqsPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(ReservaSqsPublisher.class);

    private final EventoReservaRepository repository;
    private final SqsClient sqsClient;
    private final String queueUrl;

    public ReservaSqsPublisher(
        EventoReservaRepository repository,
        SqsClient sqsClient,
        String queueUrl
    ) {
        this.repository = repository;
        this.sqsClient = sqsClient;
        this.queueUrl = queueUrl;
    }

    @Scheduled(
        fixedDelayString = "${recetaya.sqs.retry-delay-ms:5000}"
    )
    public void publicarPendientes() {

        for (var evento :
             repository.findTop20ByPublicadoFalseOrderByCreadoEnAsc()) {

            try {
                sqsClient.sendMessage(
                    SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(evento.getMensaje())
                        .build()
                );

                evento.marcarPublicado();
                repository.save(evento);

                log.info(
                    "Solicitud publicada. Receta: {}, evento: {}",
                    evento.getRecetaId(),
                    evento.getId()
                );

            } catch (RuntimeException e) {

                log.warn(
                    "Publicacion pendiente. Receta: {}, causa: {}",
                    evento.getRecetaId(),
                    e.getClass().getSimpleName()
                );
            }
        }
    }
}
