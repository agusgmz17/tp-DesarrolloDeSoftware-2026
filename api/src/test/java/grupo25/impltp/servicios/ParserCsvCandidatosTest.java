package grupo25.impltp.servicios;

import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.excepciones.ImportacionInvalidaException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserCsvCandidatosTest {

    private static final String ENCABEZADO = "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;"
            + "Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";

    private final ParserCsvCandidatos parser = new ParserCsvCandidatos();

    private List<CandidatoDTO> leer(String texto, Charset charset) {
        return parser.leer(new ByteArrayInputStream(texto.getBytes(charset)));
    }

    private List<CandidatoDTO> leer(String texto) {
        return leer(texto, StandardCharsets.UTF_8);
    }

    @Test
    void leeUnaFilaValida() {
        List<CandidatoDTO> filas = leer(ENCABEZADO
                + "001;Lopez;Héctor;40321569;dni;1990-05-17;h;Argentina;hector@mail.com;Universitario;False\n");

        assertEquals(1, filas.size());
        CandidatoDTO c = filas.get(0);
        assertEquals("001", c.getNroCandidato());
        assertEquals("Héctor", c.getNombre());
        assertEquals("DNI", c.getTipoDocumento());
        assertEquals("H", c.getGenero());
        assertNotNull(c.getFechaNacimiento());
        assertEquals(false, c.getEliminado());
    }

    @Test
    void reconoceLasColumnasPorNombreEnCualquierOrden() {
        List<CandidatoDTO> filas = leer("ELIMINADO;email;escolaridad;nacionalidad;genero;fecha de nacimiento;"
                + "tipo documento;nro documento;nombre;apellido;nro candidato\n"
                + "False;a@b.com;Secundario;Chile;M;2000-01-31;LE;123;Ana;Perez;007\n");

        assertEquals("007", filas.get(0).getNroCandidato());
        assertEquals("Perez", filas.get(0).getApellido());
        assertEquals("LE", filas.get(0).getTipoDocumento());
    }

    @Test
    void aceptaArchivosConBomYEnWindows1252() {
        String fila = "001;Muñoz;Ñandú;40321569;DNI;1990-05-17;H;;;;False\n";

        byte[] conBom = (("\uFEFF" + ENCABEZADO + fila)).getBytes(StandardCharsets.UTF_8);
        assertEquals("Muñoz", parser.leer(new ByteArrayInputStream(conBom)).get(0).getApellido());

        List<CandidatoDTO> excel = leer(ENCABEZADO + fila, Charset.forName("windows-1252"));
        assertEquals("Ñandú", excel.get(0).getNombre());
    }

    @Test
    void respetaLosCamposEntreComillas() {
        List<CandidatoDTO> filas = leer(ENCABEZADO + "001;\"Perez; Gomez\";Ana;1;PP;2000-12-31;M;;;;false\n");

        assertEquals("Perez; Gomez", filas.get(0).getApellido());
    }

    @Test
    void laBajaSoloExigeElNumeroDeCandidato() {
        List<CandidatoDTO> filas = leer(ENCABEZADO + "002;;;;;;;;;;True\n");

        assertEquals(true, filas.get(0).getEliminado());
        assertNull(filas.get(0).getApellido());
    }

    @Test
    void ignoraLasLineasEnBlanco() {
        List<CandidatoDTO> filas = leer(ENCABEZADO + "\n001;A;B;1;DNI;1990-01-01;H;;;;False\n\n");

        assertEquals(1, filas.size());
    }

    @Test
    void informaLasColumnasFaltantes() {
        ImportacionInvalidaException error = assertThrows(ImportacionInvalidaException.class,
                () -> leer("Nro candidato;Apellido;Nombre\n001;A;B\n"));

        assertTrue(error.getMessage().contains("Eliminado"));
        assertTrue(error.getMessage().contains("Email"));
    }

    @Test
    void unArchivoSeparadoPorComasSeInformaComoColumnasFaltantes() {
        assertThrows(ImportacionInvalidaException.class, () -> leer(ENCABEZADO.replace(';', ',')));
    }

    @Test
    void rechazaUnArchivoVacio() {
        ImportacionInvalidaException error = assertThrows(ImportacionInvalidaException.class, () -> leer("  \n\n"));

        assertEquals("El archivo está vacío.", error.getMessage());
    }

    @Test
    void informaCadaFilaInvalidaConSuNumeroYNoDevuelveNada() {
        ImportacionInvalidaException error = assertThrows(ImportacionInvalidaException.class, () -> leer(ENCABEZADO
                + "020;Perez;Ana;1;XXX;1990-13-40;Z;Arg;no-es-mail;;False\n"
                + "021;Ok;Ok;5;DNI;2090-01-01;H;;;;False\n"
                + "022;Bien;Bien;7;DNI;1990-01-01;H;;;;Quizas\n"
                + "023;Valido;Valido;8;DNI;1990-01-01;M;;;;False\n"));

        assertEquals(3, error.getDetalles().size());
        assertTrue(error.getDetalles().get(0).startsWith("Fila 2:"));
        assertTrue(error.getDetalles().get(0).contains("Tipo de documento"));
        assertTrue(error.getDetalles().get(1).contains("no es razonable"));
        assertTrue(error.getDetalles().get(2).contains("Eliminado debe ser True o False"));
    }

    @Test
    void rechazaUnNumeroDeCandidatoRepetido() {
        ImportacionInvalidaException error = assertThrows(ImportacionInvalidaException.class, () -> leer(ENCABEZADO
                + "001;A;B;1;DNI;1990-01-01;H;;;;False\n"
                + "001;C;D;2;DNI;1991-01-01;M;;;;False\n"));

        assertTrue(error.getDetalles().get(0).contains("ya aparece en la fila 2"));
    }
}
