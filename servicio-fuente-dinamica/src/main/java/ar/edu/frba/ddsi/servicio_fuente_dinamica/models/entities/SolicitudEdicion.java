package ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.hechos.Categoria;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.hechos.Ubicacion;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.revision.EstadoRevision;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="solicitudes_edicion")
public class SolicitudEdicion {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name="fecha_creacion", nullable=false)
  private LocalDateTime fechaCreacion = LocalDateTime.now();

  @Column(name="fecha_resolucion", nullable=true)
  private LocalDateTime fechaResolucion;

  @Column(name="id_contribuyente", nullable=false)
  private Long idContribuyente;

  @ManyToOne
  @JoinColumn(name="hecho_id", nullable=false)
  private Hecho hechoOriginal;

  @Enumerated(EnumType.STRING)
  @Column(name="estado", nullable=false)
  private EstadoRevision estado = EstadoRevision.PENDIENTE;

  @Column(name = "titulo_propuesta")
  private String tituloPropuesto;

  @Column(name="descripcion_propuesta")
  private String descripcionPropuesta;

  @ManyToOne
  @JoinColumn(name="categoria_propuesta_id")
  private Categoria categoriaPropuesta;

  @Embedded
  private Ubicacion ubicacionPropuesta;

  @Column(name="fecha_acontencimiento_propuesta")
  private LocalDateTime fechaAcontencimientoPropuesta;

  @Transactional
  public Hecho aceptarCambios() {
    Hecho hecho = this.getHechoOriginal();
    if (this.getTituloPropuesto() != null) {
      hecho.setTitulo(this.getTituloPropuesto());
    }
    if (this.getDescripcionPropuesta() != null) {
      hecho.setDescripcion(this.getDescripcionPropuesta());
    }
    if (this.getCategoriaPropuesta() != null) {
      hecho.setCategoria(this.getCategoriaPropuesta());
    }
    if (this.getUbicacionPropuesta() != null) {
      hecho.setUbicacion(this.getUbicacionPropuesta());
    }
    if (this.getFechaAcontencimientoPropuesta() != null) {
      hecho.setFechaAcontencimiento(this.getFechaAcontencimientoPropuesta());
    }

    return hecho;
  }


  // TODO Agregar multimedia si es necesario

}
