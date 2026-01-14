package ar.edu.frba.ddsi.servicio_agregador.services.impl;

import ar.edu.frba.ddsi.servicio_agregador.exceptions.DuplicateException;
import ar.edu.frba.ddsi.servicio_agregador.exceptions.NotFoundException;
import ar.edu.frba.ddsi.servicio_agregador.exceptions.ValidationException;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.ColeccionInputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.HechoFilterDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.mapper.ManualColeccionMapper;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.mapper.ManualHechoMapper;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.CategoriaOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.ColeccionOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.HechoOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.ProvinciaOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.ubiApiGeoRef.UbicacionProvinciaDto;
import ar.edu.frba.ddsi.servicio_agregador.models.paginacion.PageOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Coleccion;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.Hecho;
import ar.edu.frba.ddsi.servicio_agregador.models.paginacion.PageMapper;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.fuentes.OrigenFuente;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.algoritmos.TipoAlgoritmoDeConsenso;
import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.ICriterioPertenencia;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.IColeccionesRepository;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.IFuentesRepository;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.IHechosRepository;
import ar.edu.frba.ddsi.servicio_agregador.models.repositories.specifications.HechoSpecificationBuilder;
import ar.edu.frba.ddsi.servicio_agregador.services.IColeccionService;
import ar.edu.frba.ddsi.servicio_agregador.services.ICriteriosPertenenciaService;
import ar.edu.frba.ddsi.servicio_agregador.services.IHechosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ColeccionService implements IColeccionService {
  private ICriteriosPertenenciaService criteriosPertenciaService;
  private IHechosRepository hechosRepository;
  private IHechosService hechosService;
  private IFuentesRepository fuentesRepository;
  private IColeccionesRepository coleccionesRepository;
  private ManualColeccionMapper coleccionMapper;
  private ManualHechoMapper hechoMapper;
  private PageMapper pageMapper;
  @Autowired
  private HechoSpecificationBuilder hechoSpecificationBuilder;

  public ColeccionService(ICriteriosPertenenciaService criteriosPertenciaService, IHechosRepository hechosRepository, IHechosService hechosService, IFuentesRepository fuentesRepository, IColeccionesRepository coleccionesRepository, @Value("${base-url}") String baseUrl) {
    this.criteriosPertenciaService = criteriosPertenciaService;
    this.hechosRepository = hechosRepository;
    this.hechosService = hechosService;
    this.fuentesRepository = fuentesRepository;
    this.coleccionesRepository = coleccionesRepository;
    this.coleccionMapper = new ManualColeccionMapper();
    this.hechoMapper = new ManualHechoMapper();
    this.pageMapper = new PageMapper(baseUrl + "/agregador/colecciones");
  }

  @Override
  public List<ColeccionOutputDTO> buscarTodas() {
    return this.coleccionesRepository
        .findAll()
        .stream()
        .map(coleccionMapper::mapToDTO)
        .toList();
  }

  @Override
  public PageOutputDTO<ColeccionOutputDTO> buscarPaginadoPersonalizado(Pageable pageable) {
    Page<Coleccion> page = this.coleccionesRepository.findAll(pageable);
    return this.pageMapper.toPageOutputDTO(page.map(coleccionMapper::mapToDTO));
    /*return this.coleccionesRepository.findAll(pageable)
        .map(ColeccionMapper.INSTANCE::coleccionToColeccionOutputDTO);*/
  }

  @Override
  public Page<ColeccionOutputDTO> buscarPaginado(Pageable pageable) {
    return this.coleccionesRepository.findAll(pageable)
        .map(coleccionMapper::mapToDTO);
  }

  @Override
  public ColeccionOutputDTO buscarPorId(Long id) {
    Coleccion coleccion = this.coleccionesRepository.findById(id).orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));
    return coleccionMapper.mapToDTO(coleccion);
  }

  // TODO -- cambiar el input para que lleguen los ids de lls criterios O crearlos con el service desde aca
  @Override
  public ColeccionOutputDTO crearColeccion(ColeccionInputDTO coleccionInputDTO) {
    // validar que el usuario que cree una coleccion posea los permisos para hacerlo. solo el administrador puede crear colecciones
    /*Permiso crearColeccion = new Permiso();
    if (!coleccionInputDTO.getCreador().getRol().tenesPermiso(crearColeccion)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"El usuario " + coleccionInputDTO.getCreador().getNombre() + " " + coleccionInputDTO.getCreador().getApellido() + " no tiene permiso de crear el coleccion");
    }*/

    // Validación de datos de entrada
    if (coleccionInputDTO.getTitulo() == null || coleccionInputDTO.getTitulo().isEmpty()) {
      throw new ValidationException( "El título de la colección no puede estar vacío");
    }

    if(this.coleccionesRepository.existsByTitulo(coleccionInputDTO.getTitulo())) {
      throw new DuplicateException("Coleccion", "titulo", coleccionInputDTO.getTitulo());
    }


    // Creamos la coleccion
    Coleccion coleccion = new Coleccion(coleccionInputDTO.getTitulo(), coleccionInputDTO.getDescripcion());


    // Traemos las fuentes seleccionadas
    List<OrigenFuente> fuentesAsociadas = coleccionInputDTO.getFuentesAsociadas().stream()
        .map(f ->
            this.fuentesRepository.findById(f)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Fuente no encontrada con ID: " + f)))
        .toList();


    // Traemos los hechos
    List<Hecho> hechos = fuentesAsociadas.stream()
        .flatMap(f -> this.hechosRepository.findHechosByFuente(f).stream()).toList();

    coleccion.agregarHechos(hechos);

    // Agregamos los criterios
    List<ICriterioPertenencia> criterios = null;
    if (coleccionInputDTO.getCriterios() != null) {
      criterios = coleccionInputDTO.getCriterios()
          .stream()
          .map(this.criteriosPertenciaService::crearCriterio)
          .toList();

      criterios.forEach(coleccion::agregarCriterioDePertenencia); // se aplican los criterios al agregarlos
    }

    // Asociamos las fuentes a la coleccion
    coleccion.asociarFuentes(fuentesAsociadas);


    // agregamos el algoritmo de consenso
    coleccion.setAlgoritmo(coleccionInputDTO.getAlgoritmoDeConsenso());

    // Guardamos la coleccion en el repo
    this.coleccionesRepository.save(coleccion);

    return coleccionMapper.mapToDTO(coleccion);
  }

  @Override
  public void addCriterioDePertenencia(Long idColeccion, ICriterioPertenencia criterio) {
    // Busco la coleccion
    Coleccion coleccion = this.coleccionesRepository.findById(idColeccion)
        .orElseThrow(() -> new RuntimeException("Coleccion no encontrada: " + idColeccion));

    // Aplico criterio para que quede solo con los hechos que cumplen
    coleccion.agregarCriterioDePertenencia(criterio);

    // Guardo en el repositorio
    this.coleccionesRepository.save(coleccion);
  }


  @Override
  public void refrescarColecciones() {
    this.coleccionesRepository.findAll().forEach(this::actualizarHechosColeccion);
  }

  @Override
  public ColeccionOutputDTO update(Long id, ColeccionInputDTO input) { // TODO
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Coleccion no encontrada: " + id));

    coleccion.setTitulo(input.getTitulo());
    coleccion.setDescripcion(input.getDescripcion());

    List<OrigenFuente> fuentesActualizadas = new ArrayList<>(this.fuentesRepository.findAllById(input.getFuentesAsociadas()));
    coleccion.setFuentes(fuentesActualizadas);

    List<ICriterioPertenencia> criteriosActualizados = new ArrayList<>(); // Inicializar vacía por defecto

    if (input.getCriterios() != null) {
      criteriosActualizados = input.getCriterios()
          .stream()
          .map(this.criteriosPertenciaService::crearCriterio)
          .collect(Collectors.toList());
    }

    coleccion.setCriterios(criteriosActualizados);
    coleccion.setCriterios(criteriosActualizados);

    coleccion.modificarAlgoritmoDeConsenso(input.getAlgoritmoDeConsenso());

    this.actualizarHechosColeccion(coleccion);
    this.coleccionesRepository.save(coleccion);

    return coleccionMapper.mapToDTO(coleccion);
  }

  @Override
  public ColeccionOutputDTO agregarFuente(Long id, Long idFuente) {
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));

    OrigenFuente origenFuente = fuentesRepository.findById(idFuente)
        .orElseThrow(() -> new NotFoundException("Fuente", id.toString()));

    coleccion.asociarFuente(origenFuente);
    this.actualizarHechosColeccion(coleccion);

    return coleccionMapper.mapToDTO(coleccion);
  }

  // TODO revisar si esta bien o se puede mejorar
  @Override
  public void deleteColeccion(Long id) {
    if(!this.coleccionesRepository.existsById(id)) {
      throw new NotFoundException("Coleccion", id.toString());
    }
    this.coleccionesRepository.deleteById(id);
    log.info("Coleccion con id {} eliminada correctamente", id);
  }

  private void actualizarHechosColeccion(Coleccion c) {
    List<Hecho> hechosNuevos = hechosService.getHechosByFuentes(c.getFuentes());
    c.setHechos(new ArrayList<>(hechosNuevos));
    c.aplicarCriteriosDePertenencia();
  }

  @Override
  public void updateAlgoritmoDeConsenso(Long id, TipoAlgoritmoDeConsenso tipoalgoritmo) {
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));

    coleccion.modificarAlgoritmoDeConsenso(tipoalgoritmo);
  }

  @Override
  public void desasociarFuente(Long id, Long idFuente) {
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));

    OrigenFuente origenFuente = fuentesRepository.findById(idFuente)
        .orElseThrow(() -> new NotFoundException("Fuente", id.toString()));

    coleccion.desAsociarFuente(origenFuente);

    this.actualizarHechosColeccion(coleccion);
  }

  @Override
  public List<ColeccionOutputDTO> obtenerColeccionesDestacadas() {
    // TODO definir qué hace que una colección sea destacada
    return this.coleccionesRepository.findTop5ByOrderByIdDesc()
        .stream()
        .map(coleccionMapper::mapToDTO)
        .toList();
  }


  @Override
  public Page<HechoOutputDTO> obtenerHechosFiltradosPaginados(HechoFilterDTO filtro, Pageable pageable) {

    Coleccion coleccion = coleccionesRepository.findById(filtro.getColeccionId())
        .orElseThrow(() -> new NotFoundException("Coleccion", filtro.getColeccionId().toString()));;

    filtro.setAlgoritmoConsenso(coleccion.getAlgoritmo());

    // Delegar la construcción de la Specification
    Specification<Hecho> spec = hechoSpecificationBuilder.build(filtro);

    // Ejecutar la consulta paginada
    Page<Hecho> hechosPage = hechosRepository.findAll(spec, pageable);

    // 5. Mapear el resultado y devolver
    return hechosPage.map(this.hechoMapper::map);
  }

  @Override
  public List<ProvinciaOutputDTO> obtenerProvinciasDeColeccion(Long id) {
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));

    return this.coleccionesRepository.findProvinciasByIdColeccion(id).stream().map(ProvinciaOutputDTO::new).toList();
  }

  @Override
  public List<CategoriaOutputDTO> obtenerCategoriasDeColeccion(Long id) {
    Coleccion coleccion = this.coleccionesRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Coleccion", id.toString()));

    return this.coleccionesRepository.findCategoriasByIdColeccion(id).stream().map(c -> new CategoriaOutputDTO(c.getId(), c.getNombre())).toList();
  }


//  @Override
//  public List<HechoOutputDTO> obtenerHechos(Long id, boolean curado) {
//    Coleccion coleccion = this.coleccionesRepository.findById(id)
//        .orElseThrow(() ->  new ResponseStatusException(HttpStatus.NOT_FOUND, "Coleccion no encontrada con ID: " + id));
//
//    return coleccion.getHechos(curado).stream().map(ManualHechoMapper::mapHechoToHechoOutputDTO).collect(Collectors.toList());
//  }
}
