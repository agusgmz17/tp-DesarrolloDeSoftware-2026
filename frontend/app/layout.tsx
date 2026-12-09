import type { Metadata } from "next";
import "./globals.css";
import BarraVioleta from "./components/BarraVioleta";

export const metadata: Metadata = {
  title: "Capit@l Humano",
  description: "Sistema de Gestión de Evaluaciones de Perfiles",
};

export default function RootLayout({
                                     children,
                                   }: Readonly<{
  children: React.ReactNode;
}>) {
  return (
      <html lang="es">
      <body className="min-h-screen bg-[#F7F7F7] text-gray-900 antialiased">
      <BarraVioleta />
      {children}
      </body>
      </html>
  );
}