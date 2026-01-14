package ar.edu.frba.ddsi.servicio_agregador.models.dtos.mapper;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.ColeccionOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.CriteriosPertenenciaOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Coleccion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.CriterioCategoria;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.CriterioDescripcion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.CriterioFecha;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.CriterioTitulo;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.CriterioUbicacion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.ICriterioPertenencia;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.TipoCriterio;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ManualColeccionMapper {
  public ColeccionOutputDTO mapToDTO(Coleccion coleccion) {
    ColeccionOutputDTO dto = new ColeccionOutputDTO();
    List<OrigenFuenteDTO> fuentesDTO = coleccion.getFuentes().stream()
        .map(origenFuente -> OrigenFuenteDTO.builder()
            .id(origenFuente.getId())
            .fuente(origenFuente.getSubfuente())
            .tipoFuente(origenFuente.getFuente())
            .build())
        .toList();
    dto.setId(coleccion.getId().toString());
    dto.setTitulo(coleccion.getTitulo());
    dto.setDescripcion(coleccion.getDescripcion());
    dto.setFuentes(fuentesDTO);
    dto.setTipoAlgoritmoDeConsenso(coleccion.getAlgoritmo());
    dto.setCantHechos(coleccion.getHechos().size());

    // Mapeo de la lista de criterios
    if (coleccion.getCriterios() != null && !coleccion.getCriterios().isEmpty()) {
      List<CriteriosPertenenciaOutputDTO> listaCriterios = coleccion.getCriterios().stream()
          .map(this::mapCriterioToDTO) // Llamada al método auxiliar
          .collect(Collectors.toList());
      dto.setCriteriosDePertenencia(listaCriterios);
    } else {
      dto.setCriteriosDePertenencia(Collections.emptyList());
    }
    /*if (coleccion.getHechos() != null) {
      dto.setHechos(coleccion.getHechos().stream()
          .map(ManualHechoMapper::mapHechoToHechoOutputDTO)
          .toList());
    }*/
    return dto;
  }

  // Método polimórfico manual
  private CriteriosPertenenciaOutputDTO mapCriterioToDTO(ICriterioPertenencia criterio) {
    CriteriosPertenenciaOutputDTO.CriteriosPertenenciaOutputDTOBuilder builder = CriteriosPertenenciaOutputDTO.builder();

    builder.id(criterio.getId());

    // Determinamos el tipo y extraemos los datos específicos
    if (criterio instanceof CriterioCategoria c) {
      builder.tipo(TipoCriterio.CATEGORIA);
      if (c.getCategoria() != null) {
        builder.idCategoria(c.getCategoria().getId());
        builder.nombreCategoria(c.getCategoria().getNombre());
      }
    }
    else if (criterio instanceof CriterioFecha c) {
      builder.tipo(TipoCriterio.FECHA);
      builder.desde(c.getDesde()); // Asegúrate de tener getters en CriterioFecha
      builder.hasta(c.getHasta());
    }
    else if (criterio instanceof CriterioTitulo c) {
      builder.tipo(TipoCriterio.TITULO);
      builder.titulo(c.getPalabraClave()); // Asumiendo que el campo se llama palabraClave
    }
    else if (criterio instanceof CriterioDescripcion c) {
      builder.tipo(TipoCriterio.DESCRIPCION);
      builder.descripcion(c.getPalabraClave());
    }
    else if (criterio instanceof CriterioUbicacion c) {
      builder.tipo(TipoCriterio.UBICACION);
      builder.latitud(c.getLatitud());
      builder.longitud(c.getLongitud());
      builder.provincia(c.getProvincia());
    }

    return builder.build();
  }
}
