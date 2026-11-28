package cl.municipalidad.reseñas.controller;

import cl.municipalidad.reseñas.model.ReseñaModel;
import cl.municipalidad.reseñas.service.ReseñaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/resenas", "/api/v1/reseñas"})
@RequiredArgsConstructor
@Tag(name = "Módulo de Reseñas Ciudadanas", description = "Endpoints para la gestión y consulta de feedback de los espacios municipales")
public class ReseñaController {

    private final ReseñaService reseñaService;

    @org.springframework.beans.factory.annotation.Value("${RESENAS_RESERVAS_BASE_URL:http://localhost:8084}")
    private String reservasUrl;

    @PostMapping("/crear")
    public ResponseEntity<ReseñaModel> crear(@Valid @RequestBody NuevaResena request,
            org.springframework.security.core.Authentication auth, @RequestHeader("Authorization") String token) {
        Long usuario = usuarioId(auth);
        Integer cancha;
        try {
            cancha = org.springframework.web.client.RestClient.create(reservasUrl).get()
                    .uri("/api/v1/reservas/{id}/cancha-para-resena", request.idReserva())
                    .header("Authorization", token).retrieve().body(Integer.class);
        } catch (org.springframework.web.client.HttpClientErrorException error) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo puedes evaluar una reserva propia, confirmada y finalizada.");
        } catch (org.springframework.web.client.RestClientException error) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible verificar tu reserva.");
        }
        if (cancha == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(reseñaService.registrarReserva(request.idReserva(), usuario,
                    cancha.longValue(), auth.getName(), request.calificacion(), request.comentario()));
        } catch (org.springframework.dao.DataIntegrityViolationException error) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya tiene una reseña.");
        }
    }

    @GetMapping("/puntajes")
    public List<cl.municipalidad.reseñas.repository.ReseñaRepository.Puntaje> puntajes() {
        return reseñaService.puntajes();
    }

    @GetMapping("/reservas-evaluadas")
    public List<Long> reservasEvaluadas(org.springframework.security.core.Authentication auth) {
        return reseñaService.reservasEvaluadas(usuarioId(auth));
    }

    private Long usuarioId(org.springframework.security.core.Authentication auth) {
        if (auth != null && auth.getDetails() instanceof Long id) return id;
        throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public record NuevaResena(@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Positive Long idReserva,
                             @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5) Integer calificacion,
                             @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 500) String comentario) {}

    @GetMapping("/servicio/{idServicio}")
    @Operation(summary = "Listar reseñas de un servicio específico", description = "Obtiene todo el feedback histórico de una instalación.")
    @ApiResponse(responseCode = "200", description = "Lista de reseñas obtenida correctamente")
    public ResponseEntity<List<ReseñaModel>> listarPorServicio(@PathVariable Long idServicio) {
        return ResponseEntity.ok(reseñaService.obtenerPorServicio(idServicio));
    }
}
