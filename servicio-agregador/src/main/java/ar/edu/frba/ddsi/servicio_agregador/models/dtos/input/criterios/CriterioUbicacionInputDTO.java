package ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.criterios;

import lombok.Data;

@Data
public class CriterioUbicacionInputDTO extends CriterioPertenenciaInputDTO{
    private Double latitud;
    private Double longitud;
}
