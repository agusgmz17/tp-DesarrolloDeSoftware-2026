import Link from "next/link";
import { OPCIONES_MENU } from "@/lib/menu";

/** Pantalla principal del perfil Consultor (CU001, paso 6). */
export default function Menu() {
  return (
    <div>
      <h1 className="mb-6 text-2xl font-medium">Menú principal</h1>
      <ul className="grid gap-4 sm:grid-cols-2">
        {OPCIONES_MENU.map((op) => (
          <li key={op.cu}>
            {op.disponible ? (
              <Link href={op.href} className="block h-full rounded-2xl border border-slate-300 bg-white p-5 shadow-sm hover:border-brand hover:shadow-md">
                <span className="text-xs font-semibold text-brand">{op.cu}</span>
                <h2 className="font-semibold text-brand-dark">{op.titulo}</h2>
                <p className="mt-1 text-sm text-slate-600">{op.descripcion}</p>
              </Link>
            ) : (
              <div aria-disabled="true" className="h-full rounded-2xl border border-dashed border-slate-300 bg-slate-100 p-5 text-slate-500">
                <span className="text-xs font-semibold">{op.cu} · en desarrollo</span>
                <h2 className="font-semibold">{op.titulo}</h2>
                <p className="mt-1 text-sm">{op.descripcion}</p>
              </div>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
