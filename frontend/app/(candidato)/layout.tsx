import RutaProtegida from "@/components/RutaProtegida";

/** Todas las pantallas dentro de este grupo requieren un candidato autenticado. */
export default function CandidatoLayout({ children }: { children: React.ReactNode }) {
  return <RutaProtegida rol="CANDIDATO">{children}</RutaProtegida>;
}
