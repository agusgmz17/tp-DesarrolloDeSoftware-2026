import Link from "next/link";

/** Pantalla de inicio: primer paso del CU001, elegir el tipo de acceso. */
export default function Inicio() {
  return (
    <div>
      <h1 className="mb-2 text-center text-3xl font-medium">Bienvenido a Capit@l Humano</h1>
      <p className="mb-8 text-center text-slate-600">Seleccione cómo desea ingresar</p>

      <div className="grid gap-5 sm:grid-cols-2">
        <Link
          href="/consultor/login"
          className="rounded-2xl border border-slate-300 bg-white p-6 shadow-sm transition hover:border-brand hover:shadow-md focus-visible:outline-2 focus-visible:outline-brand"
        >
          <h2 className="mb-1 text-lg font-semibold text-brand-dark">Ingresar como consultor</h2>
          <p className="text-sm text-slate-600">Con su usuario y contraseña de la organización.</p>
        </Link>

        <Link
          href="/candidato/login"
          className="rounded-2xl border border-slate-300 bg-white p-6 shadow-sm transition hover:border-brand hover:shadow-md focus-visible:outline-2 focus-visible:outline-brand"
        >
          <h2 className="mb-1 text-lg font-semibold text-brand-dark">Realizar cuestionario</h2>
          <p className="text-sm text-slate-600">Con su documento y la clave que le informó la consultora.</p>
        </Link>
      </div>
    </div>
  );
}
