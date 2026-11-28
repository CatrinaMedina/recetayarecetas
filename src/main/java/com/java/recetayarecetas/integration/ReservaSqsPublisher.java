package com.java.recetayarecetas.integration;

import com.java.recetayarecetas.model.Receta;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.core.exception.SdkException;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

public class ReservaSqsPublisher {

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

        Map<String, Object> evento = Map.of(
            "eventoId", UUID.randomUUID().toString(),
            "recetaId", receta.getId(),
            "sucursalId", receta.getSucursalId(),
            "medicamentos", medicamentos
        );

        String mensaje = jsonMapper.writeValueAsString(evento);

        try {
            sqsClient.sendMessage(
                SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(mensaje)
                    .build()
            );
        } catch (SdkException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo enviar la solicitud de reserva",
                e
            );
        }
    }
}
