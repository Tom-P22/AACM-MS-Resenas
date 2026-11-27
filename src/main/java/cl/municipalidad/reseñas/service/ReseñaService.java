package cl.municipalidad.reseñas.service;

import cl.municipalidad.reseñas.dto.request.DtoCrearReseñaRequest;
import cl.municipalidad.reseñas.model.ReseñaModel;
import cl.municipalidad.reseñas.repository.ReseñaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Transactional(readOnly = true)
    public List<ReseñaModel> obtenerPorServicio(Long idServicio) {
        log.debug("Buscando reseñas para el servicio ID: {}", idServicio);
        return reseñaRepository.findByIdServicio(idServicio);
    }
}
