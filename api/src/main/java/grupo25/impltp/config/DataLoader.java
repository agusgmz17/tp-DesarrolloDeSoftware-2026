package grupo25.impltp.config;

import grupo25.impltp.dao.*;
import grupo25.impltp.entidades.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final EmpresaDAO empresaDAO;
    private final CompetenciaDAO competenciaDAO;
    private final FactorDAO factorDAO;
    private final OpcionDeRespuestaDAO opcionDeRespuestaDAO;
    private final PreguntasDAO preguntasDAO;
    private final ItemsRespuestaDAO itemsRespuestaDAO;
    private final PuestoDAO puestoDAO;
    private final PuestoCompetenciaDAO puestoCompetenciaDAO;
    private final CandidatosDAO candidatosDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final ResultadoCompetenciaDAO resultadoCompetenciaDAO;
    private final RespuestaCuestionarioDAO respuestaCuestionarioDAO;
    private final UsuarioDAO usuarioDAO;

    public DataLoader(EmpresaDAO empresaDAO,
                      CompetenciaDAO competenciaDAO,
                      FactorDAO factorDAO,
                      OpcionDeRespuestaDAO opcionDeRespuestaDAO,
                      PreguntasDAO preguntasDAO,
                      ItemsRespuestaDAO itemsRespuestaDAO,
                      PuestoDAO puestoDAO,
                      PuestoCompetenciaDAO puestoCompetenciaDAO,
                      CandidatosDAO candidatosDAO,
                      EvaluacionDAO evaluacionDAO,
                      CuestionarioDAO cuestionarioDAO,
                      ResultadoCompetenciaDAO resultadoCompetenciaDAO,
                      RespuestaCuestionarioDAO respuestaCuestionarioDAO,
                      UsuarioDAO usuarioDAO) {
        this.empresaDAO = empresaDAO;
        this.competenciaDAO = competenciaDAO;
        this.factorDAO = factorDAO;
        this.opcionDeRespuestaDAO = opcionDeRespuestaDAO;
        this.preguntasDAO = preguntasDAO;
        this.itemsRespuestaDAO = itemsRespuestaDAO;
        this.puestoDAO = puestoDAO;
        this.puestoCompetenciaDAO = puestoCompetenciaDAO;
        this.candidatosDAO = candidatosDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.resultadoCompetenciaDAO = resultadoCompetenciaDAO;
        this.respuestaCuestionarioDAO = respuestaCuestionarioDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Asegura que exista el usuario consultor de ejemplo incluso si la BD ya tenía datos
        if (!usuarioDAO.existsById("CONSULTOR")) {
            Usuario u = new Usuario();
            u.setNombreUsuario("CONSULTOR");
            usuarioDAO.save(u);
            System.out.println(">>> DataLoader: usuario 'CONSULTOR' creado.");
        }

        // Si ya hay datos cargados, no vuelve a insertar nada
        if (empresaDAO.count() > 0) {
            System.out.println(">>> DataLoader: la base ya contiene datos. Se omite la carga inicial.");
            return;
        }

        System.out.println(">>> DataLoader: cargando set ampliado de datos de prueba...");

        // ==========================================
        // 1. EMPRESAS
        // ==========================================
        Empresa techSolutions = crearEmpresa("TechSolutions S.A.", "30-71234567-8");
        Empresa dataTech = crearEmpresa("DataTechArgentina", "30-71987654-3");
        Empresa innovaTech = crearEmpresa("Innova Tech Group", "30-70555444-1");
        Empresa softtek = crearEmpresa("Softtek", "30-70998877-2");
        Empresa globalCloud = crearEmpresa("GlobalCloud Labs", "30-71665544-9");

        // ==========================================
        // 2. COMPETENCIAS
        // ==========================================
        Competencia compGestion = crearCompetencia("COMP01", "Gestión de Proyectos", "Planificación y control de proyectos", TipoCompetencia.TECNICA);
        Competencia compEquipo = crearCompetencia("COMP02", "Trabajo en Equipo", "Colaboración efectiva en grupos multidisciplinarios", TipoCompetencia.ACTITUDINAL);
        Competencia compLiderazgo = crearCompetencia("COMP03", "Liderazgo", "Capacidad de guiar y motivar equipos", TipoCompetencia.ACTITUDINAL);
        Competencia compCalidad = crearCompetencia("COMP04", "Calidad y Testing", "Aseguramiento de calidad y pruebas de software", TipoCompetencia.TECNICA);
        // Competencia SIN factores (sirve para probar FA 9.A del CU025: "Competencias no evaluables")
        Competencia compCloud = crearCompetencia("COMP05", "Arquitectura Cloud", "Diseño de soluciones distribuidas en la nube", TipoCompetencia.TECNICA);

        // ==========================================
        // 3. FACTORES
        // ==========================================
        Factor facTiempo = crearFactor("FAC01", "Gestión del tiempo", "Estimación y control de cronogramas", 1, compGestion);
        Factor facAlcance = crearFactor("FAC02", "Gestión del alcance", "Definición de requerimientos y entregables", 2, compGestion);
        Factor facComunicacion = crearFactor("FAC03", "Comunicación", "Claridad al transmitir ideas en equipo", 1, compEquipo);
        Factor facColaboracion = crearFactor("FAC04", "Colaboración", "Apoyo mutuo e integración en el equipo", 2, compEquipo);
        Factor facDecision = crearFactor("FAC05", "Toma de decisiones", "Resolución de conflictos bajo presión", 1, compLiderazgo);
        Factor facPruebas = crearFactor("FAC06", "Pruebas y Automatización", "Diseño de casos de prueba y detección de defectos", 1, compCalidad);

        // ==========================================
        // 4 y 5. PREGUNTAS CON OPCIONES REALES
        // (3 preguntas en varios factores para evidenciar el sorteo al azar en CU026)
        // ==========================================

        // --- Factor: Gestión del tiempo (3 preguntas activas) ---
        crearPreguntaConOpciones(
                "Actividad Fin-Comienzo",
                "¿Qué implica una dependencia Fin-Comienzo en un cronograma?",
                facTiempo, false,
                "La tarea sucesora solo inicia cuando finaliza la predecesora", 10.0,
                "Ambas tareas deben finalizar exactamente en la misma fecha", 0.0,
                "La sucesora puede iniciar antes de terminar la predecesora", 5.0
        );
        crearPreguntaConOpciones(
                "Cálculo Valor Ganado",
                "¿Cómo se interpreta un índice de desempeño del cronograma (SPI) menor a 1?",
                facTiempo, false,
                "El proyecto está adelantado respecto al plan original", 0.0,
                "El proyecto presenta retraso respecto al cronograma planificado", 10.0,
                "El proyecto está en fecha pero con sobrecosto presupuestario", 5.0
        );
        crearPreguntaConOpciones(
                "Camino Crítico",
                "¿Qué caracteriza a las tareas que forman parte del camino crítico?",
                facTiempo, false,
                "Tienen holgura cero y cualquier atraso demora el proyecto", 10.0,
                "Pueden postergarse sin afectar la fecha final de entrega", 0.0,
                "Son únicamente las tareas asignadas al líder del equipo", 5.0
        );

        // --- Factor: Gestión del alcance (3 preguntas activas) ---
        crearPreguntaConOpciones(
                "Línea Base Requerimientos",
                "¿Cuándo corresponde actualizar la línea base del alcance?",
                facAlcance, false,
                "Solo cuando un cambio es aprobado por el control de cambios", 10.0,
                "Cada vez que un desarrollador detecta una mejora técnica", 0.0,
                "Cuando el cliente lo pide por correo sin validación formal", 5.0
        );
        crearPreguntaConOpciones(
                "Control de Cambios",
                "¿Qué paso es obligatorio ante una solicitud de cambio de alcance?",
                facAlcance, false,
                "Implementar el cambio de inmediato para no frenar al equipo", 0.0,
                "Avisar verbalmente al equipo durante la reunión diaria", 5.0,
                "Evaluar impacto en tiempo, costo y calidad antes de aprobar", 10.0
        );
        crearPreguntaConOpciones(
                "Estructura EDT",
                "¿Cuál es el objetivo principal de la Estructura de Desglose del Trabajo (EDT)?",
                facAlcance, false,
                "Listar únicamente los gastos de infraestructura del proyecto", 0.0,
                "Dividir los entregables en paquetes de trabajo manejables", 10.0,
                "Registrar las asistencias diarias de los integrantes", 5.0
        );

        // --- Factor: Comunicación (3 preguntas activas) ---
        crearPreguntaConOpciones(
                "Feedback en Equipo",
                "¿Cómo reaccionás cuando un compañero señala un error en tu código?",
                facComunicacion, false,
                "Analizo la observación, agradezco el aporte y corrijo el error", 10.0,
                "Lo corrijo en silencio y evito pedir revisiones a futuro", 5.0,
                "Defiendo mi solución sin revisar si el error existe", 0.0
        );
        crearPreguntaConOpciones(
                "Escucha Activa",
                "Ante un desacuerdo técnico en una reunión de equipo, ¿qué hacés primero?",
                facComunicacion, false,
                "Impongo mi postura basada en mi experiencia previa", 0.0,
                "Escucho los argumentos de la otra parte para evaluar opciones", 10.0,
                "Dejo que decida otro integrante para evitar la discusión", 5.0
        );
        crearPreguntaConOpciones(
                "Comunicación de Bloqueos",
                "Si llevás medio día trabado con un error crítico, ¿qué hacés?",
                facComunicacion, false,
                "Espero a la entrega final para no molestar al resto", 0.0,
                "Pido ayuda con contexto claro y pruebas ya realizadas", 10.0,
                "Menciono que está todo bien hasta resolverlo por mi cuenta", 5.0
        );

        // --- Factor: Colaboración (2 preguntas activas) ---
        crearPreguntaConOpciones(
                "Apoyo a Compañeros",
                "Terminaste tus tareas del sprint antes de tiempo y un par está atrasado. ¿Qué hacés?",
                facColaboracion, false,
                "Ofrezco ayuda para destrabar tareas y cumplir el objetivo grupal", 10.0,
                "Espero al próximo sprint porque mi parte ya está cumplida", 0.0,
                "Aviso al líder pero no me involucro con la tarea ajena", 5.0
        );
        crearPreguntaConOpciones(
                "Documentación Compartida",
                "¿Por qué es clave documentar decisiones técnicas en un proyecto grupal?",
                facColaboracion, false,
                "Solo sirve para cumplir con auditorías administrativas", 0.0,
                "Facilita el mantenimiento y la incorporación de nuevos miembros", 10.0,
                "Reemplaza por completo la necesidad de conversar en equipo", 5.0
        );

        // --- Factor: Toma de decisiones (3 preguntas activas) ---
        crearPreguntaConOpciones(
                "Priorización Crítica",
                "Si dos entregables vencen hoy y solo podés terminar uno, ¿cómo decidís?",
                facDecision, false,
                "Priorizo el de mayor impacto y comunico el desvío del otro", 10.0,
                "Avanzo un poco en ambos aunque ninguno quede terminado", 0.0,
                "Elijo el más rápido de resolver sin consultar prioridades", 5.0
        );
        crearPreguntaConOpciones(
                "Delegación",
                "¿Qué criterio usás para delegar una tarea urgente?",
                facDecision, false,
                "Asignarla a la primera persona libre sin dar contexto", 0.0,
                "Elegir a quien tenga las habilidades y dar objetivos claros", 10.0,
                "Hacerla yo mismo para evitar explicar los detalles", 5.0
        );
        crearPreguntaConOpciones(
                "Gestión de Conflictos",
                "Dos miembros de tu equipo discuten por la arquitectura a usar. ¿Cómo intervenís?",
                facDecision, false,
                "Facilito un análisis objetivo basado en requisitos y riesgos", 10.0,
                "Ignoro el conflicto para que lo resuelvan solos", 0.0,
                "Elijo al azar una propuesta para cerrar el tema rápido", 5.0
        );

        // --- Factor: Pruebas y Automatización (2 preguntas activas + 1 eliminada lógicamente) ---
        crearPreguntaConOpciones(
                "Pruebas de Regresión",
                "¿Cuál es el propósito principal de una prueba de regresión?",
                facPruebas, false,
                "Verificar que cambios recientes no rompieron funciones previas", 10.0,
                "Medir únicamente la velocidad de carga del servidor", 0.0,
                "Validar solo el diseño visual de la pantalla de inicio", 5.0
        );
        crearPreguntaConOpciones(
                "Reporte de Defectos",
                "¿Qué información es indispensable al reportar un bug?",
                facPruebas, false,
                "Solo el título del error sin capturas ni contexto", 0.0,
                "Pasos para reproducirlo, resultado esperado y resultado actual", 10.0,
                "Únicamente el nombre del programador que tocó el módulo", 5.0
        );
        // Pregunta dada de baja lógica (NO debe aparecer en CU020 ni sortearse en CU026)
        crearPreguntaConOpciones(
                "Pregunta Obsoleta QA",
                "¿Esta pregunta eliminada debería aparecer en las búsquedas?",
                facPruebas, true,
                "No debe mostrarse por estar eliminada lógicamente", 10.0,
                "Debe mostrarse siempre en resultados", 0.0,
                "Solo debe mostrarse en algunos casos", 5.0
        );

        // ==========================================
        // 6. PUESTOS Y SUS COMPETENCIAS REQUERIDAS
        // ==========================================

        // C001: 2 evaluaciones cargadas (ideal para probar CU028 individual vs TODAS)
        Puesto pAnalista = crearPuesto("C001", "Analista Programador Senior", "Desarrollo backend Java y gestión técnica", techSolutions);
        asociarCompetencia(pAnalista, compGestion, 8.0);
        asociarCompetencia(pAnalista, compEquipo, 7.0);
        asociarCompetencia(pAnalista, compLiderazgo, 6.0);

        // C002: 1 evaluación cargada con variedad de estados
        Puesto pQA = crearPuesto("C002", "Especialista en Testing QA", "Automatización y pruebas funcionales", dataTech);
        asociarCompetencia(pQA, compGestion, 6.0);
        asociarCompetencia(pQA, compEquipo, 7.0);
        asociarCompetencia(pQA, compCalidad, 7.5);

        // C003: Puesto corto (2 competencias) ideal para probar CU026 rápido
        Puesto pDevJr = crearPuesto("C003", "Desarrollador Jr", "Desarrollo de funcionalidades y soporte de testing", softtek);
        asociarCompetencia(pDevJr, compEquipo, 6.0);
        asociarCompetencia(pDevJr, compCalidad, 6.0);

        // C004: Tiene COMP05 sin factores -> sirve para probar FA 9.A del CU025
        Puesto pArquitecto = crearPuesto("C004", "Arquitecto Cloud", "Diseño de infraestructura y migración cloud", globalCloud);
        asociarCompetencia(pArquitecto, compGestion, 7.0);
        asociarCompetencia(pArquitecto, compCloud, 8.0);

        // C005: SIN evaluaciones -> sirve para probar FA 6.A del CU028
        Puesto pPM = crearPuesto("C005", "Líder de Proyecto (PM)", "Dirección de equipos de software", innovaTech);
        asociarCompetencia(pPM, compGestion, 8.0);
        asociarCompetencia(pPM, compLiderazgo, 8.0);

        // ==========================================
        // 7. CANDIDATOS (15 candidatos, varios tipos de doc)
        // ==========================================
        Candidato c1  = crearCandidato("001", "Lopez",     "Hector",    "DNI", "40321569", "hector.lopez@mail.com");
        Candidato c2  = crearCandidato("002", "Lopez",     "Denis",     "DNI", "38456123", "denis.lopez@mail.com");
        Candidato c3  = crearCandidato("003", "Garcia",    "Maria",     "DNI", "30592401", "maria.garcia@mail.com");
        Candidato c4  = crearCandidato("004", "Perez",     "Juana",     "DNI", "34124521", "juana.perez@mail.com");
        Candidato c5  = crearCandidato("005", "Lopez",     "Marcos",    "DNI", "18444555", "marcos.lopez@mail.com");
        Candidato c6  = crearCandidato("006", "Fernandez", "Lucas",     "DNI", "39112233", "lucas.fernandez@mail.com");
        Candidato c7  = crearCandidato("007", "Martinez",  "Sofia",     "DNI", "41887766", "sofia.martinez@mail.com");
        Candidato c8  = crearCandidato("008", "Gomez",     "Alfredo",   "DNI", "27345671", "alfredo.gomez@mail.com");
        Candidato c9  = crearCandidato("009", "Ruiz",      "Valentina", "DNI", "42556677", "valentina.ruiz@mail.com");
        Candidato c10 = crearCandidato("010", "Diaz",      "Mateo",     "LE",  "15223344", "mateo.diaz@mail.com");
        Candidato c11 = crearCandidato("011", "Torres",    "Camila",    "LC",  "22998877", "camila.torres@mail.com");
        Candidato c12 = crearCandidato("012", "Romero",    "Julian",    "PP",  "90112233", "julian.romero@mail.com");
        Candidato c13 = crearCandidato("013", "Silva",     "Martina",   "DNI", "43110022", "martina.silva@mail.com");
        Candidato c14 = crearCandidato("014", "Castro",    "Tomas",     "DNI", "44221133", "tomas.castro@mail.com");
        Candidato c15 = crearCandidato("015", "Mendez",    "Pedro",     "DNI", "35999888", "pedro.mendez@mail.com");

        // ==========================================
        // 8. EVALUACIONES Y CUESTIONARIOS (VARIEDAD COMPLETA DE ESTADOS)
        // ==========================================

        // --- EVALUACIÓN 1: C001 (Analista Programador Senior) ---
        Evaluacion eval1 = crearEvaluacion(pAnalista, haceHoras(72), "2026-11-24-10-00-Analista_Programador_Senior.xls");

        // c1: COMPLETO y APROBADO (supera 8, 7, 6) -> Puntaje 9.0
        Cuestionario q1 = crearCuestionario(eval1, c1, "RdigVeR1", TipoEstado.COMPLETO, 9.0, 1, haceHoras(72), haceHoras(70), haceHoras(69));
        crearResultado(q1, compGestion, 9.5);
        crearResultado(q1, compEquipo, 8.5);
        crearResultado(q1, compLiderazgo, 9.0);

        // c6: COMPLETO y APROBADO (supera 8, 7, 6) -> Puntaje 8.3 (para probar orden descendente en CU028)
        Cuestionario q6 = crearCuestionario(eval1, c6, "FerLuc88", TipoEstado.COMPLETO, 8.3, 2, haceHoras(72), haceHoras(65), haceHoras(63));
        crearResultado(q6, compGestion, 8.0);
        crearResultado(q6, compEquipo, 8.5);
        crearResultado(q6, compLiderazgo, 8.4);

        // c3: COMPLETO pero NO alcanza mínima en Gestión (6.0 < 8.0)
        Cuestionario q3 = crearCuestionario(eval1, c3, "AbCd1234", TipoEstado.COMPLETO, 7.2, 2, haceHoras(72), haceHoras(60), haceHoras(58));
        crearResultado(q3, compGestion, 6.0);
        crearResultado(q3, compEquipo, 8.0);
        crearResultado(q3, compLiderazgo, 7.5);

        // c8: INCOMPLETO (superó accesos / no finalizó)
        crearCuestionario(eval1, c8, "IncGom99", TipoEstado.INCOMPLETO, null, 5, haceHoras(72), haceHoras(50), null);

        // c4: EN_PROCESO (bloquea en CU025)
        // Ya contestó el bloque 1 (Gestión del tiempo); le queda el bloque 2 (Comunicación): sirve para probar "retomar".
        Cuestionario q4 = crearCuestionario(eval1, c4, "XyZ98765", TipoEstado.EN_PROCESO, null, 2, haceHoras(10), haceHoras(4), null);
        List<Pregunta> deTiempo = preguntasDelFactor(facTiempo);
        List<Pregunta> deComunicacion = preguntasDelFactor(facComunicacion);
        crearFilaDeBloque(q4, deTiempo.get(0), 1, true);
        crearFilaDeBloque(q4, deTiempo.get(1), 1, true);
        crearFilaDeBloque(q4, deComunicacion.get(0), 2, false);
        crearFilaDeBloque(q4, deComunicacion.get(1), 2, false);

        // c5: ACTIVO vigente (listo para CU026 o bloqueo en CU025)
        crearCuestionario(eval1, c5, "kVjawIss", TipoEstado.ACTIVO, null, 0, new Date(), null, null);

        // c2: SIN_CONTESTAR (libre para ser evaluado en CU025)
        crearCuestionario(eval1, c2, "MnOp4567", TipoEstado.SIN_CONTESTAR, null, 0, haceHoras(200), null, null);

        // --- EVALUACIÓN 2: C001 (Segunda evaluación del mismo puesto -> ideal para CU028) ---
        Evaluacion eval2 = crearEvaluacion(pAnalista, haceHoras(24), "2026-11-26-09-30-Analista_Programador_Senior.xls");

        // c7: COMPLETO y APROBADO con puntaje más alto (9.6) -> queda 1° al emitir TODAS las evaluaciones de C001
        Cuestionario q7 = crearCuestionario(eval2, c7, "SofMar77", TipoEstado.COMPLETO, 9.6, 1, haceHoras(24), haceHoras(20), haceHoras(19));
        crearResultado(q7, compGestion, 10.0);
        crearResultado(q7, compEquipo, 9.5);
        crearResultado(q7, compLiderazgo, 9.3);

        // c9: COMPLETO pero NO alcanza mínimas en Equipo (5.5 < 7.0) y Liderazgo (5.5 < 6.0)
        Cuestionario q9 = crearCuestionario(eval2, c9, "ValRui44", TipoEstado.COMPLETO, 6.5, 1, haceHoras(24), haceHoras(18), haceHoras(17));
        crearResultado(q9, compGestion, 8.5);
        crearResultado(q9, compEquipo, 5.5);
        crearResultado(q9, compLiderazgo, 5.5);

        // c10 (LE): ACTIVO vigente (listo para probar CU026 con tipo de documento LE)
        crearCuestionario(eval2, c10, "Test2026", TipoEstado.ACTIVO, null, 0, new Date(), null, null);

        // --- EVALUACIÓN 3: C002 (Especialista en Testing QA) ---
        Evaluacion eval3 = crearEvaluacion(pQA, haceHoras(48), "2026-11-25-15-00-Especialista_en_Testing_QA.xls");

        // c11 (LC): COMPLETO y APROBADO (supera 6.0, 7.0, 7.5)
        Cuestionario q11 = crearCuestionario(eval3, c11, "CamTor11", TipoEstado.COMPLETO, 8.8, 1, haceHoras(48), haceHoras(45), haceHoras(44));
        crearResultado(q11, compGestion, 8.5);
        crearResultado(q11, compEquipo, 9.0);
        crearResultado(q11, compCalidad, 9.0);

        // c1: COMPLETO pero NO alcanza mínima en Calidad (6.0 < 7.5)
        Cuestionario q1qa = crearCuestionario(eval3, c1, "HecQa001", TipoEstado.COMPLETO, 6.8, 1, haceHoras(48), haceHoras(40), haceHoras(39));
        crearResultado(q1qa, compGestion, 7.0);
        crearResultado(q1qa, compEquipo, 7.5);
        crearResultado(q1qa, compCalidad, 6.0);

        // c15: ACTIVO VENCIDO (creado hace 15 días -> sirve para probar FA 1.B de CU026: pasa a SIN_CONTESTAR)
        crearCuestionario(eval3, c15, "Venc1234", TipoEstado.ACTIVO, null, 0, haceHoras(360), null, null);

        // --- EVALUACIÓN 4: C003 (Desarrollador Jr - cuestionario corto) ---
        Evaluacion eval4 = crearEvaluacion(pDevJr, haceHoras(5), "2026-11-27-08-00-Desarrollador_Jr.xls");

        // c12 (PP): ACTIVO vigente (listo para probar CU026 con Pasaporte PP y menos bloques)
        crearCuestionario(eval4, c12, "QaJr2026", TipoEstado.ACTIVO, null, 0, new Date(), null, null);

        // c8: SIN_CONTESTAR
        crearCuestionario(eval4, c8, "SinC9988", TipoEstado.SIN_CONTESTAR, null, 0, haceHoras(120), null, null);

        // Nota: c2 (Denis Lopez), c13 (Martina Silva) y c14 (Tomas Castro) quedan libres para evaluar en CU025.

        System.out.println(">>> DataLoader: ¡carga ampliada finalizada con éxito!");
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private Date haceHoras(long horas) {
        return new Date(System.currentTimeMillis() - (horas * 3600_000L));
    }

    private Empresa crearEmpresa(String razonSocial, String cuit) {
        Empresa e = new Empresa();
        e.setRazonSocial(razonSocial);
        e.setCuit(cuit);
        return empresaDAO.save(e);
    }

    private Competencia crearCompetencia(String codigo, String nombre, String desc, TipoCompetencia tipo) {
        Competencia c = new Competencia();
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setDescripcion(desc);
        c.setTipo(tipo);
        c.setEliminado(false);
        return competenciaDAO.save(c);
    }

    private Factor crearFactor(String codigo, String nombre, String desc, int orden, Competencia comp) {
        Factor f = new Factor();
        f.setCodigo(codigo);
        f.setNombre(nombre);
        f.setDescripcion(desc);
        f.setNroOrden(orden);
        f.setCompetencia(comp);
        f.setEliminado(false);
        return factorDAO.save(f);
    }

    private OpcionDeRespuesta crearOpcion(String nombre, String desc) {
        OpcionDeRespuesta o = new OpcionDeRespuesta();
        o.setNombre(nombre);
        o.setDescripcion(desc);
        o.setEliminado(false);
        return opcionDeRespuestaDAO.save(o);
    }

    private void crearPreguntaConOpciones(String nombre, String enunciado, Factor factor, boolean eliminado,
                                          String texto1, double pond1,
                                          String texto2, double pond2,
                                          String texto3, double pond3) {
        Pregunta p = new Pregunta();
        p.setNombre(nombre);
        p.setEnunciado(enunciado);
        p.setDescripcion("Pregunta de evaluación sobre " + factor.getNombre());
        p.setFactor(factor);
        p.setEliminado(eliminado);
        p = preguntasDAO.save(p);

        OpcionDeRespuesta op1 = crearOpcion(texto1, texto1);
        OpcionDeRespuesta op2 = crearOpcion(texto2, texto2);
        OpcionDeRespuesta op3 = crearOpcion(texto3, texto3);

        crearItem(p, op1, 1, pond1);
        crearItem(p, op2, 2, pond2);
        crearItem(p, op3, 3, pond3);
    }

    private void crearItem(Pregunta p, OpcionDeRespuesta op, int orden, double ponderacion) {
        ItemsRespuesta item = new ItemsRespuesta();
        item.setPregunta(p);
        item.setOpcionDeRespuesta(op);
        item.setOrden(orden);
        item.setPonderacion(ponderacion);
        itemsRespuestaDAO.save(item);
    }

    private Puesto crearPuesto(String codigo, String nombre, String desc, Empresa empresa) {
        Puesto p = new Puesto();
        p.setCodigo(codigo);
        p.setNombrePuesto(nombre);
        p.setDescripcion(desc);
        p.setEmpresa(empresa);
        p.setEliminado(false);
        return puestoDAO.save(p);
    }

    private void asociarCompetencia(Puesto puesto, Competencia comp, double ponderacion) {
        PuestoCompetencia pc = new PuestoCompetencia();
        pc.setPuesto(puesto);
        pc.setCompetencia(comp);
        pc.setPonderacionRequerida(ponderacion);
        puestoCompetenciaDAO.save(pc);
    }

    private Candidato crearCandidato(String nro, String apellido, String nombre, String tipoDoc, String nroDoc, String email) {
        Candidato c = new Candidato();
        c.setNroCandidato(nro);
        c.setApellido(apellido);
        c.setNombre(nombre);
        c.setTipoDocumento(tipoDoc);
        c.setNroDocumento(nroDoc);
        c.setFechaNacimiento(new Date());
        c.setGenero("No especificado");
        c.setNacionalidad("Argentina");
        c.setEmail(email);
        c.setEscolaridad("Universitario");
        c.setEliminado(false);
        return candidatosDAO.save(c);
    }

    private Evaluacion crearEvaluacion(Puesto puesto, Date fechaCreacion, String nombreExcel) {
        Evaluacion eval = new Evaluacion();
        eval.setPuesto(puesto);
        eval.setFechaCreacion(fechaCreacion);
        eval.setNombreArchivoExcel(nombreExcel);
        return evaluacionDAO.save(eval);
    }

    private Cuestionario crearCuestionario(Evaluacion eval, Candidato cand, String clave,
                                           TipoEstado estado, Double puntaje, int accesos,
                                           Date fechaCreacion, Date fechaInicio, Date fechaFin) {
        Cuestionario q = new Cuestionario();
        q.setEvaluacion(eval);
        q.setCandidato(cand);
        q.setClaveIngreso(clave);
        q.setFechaCreacion(fechaCreacion);
        q.setFechaCambioEstado(fechaFin != null ? fechaFin : (fechaInicio != null ? fechaInicio : fechaCreacion));
        q.setFechaInicio(fechaInicio);
        q.setFechaFin(fechaFin);
        q.setCantidadAccesos(accesos);
        q.setPuntajeObtenido(puntaje);
        q.setEstado(estado);
        return cuestionarioDAO.save(q);
    }

    private List<Pregunta> preguntasDelFactor(Factor factor) {
        return preguntasDAO.findByFactorIdAndEliminadoFalse(factor.getId()).stream()
                .sorted(Comparator.comparing(Pregunta::getId))
                .toList();
    }

    /** Fila del modelo de un cuestionario; si está contestada elige la primera opción de la pregunta. */
    private void crearFilaDeBloque(Cuestionario q, Pregunta pregunta, int numeroBloque, boolean contestada) {
        RespuestaCuestionario fila = new RespuestaCuestionario();
        fila.setCuestionario(q);
        fila.setPregunta(pregunta);
        fila.setNumeroBloque(numeroBloque);
        if (contestada) {
            fila.setItemSeleccionado(itemsRespuestaDAO.findByPreguntaIdOrderByOrdenAsc(pregunta.getId()).get(0));
            fila.setFechaRespuesta(haceHoras(3));
        }
        respuestaCuestionarioDAO.save(fila);
    }

    private void crearResultado(Cuestionario q, Competencia comp, double puntaje) {
        ResultadoCompetencia r = new ResultadoCompetencia();
        r.setCuestionario(q);
        r.setCompetencia(comp);
        r.setPuntajeObtenido(puntaje);
        resultadoCompetenciaDAO.save(r);
    }
}