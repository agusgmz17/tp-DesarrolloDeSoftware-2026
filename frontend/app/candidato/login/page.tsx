"use client";

import { useRef, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import { useAuth } from "@/context/AuthContext";
import { api, ApiError } from "@/lib/api";
import type { Sesion } from "@/lib/types";

const TIPOS_DOCUMENTO = ["DNI", "LE", "LC", "PP"];

const CLASE_CAMPO =
    "w-full rounded-full border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20";

/** CU001, flujo alternativo 3.A – Ingreso del candidato para realizar su cuestionario. */
export default function LoginCandidato() {
  const router = useRouter();
  const { refrescar } = useAuth();
  const tipoRef = useRef<HTMLSelectElement>(null);

  const [tipoDocumento, setTipoDocumento] = useState("");
  const [nroDocumento, setNroDocumento] = useState("");
  const [clave, setClave] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [error, setError] = useState<{ mensaje: string; detalles: string[] } | null>(null);

  async function ingresar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!tipoDocumento || !nroDocumento.trim() || !clave.trim()) {
      setError({ mensaje: "Complete el tipo y número de documento y la clave.", detalles: [] });
      return;
    }

    setEnviando(true);
    setError(null);
    try {
      await api.post<Sesion>("/api/auth/candidato", {
        tipoDocumento,
        nroDocumento: nroDocumento.trim(),
        clave: clave.trim(),
      });
      await refrescar();
      router.push("/cuestionario"); // 3.A.3: continúa con el CU026 (Realizar cuestionario)
    } catch (err) {
      const apiError = err instanceof ApiError ? err : null;
      setError({
        mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
        detalles: apiError?.detalles ?? [],
      });
      // 3.A.2.4 / 3.A.2.5: se blanquean los campos y se vuelve a pedir el ingreso.
      setTipoDocumento("");
      setNroDocumento("");
      setClave("");
      tipoRef.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  return (
      <div className="mx-auto max-w-md">
        <h1 className="mb-6 text-center text-2xl font-medium">Realizar cuestionario</h1>

        <form onSubmit={ingresar} noValidate className="overflow-hidden rounded-2xl border border-slate-300 bg-white shadow-sm">
          <div className="bg-brand px-6 py-3.5 font-semibold text-white">Acceso del candidato</div>

          <div className="space-y-5 p-6">
            {error && (
                <Alerta tipo="error" detalles={error.detalles}>
                  {error.mensaje}
                </Alerta>
            )}

            <div>
              <label htmlFor="tipoDocumento" className="mb-1.5 block text-sm font-semibold">
                Tipo de documento
              </label>
              <select
                  id="tipoDocumento"
                  ref={tipoRef}
                  autoFocus
                  value={tipoDocumento}
                  onChange={(e) => setTipoDocumento(e.target.value)}
                  className={CLASE_CAMPO}
              >
                <option value="" disabled>
                  Seleccione tipo de documento…
                </option>
                {TIPOS_DOCUMENTO.map((t) => (
                    <option key={t} value={t}>
                      {t}
                    </option>
                ))}
              </select>
            </div>

            <div>
              <label htmlFor="nroDocumento" className="mb-1.5 block text-sm font-semibold">
                Número de documento
              </label>
              <input
                  id="nroDocumento"
                  type="text"
                  autoComplete="off"
                  maxLength={20}
                  placeholder="Ej: 18444555"
                  value={nroDocumento}
                  onChange={(e) => setNroDocumento(e.target.value)}
                  className={CLASE_CAMPO}
              />
            </div>

            <div>
              <label htmlFor="clave" className="mb-1.5 block text-sm font-semibold">
                Clave de ingreso
              </label>
              <input
                  id="clave"
                  type="password"
                  autoComplete="off"
                  maxLength={20}
                  placeholder="Ingrese su clave de 8 caracteres"
                  value={clave}
                  onChange={(e) => setClave(e.target.value)}
                  className={CLASE_CAMPO}
              />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <Link href="/" className="rounded-full border border-slate-400 bg-slate-100 px-5 py-2.5 text-sm font-semibold hover:bg-slate-200">
                Cancelar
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