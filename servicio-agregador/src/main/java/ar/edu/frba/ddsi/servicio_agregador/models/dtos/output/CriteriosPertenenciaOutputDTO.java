package ar.edu.frba.ddsi.servicio_agregador.models.dtos.output;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.TipoCriterio;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.Setter;
import java.time.LocalDateTime;

@Data
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CriteriosPertenenciaOutputDTO {
    private Long id;
    private TipoCriterio tipo; // Enum: CATEGORIA, FECHA, TITULO, etc.

    // Campos para CriterioCategoria
    private Long idCategoria;
    private String nombreCategoria;

    // Campos para CriterioTitulo y CriterioDescripcion
    private String titulo;      // O 'palabraClave'
    private String descripcion; // O 'palabraClave'

    // Campos para CriterioFecha
    private LocalDateTime desde;
    private LocalDateTime hasta;

    // Campos para CriterioUbicacion
    private Double latitud;
    private Double longitud;
    private String provincia;
}
