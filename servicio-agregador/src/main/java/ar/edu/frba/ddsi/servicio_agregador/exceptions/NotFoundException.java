package ar.edu.frba.ddsi.servicio_agregador.exceptions;

public class NotFoundException extends RuntimeException {

  public NotFoundException(String entidad, String id) {
    super(entidad + "con id" + id + "no encontrado ");
  }
  public NotFoundException(Class<?> entidad, String id) {
    super(entidad.getSimpleName() + " con id " + id + " no encontrado ");
  }

}
