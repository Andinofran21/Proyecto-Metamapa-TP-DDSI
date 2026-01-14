package ar.edu.frba.ddsi.servicio_agregador.models.repositories;


import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.hechos.Multimedia;
import org.springframework.data.jpa.repository.JpaRepository;


public interface IMultimediaRepository extends JpaRepository<Multimedia, Long>{
  Multimedia findByRutaArchivo(String rutaArchivo);
}
