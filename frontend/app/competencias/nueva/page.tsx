"use client";

import { useState, FormEvent } from "react";
import { useRouter } from "next/navigation";

interface Competencia {
    codigo: string;
    nombre: string;
    descripcion: string;
}

// Datos temporales para probar duplicados hasta conectar con Spring Boot (/api)
const COMPETENCIAS_MOCK: Competencia[] = [
    { codigo: "COMP01", nombre: "LIDERAZGO", descripcion: "CAPACIDAD DE GUIAR EQUIPOS" },
    { codigo: "COMP02", nombre: "COMUNICACION", descripcion: "EXPRESION CLARA Y EFECTIVA" },
];

export default function AltaCompetenciaPage() {
    const router = useRouter();

    const [competencias, setCompetencias] = useState<Competencia[]>(COMPETENCIAS_MOCK);
    const [codigo, setCodigo] = useState("");
    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");

    const [errores, setErrores] = useState<string[]>([]);
    const [competenciaCreada, setCompetenciaCreada] = useState<string | null>(null);

    const handleSubmit = (e: FormEvent) => {
        e.preventDefault();
        const listaErrores: string[] = [];

        // FA 2.A: Validar campos vacíos (todos juntos)
        if (!codigo.trim()) listaErrores.push("El campo Código es obligatorio.");
        if (!nombre.trim()) listaErrores.push("El campo Nombre es obligatorio.");
        if (!descripcion.trim()) listaErrores.push("El campo Descripción es obligatorio.");

        if (listaErrores.length > 0) {
            setErrores(listaErrores);
            return;
        }

        // FA 2.B: Validar si el código o nombre ya existen
        const existeCodigo = competencias.some((c) => c.codigo === codigo.trim());
        const existeNombre = competencias.some((c) => c.nombre === nombre.trim());

        if (existeCodigo) listaErrores.push(`El código "${codigo.trim()}" ya existe.`);
        if (existeNombre) listaErrores.push(`El nombre "${nombre.trim()}" ya existe.`);

        if (listaErrores.length > 0) {
            setErrores(listaErrores);
            return;
        }

        // Paso 3: Registrar la competencia (luego acá irá el fetch POST a /api/competencias)
        const nueva: Competencia = {
            codigo: codigo.trim(),
            nombre: nombre.trim(),
            descripcion: descripcion.trim(),
        };
        setCompetencias([...competencias, nueva]);
        setErrores([]);
        setCompetenciaCreada(nueva.nombre);
    };

    const handleCargarOtra = () => {
        setCodigo("");
        setNombre("");
        setDescripcion("");
        setErrores([]);
        setCompetenciaCreada(null);
    };

    const handleFinalizar = () => {
        setCompetenciaCreada(null);
        router.push("/");
    };

    return (
        <div className="min-h-screen bg-gray-100 text-gray-900">
            {/* Barra superior Capit@l Humano */}
            <header className="bg-purple-800 text-white px-6 py-4 flex justify-between items-center shadow">
                <span className="font-semibold text-lg">Alta de Competencia</span>
                <span className="font-bold text-xl tracking-wide">Capit@l Humano</span>
            </header>

            <main className="max-w-xl mx-auto mt-10 bg-white p-8 rounded-xl shadow-md">
                <h1 className="text-2xl font-bold mb-6 text-gray-800">
                    Nueva Competencia
                </h1>

                {/* Cartel de errores en posición fija (no tapa campos ni botones) */}
                {errores.length > 0 && (
                    <div className="mb-6 p-4 rounded-lg bg-red-50 border border-red-300 text-red-800">
                        <p className="font-semibold mb-1">Revisá los siguientes errores:</p>
                        <ul className="list-disc list-inside text-sm space-y-1">
                            {errores.map((err, index) => (
                                <li key={index}>{err}</li>
                            ))}
                        </ul>
                    </div>
                )}

                <form onSubmit={handleSubmit} className="space-y-5">
                    <div>
                        <label htmlFor="codigo" className="block text-sm font-medium mb-1">
                            Código *
                        </label>
                        <input
                            id="codigo"
                            type="text"
                            value={codigo}
                            onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                            placeholder="EJ: COMP03"
                            className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-purple-600"
                        />
                    </div>

                    <div>
                        <label htmlFor="nombre" className="block text-sm font-medium mb-1">
                            Nombre *
                        </label>
                        <input
                            id="nombre"
                            type="text"
                            value={nombre}
                            onChange={(e) => setNombre(e.target.value.toUpperCase())}
                            placeholder="EJ: TRABAJO EN EQUIPO"
                            className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-purple-600"
                        />
                    </div>

                    <div>
                        <label htmlFor="descripcion" className="block text-sm font-medium mb-1">
                            Descripción *
                        </label>
                        <textarea
                            id="descripcion"
                            rows={3}
                            value={descripcion}
                            onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                            placeholder="DESCRIPCIÓN DE LA COMPETENCIA"
                            className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-purple-600"
                        />
                    </div>

                    <div className="flex justify-end gap-3 pt-2">
                        <button
                            type="button"
                            onClick={() => router.push("/")}
                            className="px-5 py-2 rounded-lg border border-gray-400 text-gray-700 hover:bg-gray-100"
                        >
                            Cancelar
                        </button>
                        <button
                            type="submit"
                            className="px-5 py-2 rounded-lg bg-blue-900 text-white font-medium hover:bg-blue-800"
                        >
                            Aceptar
                        </button>
                    </div>
                </form>
            </main>

            {/* Modal de confirmación (Pasos 3 a 5) */}
            {competenciaCreada && (
                <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4">
                    <div className="bg-white rounded-xl shadow-lg max-w-md w-full overflow-hidden">
                        <div className="bg-green-700 text-white px-5 py-3 font-semibold">
                            Operación exitosa
                        </div>
                        <div className="p-6">
                            <p className="text-gray-800 mb-6">
                                La competencia <strong>{competenciaCreada}</strong> se ha creado
                                correctamente. ¿Desea cargar otra?
                            </p>
                            <div className="flex justify-end gap-3">
                                <button
                                    type="button"
                                    onClick={handleFinalizar}
                                    className="px-5 py-2 rounded-lg border border-gray-400 text-gray-700 hover:bg-gray-100"
                                >
                                    NO
                                </button>
                                <button
                                    type="button"
                                    onClick={handleCargarOtra}
                                    className="px-5 py-2 rounded-lg bg-blue-900 text-white font-medium hover:bg-blue-800"
                                >
                                    SI
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}