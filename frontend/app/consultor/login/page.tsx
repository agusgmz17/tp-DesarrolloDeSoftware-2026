"use client";

import { useRef, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import { useAuth } from "@/context/AuthContext";
import { api, ApiError } from "@/lib/api";
import type { Sesion } from "@/lib/types";

// Máximos definidos por el LDAP de la organización (CU001, requerimientos especiales).
const MAX_USUARIO = 15;
const MAX_CONTRASENIA = 20;

/** CU001 – Ingreso del consultor (pasos 4 a 6 del flujo principal). */
export default function LoginConsultor() {
  const router = useRouter();
  const { refrescar } = useAuth();
  const usuarioRef = useRef<HTMLInputElement>(null);

  const [usuario, setUsuario] = useState("");
  const [contrasenia, setContrasenia] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [error, setError] = useState<{ mensaje: string; detalles: string[] } | null>(null);

  async function ingresar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!usuario.trim() || !contrasenia) {
      setError({ mensaje: "Ingrese el usuario y la contraseña.", detalles: [] });
      return;
    }

    setEnviando(true);
    setError(null);
    try {
      await api.post<Sesion>("/api/auth/consultor", { usuario: usuario.trim(), contrasenia });
      await refrescar();
      router.push("/menu");
    } catch (err) {
      const apiError = err instanceof ApiError ? err : null;
      setError({
        mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
        detalles: apiError?.detalles ?? [],
      });
      // Flujo 5.A.3 / 5.A.4: se blanquean los campos y se vuelve a pedir el usuario.
      setUsuario("");
      setContrasenia("");
      usuarioRef.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  return (
      <div className="mx-auto max-w-md">
        <h1 className="mb-6 text-center text-2xl font-medium">Acceso consultor</h1>

        <form onSubmit={ingresar} noValidate className="overflow-hidden rounded-2xl border border-slate-300 bg-white shadow-sm">
          <div className="bg-brand px-6 py-3.5 font-semibold text-white">Ingreso de consultor</div>

          <div className="space-y-5 p-6">
            {error && (
                <Alerta tipo="error" detalles={error.detalles}>
                  {error.mensaje}
                </Alerta>
            )}

            <div>
              <label htmlFor="usuario" className="mb-1.5 block text-sm font-semibold">
                Usuario
              </label>
              <input
                  id="usuario"
                  ref={usuarioRef}
                  type="text"
                  autoFocus
                  autoComplete="username"
                  autoCapitalize="characters"
                  spellCheck={false}
                  maxLength={MAX_USUARIO}
                  value={usuario}
                  // El usuario se ingresa SIEMPRE en mayúsculas, sin importar bloq mayús.
                  onChange={(e) => setUsuario(e.target.value.toUpperCase())}
                  className="w-full rounded-full border border-slate-300 px-4 py-2.5 uppercase outline-none focus:border-brand focus:ring-2 focus:ring-brand/20"
              />
            </div>

            <div>
              <label htmlFor="contrasenia" className="mb-1.5 block text-sm font-semibold">
                Contraseña
              </label>
              <input
                  id="contrasenia"
                  type="password"
                  autoComplete="current-password"
                  maxLength={MAX_CONTRASENIA}
                  value={contrasenia}
                  onChange={(e) => setContrasenia(e.target.value)}
                  className="w-full rounded-full border border-slate-300 px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20"
              />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <Link
                  href="/"
                  className="rounded-full border border-slate-400 bg-slate-100 px-5 py-2.5 text-sm font-semibold hover:bg-slate-200"
              >
                Volver
              </Link>
              <button
                  type="submit"
                  disabled={enviando}
                  className="rounded-full bg-brand-dark px-6 py-2.5 text-sm font-semibold text-white hover:bg-indigo-900 disabled:opacity-60"
              >
                {enviando ? "Ingresando…" : "Ingresar"}
              </button>
            </div>
          </div>
        </form>
      </div>
  );
}