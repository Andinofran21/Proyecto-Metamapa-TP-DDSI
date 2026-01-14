package ar.edu.frba.ddsi.servicio_agregador.models.repositories.specifications;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.HechoFilterDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Coleccion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Hecho;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.algoritmos.TipoAlgoritmoDeConsenso;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class HechoSpecificationBuilder {

  /**
   * Construye la Specification<Hecho> principal basada en todos los filtros.
   */
  public Specification<Hecho> build(HechoFilterDTO filtro) {
    // Empezamos con una Specification que no hace nada (true)
    Specification<Hecho> spec = Specification.where(this.isNotEliminado());

    // --- Filtros Obligatorios (Contexto) ---
    if(filtro.getColeccionId() != null) {
      spec = spec.and(this.belongsToColeccion(filtro.getColeccionId()));
    }


    if (filtro.getNavegacionCurada()) {
      spec = spec.and(this.isConsensuadoPara(filtro.getAlgoritmoConsenso()));
    }

    // --- Filtros Opcionales (Query Params) ---
    if (filtro.getFechaDesde() != null) {
      spec = spec.and(this.fechaDesde(filtro.getFechaDesde()));
    }
    if (filtro.getFechaHasta() != null) {
      spec = spec.and(this.fechaHasta(filtro.getFechaHasta()));
    }
    if (filtro.getProvincia() != null && !filtro.getProvincia().isBlank()) {
      spec = spec.and(this.hasProvincia(filtro.getProvincia()));
    }
    if (filtro.getCategoriaId() != null) {
      spec = spec.and(this.hasCategoriaId(filtro.getCategoriaId()));
    }
    if (filtro.getFuenteId() != null) {
      spec = spec.and(this.hasFuenteId(filtro.getFuenteId()));
    }
    if(filtro.getTitulo() != null && !filtro.getTitulo().isBlank()) {
      spec = spec.and(this.hasTitulo(filtro.getTitulo()));
    }

    return spec;
  }

  private Specification<Hecho> hasTitulo(String titulo) {
    return (root, query, cb) -> cb.like(cb.lower(root.get("titulo")),  titulo.toLowerCase());
  }

  // --- Métodos de Specification (privados o estáticos) ---

  private Specification<Hecho> isNotEliminado() {
    return (root, query, cb) -> cb.isFalse(root.get("eliminado"));
  }

  private Specification<Hecho> belongsToColeccion(Long coleccionId) {
    return (root, query, cb) -> {
      Join<Hecho, Coleccion> coleccionJoin = root.join("colecciones");
      return cb.equal(coleccionJoin.get("id"), coleccionId);
    };
  }

  private Specification<Hecho> isConsensuadoPara(TipoAlgoritmoDeConsenso algoritmo) {
    return (root, query, cb) -> {
      if (algoritmo == null) {
        // Si se pide curado pero la colección no tiene algoritmo, no devuelve nada.
        return cb.disjunction(); // (WHERE false)
      }
      // Asume que 'tieneConsenso' es una List<TipoAlgoritmoDeConsenso> en Hecho.java
      return cb.isMember(algoritmo, root.get("tieneConsenso"));
    };
  }

  private Specification<Hecho> fechaDesde(LocalDateTime fecha) {
    return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fechaAcontecimiento"), fecha);
  }

  private Specification<Hecho> fechaHasta(LocalDateTime fecha) {
    return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("fechaAcontecimiento"), fecha);
  }

  private Specification<Hecho> hasProvincia(String provincia) {
    return (root, query, cb) -> cb.equal(cb.lower(root.get("provincia")), provincia.toLowerCase());
  }

  private Specification<Hecho> hasCategoriaId(Long categoriaId) {
    // Asume que 'categoria' es un objeto Categoria en Hecho.java
    return (root, query, cb) -> cb.equal(root.get("categoria").get("id"), categoriaId);
  }

  private Specification<Hecho> hasFuenteId(Long fuenteId) {
    // Asume que 'fuente' es un objeto Fuente en Hecho.java
    return (root, query, cb) -> cb.equal(root.get("fuente").get("id"), fuenteId);
  }
}
