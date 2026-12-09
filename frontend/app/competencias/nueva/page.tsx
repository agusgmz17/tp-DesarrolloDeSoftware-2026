"use client";

import { useState, FormEvent } from "react";
import { useRouter } from "next/navigation";

const API_URL = "http://localhost:8080/api/competencias";

export default function AltaCompetenciaPage() {
    const router = useRouter();

    const [codigo, setCodigo] = useState("");
    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");

    const [errores, setErrores] = useState<string[]>([]);
    const [camposConError, setCamposConError] = useState<{
        codigo?: boolean;
        nombre?: boolean;
        descripcion?: boolean;
    }>({});
    const [guardando, setGuardando] = useState(false);
    const [competenciaCreada, setCompetenciaCreada] = useState<string | null>(null);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        const listaErrores: string[] = [];
        const nuevosCamposError: {
            codigo?: boolean;
            nombre?: boolean;
            descripcion?: boolean;
        } = {};

        if (!codigo.trim()) {
            listaErrores.push("El campo Código es obligatorio.");
            nuevosCamposError.codigo = true;
        }
        if (!nombre.trim()) {
            listaErrores.push("El campo Nombre es obligatorio.");
            nuevosCamposError.nombre = true;
        }
        if (!descripcion.trim()) {
            listaErrores.push("El campo Descripción es obligatorio.");
            nuevosCamposError.descripcion = true;
        }

        if (listaErrores.length > 0) {
            setErrores(listaErrores);
            setCamposConError(nuevosCamposError);
            return;
        }

        setGuardando(true);
        setErrores([]);
        setCamposConError({});

        try {
            const response = await fetch(API_URL, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    codigo: codigo.trim(),
                    nombre: nombre.trim(),
                    descripcion: descripcion.trim(),
                }),
            });

            const data = await response.json();

            if (!response.ok) {
                const errs: string[] = data.errores || [
                    "Ocurrió un error al guardar la competencia.",
                ];
                setErrores(errs);
                setCamposConError({
                    codigo: errs.some((m) => m.toLowerCase().includes("código")),
                    nombre: errs.some((m) => m.toLowerCase().includes("nombre")),
                });
                return;
            }

            setCompetenciaCreada(data.nombre);
        } catch {
            setErrores([
                "No se pudo conectar con el servidor. Verificá que Spring Boot esté corriendo en el puerto 8080.",
            ]);
        } finally {
            setGuardando(false);
        }
    };

    const handleCargarOtra = () => {
        setCodigo("");
        setNombre("");
        setDescripcion("");
        setErrores([]);
        setCamposConError({});
        setCompetenciaCreada(null);
    };

    const handleFinalizar = () => {
        setCompetenciaCreada(null);
        router.push("/");
    };

    return (
        <main className="max-w-2xl mx-auto px-6 py-10">
            <div className="flex items-center justify-center gap-3 mb-10">
                <h1 className="text-3xl font-semibold text-gray-900">
                    Dar de alta competencia
                </h1>
                <svg
                    xmlns="http://www.w3.org/2000/svg"
                    className="h-7 w-7 text-gray-900"
                    fill="none"
                    viewBox="0 0 24 24"
                    stroke="currentColor"
                    strokeWidth={2}
                >
                    <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                    />
                </svg>
            </div>

            <form onSubmit={handleSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                    <div>
                        <label
                            htmlFor="codigo"
                            className={`block text-sm font-medium mb-1 ${
                                camposConError.codigo
                                    ? "text-red-600 font-semibold"
                                    : "text-gray-900"
                            }`}
                        >
                            Código (*)
                        </label>
                        <input
                            id="codigo"
                            type="text"
                            maxLength={20}
                            value={codigo}
                            onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                            placeholder="Ingrese Código"
                            className={`input-ch ${
                                camposConError.codigo ? "border-red-500" : ""
                            }`}
                        />
                    </div>

                    <div>
                        <label
                            htmlFor="nombre"
                            className={`block text-sm font-medium mb-1 ${
                                camposConError.nombre
                                    ? "text-red-600 font-semibold"
                                    : "text-gray-900"
                            }`}
                        >
                            Nombre de la competencia (*)
                        </label>
                        <input
                            id="nombre"
                            type="text"
                            maxLength={100}
                            value={nombre}
                            onChange={(e) => setNombre(e.target.value.toUpperCase())}
                            placeholder="Ingrese Nombre de la Competencia"
                            className={`input-ch ${
                                camposConError.nombre ? "border-red-500" : ""
                            }`}
                        />
                    </div>
                </div>

                <div>
                    <label
                        htmlFor="descripcion"
                        className={`block text-sm font-medium mb-1 ${
                            camposConError.descripcion
                                ? "text-red-600 font-semibold"
                                : "text-gray-900"
                        }`}
                    >
                        Descripción (*)
                    </label>
                    <textarea
                        id="descripcion"
                        rows={4}
                        maxLength={500}
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                        placeholder="Descripción de la competencia"
                        className={`input-ch resize-none ${
                            camposConError.descripcion ? "border-red-500" : ""
                        }`}
                    />
                </div>

                <div className="pt-4">
                    {errores.length > 0 && (
                        <div className="mb-5 flex justify-end">
                            <div className="bg-[#FFE8E8] border border-red-200 text-red-700 px-4 py-2.5 rounded-md text-xs flex items-start gap-2 max-w-md shadow-sm">
                <span className="font-bold text-red-600 text-sm leading-none">
                  !
                </span>
                                <div>
                                    <span className="font-semibold">ERROR: </span>
                                    {errores.join(" ")}
                                </div>
                            </div>
                        </div>
                    )}

                    <div className="flex justify-end gap-4">
                        <button
                            type="button"
                            onClick={() => router.push("/")}
                            className="btn-secundario"
                        >
                            CANCELAR
                        </button>
                        <button
                            type="submit"
                            disabled={guardando}
                            className="btn-primario"
                        >
                            {guardando ? "GUARDANDO..." : "ACEPTAR"}
                        </button>
                    </div>
                </div>
            </form>

            {competenciaCreada && (
                <div className="fixed inset-0 bg-black/40 flex items-center justify-center p-4 z-50">
                    <div className="bg-white rounded-xl shadow-xl border border-gray-300 max-w-md w-full overflow-hidden">
                        <div className="bg-[#6BBF4E] text-white px-5 py-3 font-medium text-lg">
                            Información Guardada
                        </div>
                        <div className="p-8 text-center">
                            <p className="text-gray-800 text-base mb-8">
                                La competencia <strong>{competenciaCreada}</strong> se ha creado
                                correctamente. ¿Desea cargar otra?
                            </p>
                            <div className="flex justify-center gap-8">
                                <button
                                    type="button"
                                    onClick={handleCargarOtra}
                                    className="px-8 py-2 border border-gray-400 bg-white text-gray-800 text-sm hover:bg-gray-100 cursor-pointer"
                                >
                                    SI
                                </button>
                                <button
                                    type="button"
                                    onClick={handleFinalizar}
                                    className="px-8 py-2 border border-gray-400 bg-[#D9D9D9] text-gray-800 text-sm hover:bg-gray-300 cursor-pointer"
                                >
                                    NO
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </main>
    );
}