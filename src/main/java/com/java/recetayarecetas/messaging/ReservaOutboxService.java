package com.java.recetayarecetas.messaging;

import com.java.recetayarecetas.model.Receta;
import com.java.recetayarecetas.model.EventoReserva;
import com.java.recetayarecetas.repository.EventoReservaRepository;

import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Service
public class ReservaOutboxService {

    private final EventoReservaRepository repository;
    private final JsonMapper jsonMapper;

    public ReservaOutboxService(
        EventoReservaRepository repository,
        JsonMapper jsonMapper
    ) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    public void registrar(Receta receta) {

        String eventoId = UUID.randomUUID().toString();

        var medicamentos = receta.getDetalles()
            .stream()
            .map(detalle -> new ReservaSolicitada.Medicamento(
                detalle.getMedicamentoId(),
                detalle.getCantidad()
            ))
            .toList();

        var solicitud = new ReservaSolicitada(
            eventoId,
            receta.getId(),
            receta.getSucursalId(),
            medicamentos
        );

        String mensaje = jsonMapper.writeValueAsString(solicitud);

        repository.save(new EventoReserva(
            eventoId,
            receta.getId(),
            mensaje
        ));
    }
}
