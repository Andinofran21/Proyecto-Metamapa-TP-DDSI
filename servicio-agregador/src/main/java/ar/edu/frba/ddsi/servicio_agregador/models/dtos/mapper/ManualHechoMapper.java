package ar.edu.frba.ddsi.servicio_agregador.models.dtos.mapper;


import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.HechoResponseDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.dinamica.MultimediaResponseDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.HechoOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.UbicacionDto;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Hecho;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.hechos.Categoria;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.hechos.Multimedia;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.hechos.Ubicacion;
import java.time.LocalDate;
import java.util.List;

public class ManualHechoMapper {
  // TODO
  public HechoOutputDTO map(Hecho hecho) {
    UbicacionDto ubiDTO= new UbicacionDto(hecho.getUbicacion().getLatitud(), hecho.getUbicacion().getLongitud(), hecho.getProvincia());
    OrigenFuenteDTO fuenteDTO = new OrigenFuenteDTO(hecho.getFuente().getId(), hecho.getFuente().getSubfuente(), hecho.getFuente().getFuente());
    List<MultimediaResponseDTO> archivosMultimedia = hecho.getArchivosMultimedia().stream()
        .map(m -> new MultimediaResponseDTO(m.getRutaArchivo(), m.getTipoArchivo()))
        .toList();
    return HechoOutputDTO.builder().
        id(hecho.getId()).
        titulo(hecho.getTitulo()).
        descripcion(hecho.getDescripcion()).
        categoria(hecho.getCategoria().getNombre()).
        ubicacion(ubiDTO).
        fecha(LocalDate.from(hecho.getFechaAcontecimiento())).
        fechaCreacion(hecho.getFechaCreacion()).
        fechaAcontecimiento(hecho.getFechaAcontecimiento()).
        archivosMultimedia(archivosMultimedia).
        origen(fuenteDTO).
        build();
  }

  public Hecho map(HechoResponseDTO hechosResponseDTO) {
    return Hecho.builder()
        .externalId(hechosResponseDTO.getId())
        .titulo(hechosResponseDTO.getTitulo())
        .descripcion(hechosResponseDTO.getDescripcion())
        .categoria(new Categoria(hechosResponseDTO.getCategoria()))
        .ubicacion(new Ubicacion(hechosResponseDTO.getLatitud(), hechosResponseDTO.getLongitud()))
        .fechaAcontecimiento(hechosResponseDTO.getFecha_hecho())
        .eliminado(hechosResponseDTO.getEliminado())
        .build();
  }
}
