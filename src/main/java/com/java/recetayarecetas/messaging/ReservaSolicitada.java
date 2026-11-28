package com.java.recetayarecetas.messaging;

import java.util.List;

public record ReservaSolicitada(
    String eventoId,
    Long recetaId,
    Long sucursalId,
    List<Medicamento> medicamentos
) {
    public record Medicamento(
        Long medicamentoId,
        Integer cantidad
    ) {}
}
