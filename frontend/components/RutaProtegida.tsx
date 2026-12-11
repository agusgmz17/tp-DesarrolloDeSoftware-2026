"use client";

import { useEffect, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import type { Rol } from "@/lib/types";
import Cargando from "./Cargando";

/**
 * Solo muestra a sus hijos si hay una sesión con el perfil pedido; si no, vuelve al inicio
 * (donde se elige cómo autenticarse, CU001). El backend igualmente rechaza con 401/403:
 * esto es solo para no mostrar pantallas a quien no corresponde.
 */
export default function RutaProtegida({ rol, children }: { rol: Rol; children: ReactNode }) {
  const router = useRouter();
  const { sesion, cargando } = useAuth();
  const autorizado = sesion.autenticado && sesion.rol === rol;

  useEffect(() => {
    if (!cargando && !autorizado) router.replace("/");
  }, [cargando, autorizado, router]);

  if (cargando || !autorizado) return <Cargando texto="Verificando sesión…" />;
  return <>{children}</>;
}
