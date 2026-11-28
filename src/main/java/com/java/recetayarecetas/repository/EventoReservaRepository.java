package com.java.recetayarecetas.repository;

import com.java.recetayarecetas.model.EventoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventoReservaRepository
        extends JpaRepository<EventoReserva, String> {

    List<EventoReserva>
        findTop20ByPublicadoFalseOrderByCreadoEnAsc();
}
