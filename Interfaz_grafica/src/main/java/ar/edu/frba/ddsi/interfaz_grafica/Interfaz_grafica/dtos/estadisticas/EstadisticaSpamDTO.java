package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas;

import lombok.Data;

@Data
public class EstadisticaSpamDTO {
    private Long cantDeSolicitudesTotal;
    private Long cantDeSolicitudesEliminadas;
    private Float porcentaje;
}
