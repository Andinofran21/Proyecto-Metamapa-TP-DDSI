package ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.criterios;

import lombok.Data;

@Data
public class CriterioCategoriaInputDTO extends CriterioPertenenciaInputDTO {
    private String categoria;
}