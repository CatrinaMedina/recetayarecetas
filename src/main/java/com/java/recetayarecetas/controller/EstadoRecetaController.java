package com.java.recetayarecetas.controller;

import com.java.recetayarecetas.service.RecetaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/interno/recetas")
public class EstadoRecetaController {

    private final RecetaService recetaService;

    public EstadoRecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<Void> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> datos) {

        recetaService.actualizarEstado(id, datos.get("estado"));

        return ResponseEntity.noContent().build();
    }
}
