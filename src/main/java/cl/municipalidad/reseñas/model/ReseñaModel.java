package cl.municipalidad.reseñas.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "resenas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReseñaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idServicio;

    @Column(unique = true)
    private Long idReserva;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private Long idUsuario;

    @Column(nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String usuarioEmail; 

    @Column(nullable = false)
    private Integer calificacion; 

    @Column(length = 500)
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}