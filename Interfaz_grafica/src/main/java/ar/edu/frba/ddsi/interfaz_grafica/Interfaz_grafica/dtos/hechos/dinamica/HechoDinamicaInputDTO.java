package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.dinamica;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HechoDinamicaInputDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private Double latitud;
  private Double longitud;
  private LocalDateTime fechaAcontecimiento;
  private Long idContribuyente;
  private List<Long> archivosMultimedia;
  private List<MultipartFile> files;
}
