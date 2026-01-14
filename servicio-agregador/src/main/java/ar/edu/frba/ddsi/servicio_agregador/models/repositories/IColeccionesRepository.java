package ar.edu.frba.ddsi.servicio_agregador.models.repositories;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.CategoriaOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.ColeccionOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Coleccion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.hechos.Categoria;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.querysDTO.IProvinciaCantidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IColeccionesRepository extends JpaRepository<Coleccion, Long> {

  @Query("SELECT h.provincia AS provincia, COUNT(h) AS cantidad FROM Coleccion c JOIN c.hechos h WHERE c.id = :id GROUP BY h.provincia ORDER BY COUNT(h) DESC")
  List<IProvinciaCantidad> provinciasConMasHechosEnColeccion(Long id);

  @Query("SELECT DISTINCT h.provincia FROM Coleccion c JOIN c.hechos h WHERE c.id = :id")
  List<String> findProvinciasByIdColeccion(Long id);

  Collection<Coleccion> findTop5ByOrderByIdDesc();

  @Query("SELECT DISTINCT h.categoria AS categoria FROM Coleccion c JOIN c.hechos h WHERE c.id = :id")
  List<Categoria> findCategoriasByIdColeccion(Long id);

  Boolean existsByTitulo(String titulo);
}
