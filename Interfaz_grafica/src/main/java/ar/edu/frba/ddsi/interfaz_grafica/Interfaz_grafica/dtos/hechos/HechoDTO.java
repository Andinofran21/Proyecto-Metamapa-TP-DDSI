package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HechoDTO {
    private Long id; // null si es nuevo
    private String titulo;
    private String descripcion;
    private Long idCategoria;
    private String nombreCategoria;
    private Double latitud;
    private Double longitud;
    private String provincia;
    private String categoria;
    private LocalDateTime fechaAcontecimiento;
    private Long idContribuyente; // null si es anónimo
    private List<String> etiquetas;

    private List<MultipartFile> files;
    private List<MultimediaHechoDTO> archivosMultimedia;
    private List<Long> archivos_multimedia;
}
