package ar.edu.frba.ddsi.servicio_agregador.exceptions;

public class DuplicateException extends RuntimeException {
  public DuplicateException(String entidad, String campo, String valor) {
    super(String.format("Ya existe una entidad %s con %s: '%s'", entidad, campo, valor));
  }
}
