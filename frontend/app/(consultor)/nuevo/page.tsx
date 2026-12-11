"use client";

import React, { useState } from "react";

interface CompetenciaItem {
    idCompetencia: number;
    nombreCompetencia: string;
    ponderacionRequerida: number;
}

export default function AltaPuestoPage() {
    const [codigo, setCodigo] = useState("");
    const [nombrePuesto, setNombrePuesto] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [empresa, setEmpresa] = useState("");

    const [idCompetenciaInput, setIdCompetenciaInput] = useState("");
    const [nombreCompetenciaInput, setNombreCompetenciaInput] = useState("");
    const [ponderacionInput, setPonderacionInput] = useState("");
    const [competencias, setCompetencias] = useState<CompetenciaItem[]>([]);

    const [error, setError] = useState<string | null>(null);
    const [mensajeExito, setMensajeExito] = useState<string | null>(null);
    const [enviando, setEnviando] = useState(false);

    const agregarCompetencia = () => {
        setError(null);
        const idNum = Number(idCompetenciaInput);
        const nombreUpper = nombreCompetenciaInput.trim().toUpperCase();
        const pondNum = Number(ponderacionInput);

        if (!idNum || !nombreUpper) {
            setError("Completá el ID y el nombre de la competencia.");
            return;
        }
        if (competencias.some((c) => c.idCompetencia === idNum)) {
            setError("Cada competencia puede existir una sola vez para cada puesto.");
            return;
        }
        if (Number.isNaN(pondNum) || pondNum < 0 || pondNum > 10) {
            setError("Las ponderaciones son valores entre 0 y 10.");
            return;
        }

        setCompetencias((prev) => [
            ...prev,
            {
                idCompetencia: idNum,
                nombreCompetencia: nombreUpper,
                ponderacionRequerida: pondNum,
            },
        ]);
        setIdCompetenciaInput("");
        setNombreCompetenciaInput("");
        setPonderacionInput("");
    };

    const quitarCompetencia = (idCompetencia: number) => {
        setCompetencias((prev) => prev.filter((c) => c.idCompetencia !== idCompetencia));
    };

    const limpiarFormulario = () => {
        setCodigo("");
        setNombrePuesto("");
        setDescripcion("");
        setEmpresa("");
        setCompetencias([]);
        setError(null);
        setMensajeExito(null);
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setError(null);
        setMensajeExito(null);

        if (!codigo.trim() || !nombrePuesto.trim() || !descripcion.trim() || !empresa.trim()) {
            setError("Completá todos los campos obligatorios del puesto.");
            return;
        }
        if (competencias.length === 0) {
            setError("Agregá al menos una competencia con ponderación entre 0 y 10.");
            return;
        }

        setEnviando(true);
        try {
            const baseUrl = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";
            const res = await fetch(`${baseUrl}/api/puestos`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    codigo: codigo.trim().toUpperCase(),
                    nombrePuesto: nombrePuesto.trim().toUpperCase(),
                    descripcion: descripcion.trim().toUpperCase(),
                    empresa: empresa.trim().toUpperCase(),
                    competencias,
                }),
            });

            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                setError(data.message || data.error || "No se pudo crear el puesto.");
                return;
            }

            const nombreFinal = nombrePuesto.trim().toUpperCase();
            setMensajeExito(
                data.mensaje || `El puesto ${nombreFinal} se ha creado correctamente ¿Desea cargar otro?`
            );
        } catch {
            setError("Error de conexión con el servidor.");
        } finally {
            setEnviando(false);
        }
    };

    return (
        <main className="max-w-3xl mx-auto p-6 space-y-6">
            <h1 className="text-2xl font-bold">Alta de Puesto o Función (CU 09)</h1>

            {error && (
                <div role="alert" className="p-3 border border-red-500 bg-red-50 text-red-800 rounded">
                    {error}
                </div>
            )}

            {mensajeExito && (
                <div className="p-4 border border-green-600 bg-green-50 text-green-900 rounded space-y-3">
                    <p className="font-medium">{mensajeExito}</p>
                    <div className="flex gap-3">
                        <button
                            type="button"
                            onClick={limpiarFormulario}
                            className="px-4 py-2 bg-green-700 text-white rounded"
                        >
                            SI
                        </button>
                        <button
                            type="button"
                            onClick={() => setMensajeExito(null)}
                            className="px-4 py-2 border border-gray-400 rounded"
                        >
                            NO
                        </button>
                    </div>
                </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                    <label className="block font-medium">Código</label>
                    <input
                        type="text"
                        value={codigo}
                        onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                        className="w-full border p-2 rounded"
                    />
                </div>

                <div>
                    <label className="block font-medium">Nombre del Puesto</label>
                    <input
                        type="text"
                        value={nombrePuesto}
                        onChange={(e) => setNombrePuesto(e.target.value.toUpperCase())}
                        className="w-full border p-2 rounded"
                    />
                </div>

                <div>
                    <label className="block font-medium">Descripción</label>
                    <textarea
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                        className="w-full border p-2 rounded"
                    />
                </div>

                <div>
                    <label className="block font-medium">Empresa</label>
                    <input
                        type="text"
                        value={empresa}
                        onChange={(e) => setEmpresa(e.target.value.toUpperCase())}
                        className="w-full border p-2 rounded"
                    />
                </div>

                <fieldset className="border p-4 rounded space-y-3">
                    <legend className="font-semibold px-1">Características del Puesto</legend>
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                        <input
                            type="number"
                            placeholder="ID Competencia"
                            value={idCompetenciaInput}
                            onChange={(e) => setIdCompetenciaInput(e.target.value)}
                            className="border p-2 rounded"
                        />
                        <input
                            type="text"
                            placeholder="NOMBRE COMPETENCIA"
                            value={nombreCompetenciaInput}
                            onChange={(e) => setNombreCompetenciaInput(e.target.value.toUpperCase())}
                            className="border p-2 rounded"
                        />
                        <input
                            type="number"
                            step="0.5"
                            min="0"
                            max="10"
                            placeholder="Ponderación (0 - 10)"
                            value={ponderacionInput}
                            onChange={(e) => setPonderacionInput(e.target.value)}
                            className="border p-2 rounded"
                        />
                    </div>
                    <button
                        type="button"
                        onClick={agregarCompetencia}
                        className="px-3 py-1.5 bg-blue-600 text-white rounded"
                    >
                        Agregar competencia
                    </button>

                    {competencias.length > 0 && (
                        <ul className="divide-y border-t pt-2">
                            {competencias.map((c) => (
                                <li key={c.idCompetencia} className="py-2 flex justify-between items-center">
                  <span>
                    {c.nombreCompetencia} (ID: {c.idCompetencia}) — Ponderación:{" "}
                      <strong>{c.ponderacionRequerida}</strong>
                  </span>
                                    <button
                                        type="button"
                                        onClick={() => quitarCompetencia(c.idCompetencia)}
                                        className="text-red-600 text-sm underline"
                                    >
                                        Quitar
                                    </button>
                                </li>
                            ))}
                        </ul>
                    )}
                </fieldset>

                <button
                    type="submit"
                    disabled={enviando}
                    className="px-5 py-2 bg-black text-white rounded disabled:opacity-50"
                >
                    {enviando ? "Guardando..." : "Aceptar"}
                </button>
            </form>
        </main>
    );
}