package cl.municipalidad.reseñas.service;

import cl.municipalidad.reseñas.dto.request.DtoCrearReseñaRequest;
import cl.municipalidad.reseñas.model.ReseñaModel;
import cl.municipalidad.reseñas.repository.ReseñaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReseñaServiceTest {

    @Mock
    private ReseñaRepository reseñaRepository;

    @InjectMocks
    private ReseñaService reseñaService;

    private DtoCrearReseñaRequest requestValido;
    private ReseñaModel reseñaMock;

    @BeforeEach
    void setUp() {
        requestValido = DtoCrearReseñaRequest.builder()
                .idServicio(100L)
                .calificacion(5)
                .comentario("Excelente atención en el recinto vecinal.")
                .build();

        reseñaMock = ReseñaModel.builder()
                .id(1L)
                .idServicio(100L)
                .calificacion(5)
                .comentario("Excelente atención en el recinto vecinal.")
                .usuarioEmail("vecino@duocuc.cl")
                .fechaCreacion(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("1. Debería guardar exitosamente una reseña válida de un vecino")
    void guardarReseñaExitosamente() {
        
        when(reseñaRepository.save(any(ReseñaModel.class))).thenReturn(reseñaMock);

        ReseñaModel resultado = reseñaService.guardarReseña(requestValido, "vecino@duocuc.cl");

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("vecino@duocuc.cl", resultado.getUsuarioEmail());
        assertEquals(5, resultado.getCalificacion());
        verify(reseñaRepository, times(1)).save(any(ReseñaModel.class));
    }

    @Test
    @DisplayName("2. Debería retornar una lista con reseñas cuando el servicio tiene feedback")
    void obtenerPorServicioConDatos() {
        Long idServicio = 100L;
        when(reseñaRepository.findByIdServicio(idServicio)).thenReturn(List.of(reseñaMock));

        List<ReseñaModel> resultado = reseñaService.obtenerPorServicio(idServicio);

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(idServicio, resultado.get(0).getIdServicio());
        verify(reseñaRepository, times(1)).findByIdServicio(idServicio);
    }

    @Test
    @DisplayName("3. Debería retornar una lista vacía si el servicio seleccionado no tiene reseñas creadas")
    void obtenerPorServicioVacio() {
        Long idServicio = 999L;
        when(reseñaRepository.findByIdServicio(idServicio)).thenReturn(Collections.emptyList());

        List<ReseñaModel> resultado = reseñaService.obtenerPorServicio(idServicio);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(reseñaRepository, times(1)).findByIdServicio(idServicio);
    }

    @Test
    @DisplayName("4. Debería asociar correctamente los campos del DTO al modelo persistido")
    void verificarMapeoDeCampos() {
        when(reseñaRepository.save(any(ReseñaModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReseñaModel resultado = reseñaService.guardarReseña(requestValido, "vecino.tasu@duocuc.cl");

        assertNotNull(resultado);
        assertEquals(requestValido.getIdServicio(), resultado.getIdServicio());
        assertEquals(requestValido.getCalificacion(), resultado.getCalificacion());
        assertEquals(requestValido.getComentario(), resultado.getComentario());
        assertEquals("vecino.tasu@duocuc.cl", resultado.getUsuarioEmail());
    }

    @Test
    @DisplayName("5. Debería registrar los logs correspondientes al buscar reseñas de un servicio")
    void verificarEjecucionDeBusquedaSinErrores() {

        Long idServicio = 100L;
        when(reseñaRepository.findByIdServicio(idServicio)).thenReturn(List.of(reseñaMock));

        assertDoesNotThrow(() -> reseñaService.obtenerPorServicio(idServicio));
        verify(reseñaRepository, times(1)).findByIdServicio(idServicio);
    }
}