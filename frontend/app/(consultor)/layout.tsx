import RutaProtegida from "@/components/RutaProtegida";

/** Todas las pantallas dentro de este grupo requieren un consultor autenticado. */
export default function ConsultorLayout({ children }: { children: React.ReactNode }) {
  return <RutaProtegida rol="CONSULTOR">{children}</RutaProtegida>;
}
