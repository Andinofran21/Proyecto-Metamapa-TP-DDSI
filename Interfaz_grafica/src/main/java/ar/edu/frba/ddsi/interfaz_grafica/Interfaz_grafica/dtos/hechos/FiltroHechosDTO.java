package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class FiltroHechosDTO {
  Boolean navegacionCurada;
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  LocalDateTime fechaDesde;
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  LocalDateTime fechaHasta;
  Long categoriaId;
  String provincia;
  Long fuenteId;
  Pageable pageable;
}

/*navegacionCurada(navegacionCurada)
        .fechaDesde(fechaDesde)
        .fechaHasta(fechaHasta)
        .categoriaId(categoriaId)
        .provincia(provincia)
        .fuenteId(fuenteId)*/
