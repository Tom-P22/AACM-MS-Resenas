package cl.municipalidad.reseñas.service;

import cl.municipalidad.reseñas.dto.request.DtoCrearReseñaRequest;
import cl.municipalidad.reseñas.model.ReseñaModel;
import cl.municipalidad.reseñas.repository.ReseñaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReseñaService {

    private final ReseñaRepository reseñaRepository;

    @Transactional
    public ReseñaModel guardarReseña(DtoCrearReseñaRequest request, String usuarioEmail) {
        log.info("Registrando nueva reseña para el servicio ID: {} por el usuario: {}", request.getIdServicio(), usuarioEmail);
        
        ReseñaModel modelo = new ReseñaModel();
        modelo.setIdServicio(request.getIdServicio());
        modelo.setCalificacion(request.getCalificacion());
        modelo.setComentario(request.getComentario());
        modelo.setUsuarioEmail(usuarioEmail);

        return reseñaRepository.save(modelo);
    }

    @Transactional
    public ReseñaModel registrarReserva(Long reservaId, Long usuarioId, Long canchaId, String correo, Integer estrellas, String comentario) {
        if (reseñaRepository.findByIdReserva(reservaId).isPresent()) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya tiene una reseña.");
        }
        var item = new ReseñaModel();
        item.setIdReserva(reservaId);
        item.setIdUsuario(usuarioId);
        item.setIdServicio(canchaId);
        item.setUsuarioEmail(correo);
        item.setCalificacion(estrellas);
        item.setComentario(comentario.trim());
        return reseñaRepository.saveAndFlush(item);
    }

    @Transactional(readOnly = true)
    public List<ReseñaRepository.Puntaje> puntajes() {
        return reseñaRepository.puntajes();
    }

    @Transactional(readOnly = true)
    public List<Long> reservasEvaluadas(Long usuarioId) {
        return reseñaRepository.reservasEvaluadas(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<ReseñaModel> obtenerPorServicio(Long idServicio) {
        log.debug("Buscando reseñas para el servicio ID: {}", idServicio);
        return reseñaRepository.findByIdServicio(idServicio);
    }
}
