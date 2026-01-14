package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class SolicitudEliminacionOutputDTO {
    private Long id;
    private Long id_hecho;
    private String fundamento;
    private EstadoSolicitudEliminacion estado;
    private LocalDateTime fechaCreacion;
}