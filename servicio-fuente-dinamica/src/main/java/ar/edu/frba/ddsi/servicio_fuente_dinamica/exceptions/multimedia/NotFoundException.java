package ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia;

public class NotFoundException extends RuntimeException {

  public NotFoundException(String mensaje) {
    super(mensaje);
  }

  public NotFoundException(String entidad, String id) {
    super(entidad + "con id " + id + " no encontrado ");
  }
  public NotFoundException(Class<?> entidad, String id) {
    super(entidad.getSimpleName() + " con id " + id + " no encontrado ");
  }

}
