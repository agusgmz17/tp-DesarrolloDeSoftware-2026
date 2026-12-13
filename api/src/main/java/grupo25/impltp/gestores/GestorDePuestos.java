package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dao.EmpresaDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.PuestoCompetenciaDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Empresa;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lógica de negocio para la gestión de puestos o funciones (CU009 – Dar de alta puesto).
 */
@Service
public class GestorDePuestos {

    private final PuestoDAO puestoDAO;
    private final EmpresaDAO empresaDAO;
    private final CompetenciaDAO competenciaDAO;

    public GestorDePuestos(PuestoDAO puestoDAO, EmpresaDAO empresaDAO, CompetenciaDAO competenciaDAO) {
        this.puestoDAO = puestoDAO;
        this.empresaDAO = empresaDAO;
        this.competenciaDAO = competenciaDAO;
    }

    /**
     * Lista todos los puestos activos del sistema.
     *
     * @return lista de puestos activos con sus competencias asociadas
     */
    @Transactional(readOnly = true)
    public List<PuestoDTO> listarPuestos() {
        return puestoDAO.findByEliminadoFalse().stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU009: valida los campos obligatorios, las competencias (sin repetir y ponderación entre 0 y 10),
     * normaliza textos a mayúsculas, verifica unicidad de código y nombre, y registra el puesto.
     *
     * @param dto datos del puesto y sus características (competencias y ponderaciones)
     * @return puesto creado con su id asignado
     * @throws ValidacionException          (HTTP 400) si faltan datos, hay competencias repetidas o ponderaciones inválidas
     * @throws RecursoNoEncontradoException (HTTP 404) si alguna competencia no existe o está eliminada
     * @throws IllegalStateException        (HTTP 409) si el código y/o nombre del puesto ya existen
     */
    @Transactional
    public PuestoDTO darAltaPuesto(PuestoDTO dto) {
        List<String> errores = new ArrayList<>();

        String codigo = normalizar(dto != null ? dto.getCodigo() : null);
        String nombrePuesto = normalizar(dto != null ? dto.getNombrePuesto() : null);
        String descripcion = normalizar(dto != null ? dto.getDescripcion() : null);
        String nombreEmpresa = normalizar(dto != null ? dto.getEmpresa() : null);
        List<PuestoCompetenciaDTO> competenciasDTO = dto != null ? dto.getCompetencias() : null;

        if (codigo.isEmpty()) {
            errores.add("Debe ingresar el código del puesto.");
        }
        if (nombrePuesto.isEmpty()) {
            errores.add("Debe ingresar el nombre del puesto.");
        }
        if (descripcion.isEmpty()) {
            errores.add("Debe ingresar la descripción del puesto.");
        }
        if (nombreEmpresa.isEmpty()) {
            errores.add("Debe ingresar el nombre de la empresa.");
        }

        if (competenciasDTO == null || competenciasDTO.isEmpty()) {
            errores.add("Debe agregar al menos una competencia al puesto.");
        } else {
            Set<Long> idsVistos = new HashSet<>();
            boolean hayCompetenciaSinSeleccionar = false;
            boolean hayRepetidas = false;
            boolean hayPonderacionInvalida = false;

            for (PuestoCompetenciaDTO item : competenciasDTO) {
                if (item == null || item.getIdCompetencia() == null) {
                    hayCompetenciaSinSeleccionar = true;
                } else if (!idsVistos.add(item.getIdCompetencia())) {
                    hayRepetidas = true;
                }

                Double pond = item != null ? item.getPonderacionRequerida() : null;
                if (pond == null || pond < 0.0 || pond > 10.0) {
                    hayPonderacionInvalida = true;
                }
            }

            if (hayCompetenciaSinSeleccionar) {
                errores.add("Debe seleccionar una competencia en cada fila de la grilla.");
            }
            if (hayRepetidas) {
                errores.add("Cada competencia puede figurar una sola vez en el puesto.");
            }
            if (hayPonderacionInvalida) {
                errores.add("Las ponderaciones deben ser valores entre 0 y 10.");
            }
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException("Debe completar todos los campos obligatorios.", errores);
        }

        boolean codigoExiste = puestoDAO.existsByCodigoIgnoreCaseAndEliminadoFalse(codigo);
        boolean nombreExiste = puestoDAO.existsByNombrePuestoIgnoreCaseAndEliminadoFalse(nombrePuesto);

        if (codigoExiste && nombreExiste) {
            throw new IllegalStateException("Ya existe un puesto con el código y el nombre ingresados.");
        }
        if (codigoExiste) {
            throw new IllegalStateException("Ya existe un puesto con el código ingresado.");
        }
        if (nombreExiste) {
            throw new IllegalStateException("Ya existe un puesto con el nombre ingresado.");
        }

        List<Competencia> competenciasEntidad = new ArrayList<>();
        for (PuestoCompetenciaDTO item : competenciasDTO) {
            Competencia competencia = competenciaDAO.findById(item.getIdCompetencia())
                    .filter(c -> !Boolean.TRUE.equals(c.getEliminado()))
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Una de las competencias seleccionadas no existe o fue eliminada."));
            competenciasEntidad.add(competencia);
        }

        Empresa empresa = empresaDAO.findByRazonSocialIgnoreCase(nombreEmpresa)
                .orElseGet(() -> {
                    Empresa nueva = new Empresa();
                    nueva.setRazonSocial(nombreEmpresa);
                    return empresaDAO.save(nueva);
                });

        Puesto puesto = new Puesto();
        puesto.setCodigo(codigo);
        puesto.setNombrePuesto(nombrePuesto);
        puesto.setDescripcion(descripcion);
        puesto.setEmpresa(empresa);
        puesto.setEliminado(false);

        List<PuestoCompetencia> relaciones = new ArrayList<>();
        for (int i = 0; i < competenciasDTO.size(); i++) {
            PuestoCompetencia pc = new PuestoCompetencia();
            pc.setPuesto(puesto);
            pc.setCompetencia(competenciasEntidad.get(i));
            pc.setPonderacionRequerida(competenciasDTO.get(i).getPonderacionRequerida());
            relaciones.add(pc);
        }
        puesto.setPuestoCompetencias(relaciones);

        Puesto guardado = puestoDAO.save(puesto);
        return aDTO(guardado);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    private PuestoDTO aDTO(Puesto p) {
        PuestoDTO dto = new PuestoDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());
        dto.setNombrePuesto(p.getNombrePuesto());
        dto.setDescripcion(p.getDescripcion());
        if (p.getEmpresa() != null) {
            dto.setEmpresa(p.getEmpresa().getRazonSocial());
        }
        if (p.getPuestoCompetencias() != null) {
            List<PuestoCompetenciaDTO> lista = p.getPuestoCompetencias().stream().map(pc -> {
                PuestoCompetenciaDTO pcDto = new PuestoCompetenciaDTO();
                if (pc.getCompetencia() != null) {
                    pcDto.setIdCompetencia(pc.getCompetencia().getId());
                    pcDto.setNombreCompetencia(pc.getCompetencia().getNombre());
                }
                pcDto.setPonderacionRequerida(pc.getPonderacionRequerida());
                return pcDto;
            }).toList();
            dto.setCompetencias(lista);
        }
        return dto;
    }
}