package cl.municipalidad.reseñas.repository;

import cl.municipalidad.reseñas.model.ReseñaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReseñaRepository extends JpaRepository<ReseñaModel, Long> {
    List<ReseñaModel> findByIdServicio(Long idServicio);
    java.util.Optional<ReseñaModel> findByIdReserva(Long idReserva);
    @org.springframework.data.jpa.repository.Query("select r.idReserva from ReseñaModel r where r.idUsuario = :id and r.idReserva is not null")
    List<Long> reservasEvaluadas(@org.springframework.data.repository.query.Param("id") Long id);


    interface Puntaje {
        Long getIdCancha();
        Double getPromedio();
        Long getCantidad();
    }

    @org.springframework.data.jpa.repository.Query("select r.idServicio as idCancha, avg(r.calificacion) as promedio, count(r) as cantidad from ReseñaModel r where r.idReserva is not null group by r.idServicio")
    List<Puntaje> puntajes();
}
