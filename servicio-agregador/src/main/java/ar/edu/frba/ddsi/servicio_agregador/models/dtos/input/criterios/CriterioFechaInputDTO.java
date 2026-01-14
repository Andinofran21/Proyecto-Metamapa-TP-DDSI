package ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.criterios;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CriterioFechaInputDTO extends CriterioPertenenciaInputDTO {
    private LocalDateTime desde;
    private LocalDateTime hasta;
}