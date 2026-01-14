package ar.edu.frba.ddsi.servicio_agregador.services.impl;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.IFuentesRepository;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.IHechosRepository;
import ar.edu.frba.ddsi.servicio_agregador.services.IFuentesService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FuentesService implements IFuentesService {
  IFuentesRepository fuentesRepository;

  public FuentesService(IFuentesRepository fuentesRepository) {
    this.fuentesRepository = fuentesRepository;
  }

  @Override
  public List<OrigenFuenteDTO> obtenerTodasLasFuentes() {
    try {
      return this.fuentesRepository.findAll().stream()
          .map(f -> new OrigenFuenteDTO(f.getId(),f.getSubfuente(), f.getFuente()))
          .toList();
    } catch (Exception e) {
      throw new RuntimeException("Error al obtener las fuentes", e);
    }
  }

  @Override
  public void eliminarFuente(Long id) {
      fuentesRepository.deleteById(id);
  }
}
