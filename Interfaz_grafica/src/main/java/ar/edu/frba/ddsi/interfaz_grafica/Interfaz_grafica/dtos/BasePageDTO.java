package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class BasePageDTO {
  private Boolean last;
  private Integer totalElements;
  private Integer totalPages;
  private Boolean first;
  private Integer size;
  private Integer number;
  private Integer numberOfElements;
  private Boolean empty;
  private String path;

  public List<Integer> getVisiblePages() {
    List<Integer> pages = new ArrayList<>();
    if (totalPages == null || totalPages == 0) return pages;

    int currentPage = (number == null) ? 0 : number;

    // Rango de visualización (ajustable)
    int range = 5;

    int start = Math.max(0, currentPage - range);
    int end = Math.min(totalPages - 1, currentPage + range);

    for (int i = start; i <= end; i++) {
      pages.add(i);
    }
    return pages;
  }

  // Helpers para Thymeleaf
  public boolean hasPrevious() { return !first; }
  public boolean hasNext() { return !last; }
}
