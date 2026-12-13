"use client";

import { useEffect, useId, useRef, type ReactNode } from "react";

type Props = {
  abierto: boolean;
  /** Se llama al cerrar con Esc; los botones propios deben llamar a su acción y luego cambiar `abierto`. */
  onCerrar: () => void;
  mensaje: ReactNode;
  /** Botones del diálogo (ej.: CANCELAR / ELIMINAR). */
  children: ReactNode;
};

/**
 * Diálogo modal accesible (usa el elemento nativo <dialog>: foco atrapado y cierre con Esc).
 * Sirve para confirmaciones ("¿Eliminar?") y carteles de éxito de los casos de uso.
 */
export default function Dialogo({ abierto, onCerrar, mensaje, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null);
  const idMensaje = useId();

  useEffect(() => {
    const dialogo = ref.current;
    if (!dialogo) return;
    if (abierto && !dialogo.open) dialogo.showModal();
    if (!abierto && dialogo.open) dialogo.close();
  }, [abierto]);

  return (
    <dialog
      ref={ref}
      aria-labelledby={idMensaje}
      onClose={onCerrar}
      className="m-auto w-[min(92vw,28rem)] rounded-2xl border border-slate-300 p-0 shadow-xl backdrop:bg-black/40"
    >
      <div className="p-6">
        <p id={idMensaje} className="mb-6 text-base">
          {mensaje}
        </p>
        <div className="flex justify-end gap-3">{children}</div>
      </div>
    </dialog>
  );
}
