package ar.edu.frba.ddsi.servicio_agregador.services;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import java.util.List;

public interface IFuentesService {
  List<OrigenFuenteDTO> obtenerTodasLasFuentes();

  void eliminarFuente(Long id);
}
