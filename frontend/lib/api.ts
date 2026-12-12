/**
 * Cliente HTTP único del frontend. Todas las pantallas llaman al backend a través de acá,
 * de modo que el manejo de errores sea el mismo en todos los casos de uso.
 *
 * El backend responde los errores con el formato `ApiError` (ver ApiError.java).
 */

export type ApiErrorBody = {
  status: number;
  error: string;
  mensaje: string;
  path: string;
  detalles?: string[];
};

/** Error de la API listo para mostrarle al usuario: `message` ya está redactado para él. */
export class ApiError extends Error {
  readonly status: number;
  readonly detalles: string[];

  constructor(status: number, mensaje: string, detalles: string[] = []) {
    super(mensaje);
    this.name = "ApiError";
    this.status = status;
    this.detalles = detalles;
  }
}

type OnNoAutenticado = () => void;
let onNoAutenticado: OnNoAutenticado | null = null;

/** Lo registra el AuthProvider para volver al inicio cuando la sesión expira (HTTP 401). */
export function registrarOnNoAutenticado(fn: OnNoAutenticado | null) {
  onNoAutenticado = fn;
}

async function pedir<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  // Con FormData el navegador pone solo el Content-Type (con el boundary), no hay que fijarlo.
  if (init.body && !(init.body instanceof FormData) && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  headers.set("Accept", "application/json");

  let respuesta: Response;
  try {
    respuesta = await fetch(path, { ...init, headers, credentials: "same-origin" });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor. Verifique su conexión e intente nuevamente.");
  }

  if (respuesta.ok) {
    if (respuesta.status === 204) return undefined as T;
    return (await respuesta.json()) as T;
  }

  throw await aApiError(respuesta);
}

/** Convierte una respuesta de error en `ApiError` y avisa si la sesión expiró (401). */
async function aApiError(respuesta: Response): Promise<ApiError> {
  let cuerpo: Partial<ApiErrorBody> = {};
  try {
    cuerpo = await respuesta.json();
  } catch {
    // la respuesta de error no era JSON; se usa el mensaje genérico
  }

  if (respuesta.status === 401) onNoAutenticado?.();

  return new ApiError(
    respuesta.status,
    cuerpo.mensaje ?? "Ocurrió un error inesperado. Intente nuevamente.",
    cuerpo.detalles ?? [],
  );
}

/** Descarga un archivo (respuesta binaria). `nombre` sale del Content-Disposition, si viene. */
export async function descargar(
  path: string,
  init: RequestInit = {},
): Promise<{ blob: Blob; nombre: string | null }> {
  let respuesta: Response;
  try {
    respuesta = await fetch(path, { ...init, credentials: "same-origin" });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor. Verifique su conexión e intente nuevamente.");
  }
  if (!respuesta.ok) throw await aApiError(respuesta);

  const disposicion = respuesta.headers.get("Content-Disposition") ?? "";
  const coincidencia = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(disposicion);
  return {
    blob: await respuesta.blob(),
    nombre: coincidencia ? decodeURIComponent(coincidencia[1]) : null,
  };
}

export const api = {
  get: <T>(path: string) => pedir<T>(path),
  post: <T>(path: string, body?: unknown) =>
    pedir<T>(path, { method: "POST", body: body === undefined ? undefined : JSON.stringify(body) }),
  put: <T>(path: string, body?: unknown) =>
    pedir<T>(path, { method: "PUT", body: body === undefined ? undefined : JSON.stringify(body) }),
  delete: <T>(path: string) => pedir<T>(path, { method: "DELETE" }),
  /** Subida de archivos (multipart). Ej.: CU006 importar CSV. */
  upload: <T>(path: string, formData: FormData) => pedir<T>(path, { method: "POST", body: formData }),
};
