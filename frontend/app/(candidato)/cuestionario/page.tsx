"use client";

import { useEffect, useState, type FormEvent } from "react";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { useAuth } from "@/context/AuthContext";
import { ApiError } from "@/lib/api";
import {
  guardarBloque,
  iniciarCuestionario,
  obtenerBloqueActual,
  obtenerCuestionario,
  type Cuestionario,
} from "@/lib/cuestionario";

type Pantalla =
  | { tipo: "cargando" }
  | { tipo: "instrucciones"; cuestionario: Cuestionario }
  | { tipo: "bloque"; cuestionario: Cuestionario }
  | { tipo: "completado"; mensaje: string }
  | { tipo: "bloqueado"; mensaje: string };

type Mensaje = { texto: string; detalles: string[] };

const CLASE_BOTON = "rounded-full px-6 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-60";

function aMensaje(err: unknown): Mensaje {
  const apiError = err instanceof ApiError ? err : null;
  return {
    texto: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
    detalles: apiError?.detalles ?? [],
  };
}

/** CU026 – Completar cuestionario: instrucciones, wizard por bloques y cartel de éxito. */
export default function CompletarCuestionario() {
  const { cerrarSesion } = useAuth();
  const [pantalla, setPantalla] = useState<Pantalla>({ tipo: "cargando" });
  const [error, setError] = useState<Mensaje | null>(null);
  const [enviando, setEnviando] = useState(false);
  // idPregunta -> idItem elegido en el bloque que se está respondiendo
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [sinResponder, setSinResponder] = useState<number[]>([]);

  // Paso 1 (y FA 1.C): si ya estaba EN_PROCESO se retoma directamente en el bloque pendiente.
  useEffect(() => {
    let activo = true;
    (async () => {
      try {
        const c = await obtenerCuestionario();
        const pendiente = c.estado === "EN_PROCESO" ? await obtenerBloqueActual() : c;
        if (activo) setPantalla({ tipo: c.estado === "EN_PROCESO" ? "bloque" : "instrucciones", cuestionario: pendiente });
      } catch (err) {
        // FA 1.A / 1.B / precondiciones: el cuestionario ya no se puede completar.
        if (activo) setPantalla({ tipo: "bloqueado", mensaje: aMensaje(err).texto });
      }
    })();
    return () => {
      activo = false;
    };
  }, []);

  async function aceptarInstrucciones() {
    setEnviando(true);
    setError(null);
    try {
      const primero = await iniciarCuestionario();
      setRespuestas({});
      setPantalla({ tipo: "bloque", cuestionario: primero });
    } catch (err) {
      setError(aMensaje(err));
    } finally {
      setEnviando(false);
    }
  }

  async function enviarBloque(e: FormEvent<HTMLFormElement>, cuestionario: Cuestionario) {
    e.preventDefault();
    const preguntas = cuestionario.preguntas ?? [];

    // Validación local (6.A): se marcan TODAS las preguntas sin responder y se conservan las respondidas.
    const faltantes = preguntas.filter((p) => respuestas[p.id] === undefined);
    if (faltantes.length > 0) {
      setSinResponder(faltantes.map((p) => p.id));
      setError({
        texto: "Debe responder todas las preguntas del bloque antes de continuar.",
        detalles: faltantes.map((p) => `Sin responder: ${p.enunciado}`),
      });
      return;
    }

    setEnviando(true);
    setError(null);
    setSinResponder([]);
    try {
      const resultado = await guardarBloque(cuestionario.bloqueActual ?? 1, respuestas);
      if (resultado.finalizado) {
        setPantalla({ tipo: "completado", mensaje: resultado.mensaje ?? "El cuestionario ha sido completado con éxito." });
      } else if (resultado.siguiente) {
        setRespuestas({});
        setPantalla({ tipo: "bloque", cuestionario: resultado.siguiente });
      }
    } catch (err) {
      setError(aMensaje(err)); // se mantienen el bloque y las respuestas ya elegidas (6.A.2)
    } finally {
      setEnviando(false);
    }
  }

  if (pantalla.tipo === "cargando") return <Cargando texto="Cargando cuestionario…" />;

  if (pantalla.tipo === "bloqueado") {
    return (
      <div className="mx-auto max-w-lg space-y-5">
        <h1 className="text-2xl font-medium">Cuestionario</h1>
        <Alerta tipo="error">{pantalla.mensaje}</Alerta>
        <button type="button" onClick={() => void cerrarSesion()} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
          Salir
        </button>
      </div>
    );
  }

  if (pantalla.tipo === "completado") {
    return (
      <div className="mx-auto max-w-lg space-y-5 text-center">
        <h1 className="text-2xl font-medium">Cuestionario completado</h1>
        <Alerta tipo="exito">{pantalla.mensaje}</Alerta>
        <button type="button" onClick={() => void cerrarSesion()} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
          Aceptar
        </button>
      </div>
    );
  }

  if (pantalla.tipo === "instrucciones") {
    return (
      <div className="mx-auto max-w-lg">
        <h1 className="mb-6 text-center text-2xl font-medium">Cuestionario – Instrucciones</h1>
        <div className="space-y-4 rounded-2xl border border-slate-300 bg-white p-6 shadow-sm">
          {error && <Alerta tipo="error">{error.texto}</Alerta>}
          <p className="text-sm font-semibold text-brand-dark">Puesto / Función: {pantalla.cuestionario.nombrePuesto}</p>
          <p>
            A continuación se presentarán las preguntas de su evaluación agrupadas en bloques. Deberá responder todas las
            preguntas de cada bloque antes de continuar.
          </p>
          <p className="rounded-lg bg-amber-50 px-4 py-3 text-sm text-amber-900">
            <strong>IMPORTANTE:</strong> una vez que se avance al siguiente bloque, no podrá regresar a modificar las respuestas
            anteriores.
          </p>
          <div className="flex justify-end gap-3 pt-2">
            <button type="button" onClick={() => void cerrarSesion()} className={`${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`}>
              Cancelar
            </button>
            <button type="button" disabled={enviando} onClick={() => void aceptarInstrucciones()} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
              {enviando ? "Iniciando…" : "Aceptar"}
            </button>
          </div>
        </div>
      </div>
    );
  }

  const { cuestionario } = pantalla;
  const esUltimo = cuestionario.bloqueActual === cuestionario.totalBloques;

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-1 text-center text-2xl font-medium">
        Cuestionario – Bloque {cuestionario.bloqueActual} de {cuestionario.totalBloques}
      </h1>
      <progress
        className="mx-auto mb-6 block h-2 w-full max-w-xs"
        value={cuestionario.bloqueActual ?? 0}
        max={cuestionario.totalBloques ?? 1}
        aria-label="Avance del cuestionario"
      />

      <form onSubmit={(e) => void enviarBloque(e, cuestionario)} noValidate className="space-y-5">
        {error && (
          <Alerta tipo="error" detalles={[...error.detalles]}>
            {error.texto}
          </Alerta>
        )}

        {(cuestionario.preguntas ?? []).map((p, i) => (
          <fieldset
            key={p.id}
            className={`rounded-2xl border bg-white p-5 shadow-sm ${sinResponder.includes(p.id) ? "border-red-400" : "border-slate-300"}`}
          >
            <legend className="px-1 text-sm font-semibold text-brand-dark">Pregunta {i + 1}</legend>
            <p className="mb-3 font-medium">{p.enunciado}</p>
            {p.descripcion && <p className="mb-3 text-sm text-slate-600">{p.descripcion}</p>}
            <div className="space-y-2">
              {p.respuestas.map((item) => (
                <label key={item.id} className="flex cursor-pointer items-center gap-3 rounded-lg px-2 py-1.5 hover:bg-violet-50">
                  <input
                    type="radio"
                    name={`pregunta_${p.id}`}
                    checked={respuestas[p.id] === item.id}
                    onChange={() => {
                      setRespuestas({ ...respuestas, [p.id]: item.id });
                      setSinResponder(sinResponder.filter((id) => id !== p.id));
                    }}
                  />
                  <span>{item.descripcion}</span>
                </label>
              ))}
            </div>
          </fieldset>
        ))}

        <div className="flex justify-end">
          <button type="submit" disabled={enviando} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
            {enviando ? "Guardando…" : esUltimo ? "Finalizar" : "Siguiente"}
          </button>
        </div>
      </form>
    </div>
  );
}
