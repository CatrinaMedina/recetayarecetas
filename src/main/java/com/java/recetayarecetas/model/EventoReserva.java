package com.java.recetayarecetas.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "eventos_reserva")
public class EventoReserva {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private Long recetaId;

    @Lob
    @Column(nullable = false)
    private String mensaje;

    @Column(nullable = false)
    private boolean publicado;

    @Column(nullable = false)
    private Instant creadoEn;

    protected EventoReserva() {}

    public EventoReserva(
        String id, Long recetaId, String mensaje
    ) {
        this.id = id;
        this.recetaId = recetaId;
        this.mensaje = mensaje;
        this.publicado = false;
        this.creadoEn = Instant.now();
    }

    public String getId() {
        return id;
    }

    public Long getRecetaId() {
        return recetaId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isPublicado() {
        return publicado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public void marcarPublicado() {
        this.publicado = true;
    }
}
