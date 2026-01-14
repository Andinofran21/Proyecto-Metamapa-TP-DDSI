package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes;
import lombok.Data;

@Data
public class SolicitudEliminacionInputDTO {
    private Long id_hecho;
    private String fundamento;
}