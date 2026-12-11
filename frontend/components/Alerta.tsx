import type { ReactNode } from "react";

type Tipo = "error" | "exito" | "info";

const ESTILOS: Record<Tipo, string> = {
  error: "border-red-200 bg-red-50 text-red-800",
  exito: "border-green-200 bg-green-50 text-green-800",
  info: "border-blue-200 bg-blue-50 text-blue-800",
};

type Props = {
  tipo: Tipo;
  children: ReactNode;
  /** Lista opcional, p. ej. los `detalles` de un ApiError de validación. */
  detalles?: string[];
};

/** Mensaje de feedback al usuario. Los errores se anuncian con role="alert". */
export default function Alerta({ tipo, children, detalles = [] }: Props) {
  return (
    <div role={tipo === "error" ? "alert" : "status"} className={`rounded-lg border px-4 py-3 text-sm ${ESTILOS[tipo]}`}>
      <p>{children}</p>
      {detalles.length > 0 && (
        <ul className="mt-2 list-disc pl-5">
          {detalles.map((d) => (
            <li key={d}>{d}</li>
          ))}
        </ul>
      )}
    </div>
  );
}
