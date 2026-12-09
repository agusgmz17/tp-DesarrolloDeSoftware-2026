import Link from "next/link";

export default function BarraVioleta() {
    return (
        <header className="w-full h-14 bg-[#5B00FF] text-white px-6 flex items-center justify-end shadow-md">
            <Link href="/" className="flex items-center gap-3 hover:opacity-90 transition-opacity">
                <span className="text-xl font-medium tracking-wide">Capit@l Humano</span>
                <img
                    src="/img/logo.png"
                    alt="Logo Capit@l Humano"
                    className="h-9 w-9 object-contain brightness-0 invert"
                />
            </Link>
        </header>
    );
}