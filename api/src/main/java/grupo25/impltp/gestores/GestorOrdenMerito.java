package grupo25.impltp.gestores;

import grupo25.impltp.dao.EvaluacionDAO;
import grupo25.impltp.dao.PuestoCompetenciaDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.CandidatoMeritoDTO;
import grupo25.impltp.dto.EvaluacionResumenDTO;
import grupo25.impltp.dto.GrupoEstadoDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.dto.ReporteOrdenMeritoDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.entidades.ResultadoCompetencia;
import grupo25.impltp.entidades.TipoEstado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * CU028 – Emitir orden de mérito. Sin estado: cada llamada recibe todo lo que necesita, de modo que
 * dos consultores pueden emitir reportes a la vez.
 */
@Service
public class GestorOrdenMerito {

    private final PuestoDAO puestoDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final PuestoCompetenciaDAO puestoCompetenciaDAO;

    public GestorOrdenMerito(PuestoDAO puestoDAO, EvaluacionDAO evaluacionDAO,
                             PuestoCompetenciaDAO puestoCompetenciaDAO) {
        this.puestoDAO = puestoDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.puestoCompetenciaDAO = puestoCompetenciaDAO;
    }

    /**
     * Pasos 3-4: puestos que coinciden con los criterios (contiene, sin distinguir mayúsculas), con la
     * cantidad de candidatos y de evaluaciones completas (todos sus cuestionarios en COMPLETO).
     *
     * @throws IllegalArgumentException si no se informó ningún criterio
     */
    @Transactional(readOnly = true)
    public List<PuestoDTO> buscarPuestos(String codigo, String nombre, String empresa) {
        String cod = normalizar(codigo);
        String nom = normalizar(nombre);
        String emp = normalizar(empresa);
        if (cod == null && nom == null && emp == null) {
            throw new IllegalArgumentException("Debe completarse al menos un criterio de búsqueda");
        }

        List<PuestoDTO> resultado = new ArrayList<>();
        for (Puesto p : puestoDAO.buscarPorCriterio(cod, nom, emp)) {
            int candidatos = 0;
            int completas = 0;
            for (Evaluacion ev : evaluacionDAO.findByPuestoId(p.getId())) {
                List<Cuestionario> cuestionarios = ev.getCuestionarios();
                candidatos += cuestionarios.size();
                if (esCompleta(cuestionarios)) {
                    completas++;
                }
            }
            PuestoDTO dto = puestoADto(p);
            dto.setCantidadCandidatos(candidatos);
            dto.setEvaluacionesCompletas(completas);
            resultado.add(dto);
        }
        return resultado;
    }

    /**
     * Paso 6: evaluaciones del puesto para elegir.
     *
     * @throws IllegalArgumentException si el puesto no existe
     * @throws IllegalStateException    (6.A) si el puesto no posee evaluaciones
     */
    @Transactional(readOnly = true)
    public List<EvaluacionResumenDTO> listarEvaluaciones(Long idPuesto) {
        puestoVigente(idPuesto);
        List<Evaluacion> evaluaciones = evaluacionesDelPuesto(idPuesto);
        return evaluaciones.stream().map(this::resumen).toList();
    }

    /**
     * Paso 7: emite el orden de mérito.
     *
     * @param idsEvaluaciones evaluaciones elegidas; {@code null} o vacío = TODAS las del puesto
     * @throws IllegalArgumentException si el puesto no existe o alguna evaluación no es del puesto
     * @throws IllegalStateException    (6.A) si el puesto no posee evaluaciones
     */
    @Transactional(readOnly = true)
    public ReporteOrdenMeritoDTO emitir(Long idPuesto, List<Long> idsEvaluaciones) {
        Puesto puesto = puestoVigente(idPuesto);
        List<Evaluacion> delPuesto = evaluacionesDelPuesto(idPuesto);

        List<Evaluacion> elegidas;
        if (idsEvaluaciones == null || idsEvaluaciones.isEmpty()) {
            elegidas = delPuesto;
        } else {
            Set<Long> pedidas = new LinkedHashSet<>(idsEvaluaciones);
            elegidas = delPuesto.stream().filter(ev -> pedidas.contains(ev.getId())).toList();
            if (elegidas.size() != pedidas.size()) {
                throw new IllegalArgumentException("Alguna de las evaluaciones indicadas no pertenece al puesto.");
            }
        }

        List<PuestoCompetencia> requisitos = puestoCompetenciaDAO.findByPuestoId(idPuesto);

        List<CandidatoMeritoDTO> aprobados = new ArrayList<>();
        List<CandidatoMeritoDTO> noAlcanzaron = new ArrayList<>();
        Map<TipoEstado, List<CandidatoMeritoDTO>> resto = new EnumMap<>(TipoEstado.class);

        for (Evaluacion ev : elegidas) {
            for (Cuestionario q : ev.getCuestionarios()) {
                if (q.getEstado() == TipoEstado.COMPLETO) {
                    List<String> faltantes = competenciasNoAlcanzadas(q, requisitos);
                    CandidatoMeritoDTO dto = aDto(q, faltantes);
                    (faltantes.isEmpty() ? aprobados : noAlcanzaron).add(dto);
                } else {
                    TipoEstado estado = q.getEstado() != null ? q.getEstado() : TipoEstado.ACTIVO;
                    resto.computeIfAbsent(estado, e -> new ArrayList<>()).add(aDto(q, List.of()));
                }
            }
        }

        Comparator<CandidatoMeritoDTO> porNombre = Comparator
                .comparing(CandidatoMeritoDTO::apellido, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(CandidatoMeritoDTO::nombre, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        Comparator<CandidatoMeritoDTO> porPuntaje = Comparator
                .comparing(CandidatoMeritoDTO::puntajeObtenido, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(porNombre);

        aprobados.sort(porPuntaje);
        noAlcanzaron.sort(porPuntaje);

        List<GrupoEstadoDTO> grupos = new ArrayList<>();
        resto.forEach((estado, lista) -> {
            lista.sort(porNombre);
            grupos.add(new GrupoEstadoDTO(estado.name(), lista));
        });

        return new ReporteOrdenMeritoDTO(
                puestoADto(puesto),
                elegidas.stream().map(Evaluacion::getId).toList(),
                Instant.now(),
                aprobados,
                noAlcanzaron,
                grupos);
    }

    /**
     * Competencias del puesto cuyo resultado no alcanza la ponderación mínima requerida. Si el
     * cuestionario no tiene resultado para una competencia exigida, tampoco la alcanzó.
     */
    private List<String> competenciasNoAlcanzadas(Cuestionario q, List<PuestoCompetencia> requisitos) {
        List<String> faltantes = new ArrayList<>();
        for (PuestoCompetencia req : requisitos) {
            if (req.getCompetencia() == null) {
                continue;
            }
            double minimo = req.getPonderacionRequerida() != null ? req.getPonderacionRequerida() : 0.0;
            Double obtenido = q.getResultadosCompetencia().stream()
                    .filter(r -> r.getCompetencia() != null
                            && Objects.equals(r.getCompetencia().getId(), req.getCompetencia().getId()))
                    .map(ResultadoCompetencia::getPuntajeObtenido)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);
            if (obtenido == null || obtenido < minimo) {
                faltantes.add(req.getCompetencia().getNombre());
            }
        }
        return faltantes;
    }

    private CandidatoMeritoDTO aDto(Cuestionario q, List<String> faltantes) {
        Candidato c = q.getCandidato();
        boolean completo = q.getEstado() == TipoEstado.COMPLETO;
        return new CandidatoMeritoDTO(
                c != null ? c.getTipoDocumento() : null,
                c != null ? c.getNroDocumento() : null,
                c != null ? c.getApellido() : null,
                c != null ? c.getNombre() : null,
                completo ? q.getPuntajeObtenido() : null,   // observación (1): solo si está completo
                q.getEstado() != null ? q.getEstado().name() : null,
                instante(q.getFechaInicio()),
                instante(q.getFechaFin()),
                instante(q.getFechaCambioEstado()),
                q.getCantidadAccesos(),
                faltantes);
    }

    private EvaluacionResumenDTO resumen(Evaluacion ev) {
        List<Cuestionario> cuestionarios = ev.getCuestionarios();
        int completos = (int) cuestionarios.stream().filter(q -> q.getEstado() == TipoEstado.COMPLETO).count();
        return new EvaluacionResumenDTO(ev.getId(), instante(ev.getFechaCreacion()),
                cuestionarios.size(), completos, esCompleta(cuestionarios));
    }

    private static boolean esCompleta(List<Cuestionario> cuestionarios) {
        return !cuestionarios.isEmpty()
                && cuestionarios.stream().allMatch(q -> q.getEstado() == TipoEstado.COMPLETO);
    }

    private Puesto puestoVigente(Long idPuesto) {
        return puestoDAO.findById(idPuesto)
                .filter(p -> !Boolean.TRUE.equals(p.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException("El puesto seleccionado no existe."));
    }

    private List<Evaluacion> evaluacionesDelPuesto(Long idPuesto) {
        List<Evaluacion> evaluaciones = evaluacionDAO.findByPuestoId(idPuesto);
        if (evaluaciones.isEmpty()) {
            throw new IllegalStateException("El puesto seleccionado no posee evaluaciones");
        }
        return evaluaciones;
    }

    private static PuestoDTO puestoADto(Puesto p) {
        PuestoDTO dto = new PuestoDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());
        dto.setNombrePuesto(p.getNombrePuesto());
        dto.setEmpresa(p.getEmpresa() != null ? p.getEmpresa().getRazonSocial() : "");
        return dto;
    }

    private static Instant instante(Date fecha) {
        return fecha == null ? null : fecha.toInstant();
    }

    private static String normalizar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
