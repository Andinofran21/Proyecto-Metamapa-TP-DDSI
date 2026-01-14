package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResumenDashboardDTO {
    private long cantidadHechos;
    private long cantidadFuentes;
    private long cantidadSolicitudesPendientes;
}