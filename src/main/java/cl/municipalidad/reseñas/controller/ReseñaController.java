package cl.municipalidad.reseñas.controller;

import cl.municipalidad.reseñas.dto.request.DtoCrearReseñaRequest;
import cl.municipalidad.reseñas.model.ReseñaModel;
import cl.municipalidad.reseñas.service.ReseñaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/resenas", "/api/v1/reseñas"})
@RequiredArgsConstructor
@Tag(name = "Módulo de Reseñas Ciudadanas", description = "Endpoints para la gestión y consulta de feedback de los espacios municipales")
public class ReseñaController {

    private final ReseñaService reseñaService;

    @PostMapping("/crear")
    @Operation(summary = "Emitir una nueva opinión", description = "Guarda la calificación de un servicio usando la identidad del ciudadano extraída del token.")
    @ApiResponse(responseCode = "201", description = "Reseña guardada exitosamente")
    @ApiResponse(responseCode = "400", description = "Error de validación en los campos enviados")
    @ApiResponse(responseCode = "401", description = "No autorizado. Token faltante o expirado")
    public ResponseEntity<ReseñaModel> crear(
            @Valid @RequestBody DtoCrearReseñaRequest request,
            @AuthenticationPrincipal String usuarioEmail) { 
        
        ReseñaModel nuevaReseña = reseñaService.guardarReseña(request, usuarioEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReseña);
    }

    @GetMapping("/servicio/{idServicio}")
    @Operation(summary = "Listar reseñas de un servicio específico", description = "Obtiene todo el feedback histórico de una instalación.")
    @ApiResponse(responseCode = "200", description = "Lista de reseñas obtenida correctamente")
    public ResponseEntity<List<ReseñaModel>> listarPorServicio(@PathVariable Long idServicio) {
        return ResponseEntity.ok(reseñaService.obtenerPorServicio(idServicio));
    }
}
