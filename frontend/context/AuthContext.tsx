"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import { api, registrarOnNoAutenticado } from "@/lib/api";
import { SESION_ANONIMA, type Sesion } from "@/lib/types";

type AuthContextValue = {
  sesion: Sesion;
  /** true mientras se consulta al backend si ya hay una sesión iniciada */
  cargando: boolean;
  /** Vuelve a consultar la sesión; llamarlo después de un login exitoso (CU001). */
  refrescar: () => Promise<Sesion>;
  /** Botón Salir: cierra la sesión en el backend y vuelve al inicio. */
  cerrarSesion: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const router = useRouter();
  const [sesion, setSesion] = useState<Sesion>(SESION_ANONIMA);
  const [cargando, setCargando] = useState(true);
  const sesionRef = useRef(sesion);
  useEffect(() => {
    sesionRef.current = sesion;
  }, [sesion]);

  const refrescar = useCallback(async () => {
    try {
      const actual = await api.get<Sesion>("/api/auth/sesion");
      setSesion(actual);
      return actual;
    } catch {
      setSesion(SESION_ANONIMA);
      return SESION_ANONIMA;
    } finally {
      setCargando(false);
    }
  }, []);

  const cerrarSesion = useCallback(async () => {
    try {
      await api.post("/api/auth/logout");
    } finally {
      setSesion(SESION_ANONIMA);
      router.replace("/");
    }
  }, [router]);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect -- sincroniza con el backend al montar
    void refrescar();
  }, [refrescar]);

  // Si una llamada recibe 401 estando con sesión (sesión vencida) se vuelve al inicio.
  // Sin sesión activa (p. ej. un login con contraseña incorrecta) no se redirige.
  useEffect(() => {
    registrarOnNoAutenticado(() => {
      if (!sesionRef.current.autenticado) return;
      setSesion(SESION_ANONIMA);
      router.replace("/");
    });
    return () => registrarOnNoAutenticado(null);
  }, [router]);

  const value = useMemo(
    () => ({ sesion, cargando, refrescar, cerrarSesion }),
    [sesion, cargando, refrescar, cerrarSesion],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth debe usarse dentro de <AuthProvider>");
  return ctx;
}
