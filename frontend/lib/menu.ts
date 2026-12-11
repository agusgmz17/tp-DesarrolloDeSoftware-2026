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
    disponible: false,
  },
];
