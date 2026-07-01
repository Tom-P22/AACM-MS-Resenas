package cl.municipalidad.reseñas.repository;

import cl.municipalidad.reseñas.model.ReseñaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReseñaRepository extends JpaRepository<ReseñaModel, Long> {
    List<ReseñaModel> findByIdServicio(Long idServicio);
}