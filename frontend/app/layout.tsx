import type { Metadata } from "next";
import "./globals.css";
import { AuthProvider } from "@/context/AuthContext";
import BarraSuperior from "@/components/BarraSuperior";

export const metadata: Metadata = {
  title: "Capit@l Humano",
  description: "Gestión de evaluaciones de perfiles",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="es" className="h-full antialiased">
      <body className="flex min-h-full flex-col">
        <AuthProvider>
          <BarraSuperior />
          <main className="mx-auto w-full max-w-3xl flex-1 px-4 py-10">{children}</main>
        </AuthProvider>
      </body>
    </html>
  );
}
