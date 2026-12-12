/**
 * Opciones del menú principal del consultor. Cada caso de uso agrega su entrada acá y pone
 * `disponible: true` cuando su pantalla está lista.
 */
export type OpcionMenu = {
  cu: string;
  titulo: string;
  descripcion: string;
  href: string;
  disponible: boolean;
};

export const OPCIONES_MENU: OpcionMenu[] = [
  {
    cu: "CU006",
    titulo: "Importar candidatos",
    descripcion: "Cargar o actualizar candidatos desde el archivo CSV del sistema de gestión de candidatos y CV.",
    href: "/candidatos/importar",
    disponible: true,
  },
  {
    cu: "CU009",
    titulo: "Alta de puesto",
    descripcion: "Registrar un nuevo puesto o función con sus competencias y ponderaciones.",
    href: "/puestos/nuevo",
    disponible: true,
  },
  {
    cu: "CU013",
    titulo: "Alta de competencia",
    descripcion: "Registrar una nueva competencia en el sistema.",
    href: "/competencias/nueva",
    disponible: true,
  },
  {
    cu: "CU017",
    titulo: "Alta de factor",
    descripcion: "Registrar un nuevo factor asociado a una competencia.",
    href: "/factores/nuevo",
    disponible: true,
  },
  {
    cu: "CU020",
    titulo: "Preguntas",
    descripcion: "Buscar preguntas por competencia, factor o nombre, y darlas de baja.",
    href: "/preguntas",
    disponible: true,
  },
  {
    cu: "CU024",
    titulo: "Opciones de respuesta",
    descripcion: "Buscar opciones de respuesta disponibles y dar de alta nuevas (CU029).",
    href: "/opciones-respuesta",
    disponible: true,
  },
  {
    cu: "CU025",
    titulo: "Evaluar candidatos",
    descripcion: "Elegir candidatos y un puesto, generar las claves de ingreso y exportarlas a Excel.",
    href: "/evaluaciones",
    disponible: true,
  },
  {
    cu: "CU028",
    titulo: "Orden de mérito",
    descripcion: "Emitir, para un puesto, el orden de mérito de los candidatos evaluados.",
    href: "/orden-merito",
    disponible: true,
  },
];
