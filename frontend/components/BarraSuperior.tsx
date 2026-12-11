"use client";

import Link from "next/link";
import { useAuth } from "@/context/AuthContext";

/** Barra violeta superior. Muestra el usuario y el botón Salir cuando hay sesión. */
export default function BarraSuperior() {
  const { sesion, cerrarSesion } = useAuth();

  return (
    <header className="flex items-center justify-between bg-brand px-7 py-3.5 text-white shadow-md">
      <Link href={sesion.rol === "CONSULTOR" ? "/menu" : "/"} className="text-xl font-semibold focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-white">
        Capit@l Humano
      </Link>
      {sesion.autenticado && (
        <div className="flex items-center gap-4 text-sm">
          {sesion.usuario && <span>{sesion.usuario}</span>}
          <button
            type="button"
            onClick={() => void cerrarSesion()}
            className="rounded-full border border-white/70 px-4 py-1.5 font-semibold hover:bg-white/15 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-white"
          >
            Salir
          </button>
        </div>
      )}
    </header>
  );
}
