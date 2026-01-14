package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions;

public class EntitieCreateException extends RuntimeException {
  public EntitieCreateException(String entidad) {
    super("Error al crear la entidad: " + entidad);
  }
}
