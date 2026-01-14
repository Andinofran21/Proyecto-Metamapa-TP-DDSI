package ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.estadisticas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResumenDashboardDTO {
    private long cantidadHechos;
    private long cantidadFuentes;
    private long cantidadSolicitudesPendientes;
}
