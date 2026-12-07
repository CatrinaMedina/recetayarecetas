
package com.java.recetayarecetas.integration;

import com.java.recetayarecetas.model.Receta;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.core.exception.SdkException;
import tools.jackson.databind.json.JsonMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

public class ReservaSqsPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(ReservaSqsPublisher.class);

    private final SqsClient sqsClient;
    private final JsonMapper jsonMapper;
    private final String queueUrl;

    public ReservaSqsPublisher(
        SqsClient sqsClient,
        JsonMapper jsonMapper,
        String queueUrl
    ) {
        this.sqsClient = sqsClient;
        this.jsonMapper = jsonMapper;
        this.queueUrl = queueUrl;
    }

    public void publicar(Receta receta) {

        var medicamentos = receta.getDetalles()
            .stream()
            .map(detalle -> Map.of(
                "medicamentoId", detalle.getMedicamentoId(),
                "cantidad", detalle.getCantidad()
            ))
            .toList();

        String eventoId = UUID.randomUUID().toString();

        Map<String, Object> evento = Map.of(
            "eventoId", eventoId,
            "recetaId", receta.getId(),
            "sucursalId", receta.getSucursalId(),
            "medicamentos", medicamentos
        );

        String mensaje = jsonMapper.writeValueAsString(evento);

        try {
            var respuesta = sqsClient.sendMessage(
                SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(mensaje)
                    .build()
            );

            log.info(
                "Reserva publicada en SQS: recetaId={}, eventoId={}, messageId={}",
                receta.getId(),
                eventoId,
                respuesta.messageId()
            );

        } catch (SdkException e) {

            log.error(
                "Error publicando reserva: recetaId={}, eventoId={}",
                receta.getId(),
                eventoId,
                e
            );

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo enviar la solicitud de reserva",
                e
            );
        }
    }
}
