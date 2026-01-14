package ar.edu.frba.ddsi.servicio_fuente_dinamica.services;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.output.CategoriaOutputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.hechos.Categoria;

import java.util.List;
import java.util.Optional;

public interface ICategoriaService {
  CategoriaOutputDTO buscarPorId(Long id);
  List<CategoriaOutputDTO> buscarTodos();
  Long crear(String nombre);
  void eliminar(Long id);
  Categoria buscarPorNombreOCrear(String nombre);
}