package es.uclm.esi.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uclm.esi.iso2.parking.service.CalculadoraTarifaEstancia;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de la capa de interfaz (ConsolaParking y Main): casos UI-EU-01 a 09
 * (apartado 6) y UI-DEC-01 a 03 (apartado 8) del documento de diseño.
 *
 * <p>Se usa la calculadora real, un Scanner sobre un ByteArrayInputStream y
 * System.out / System.err redirigidos. El Locale se fija a es-ES porque el
 * importe se escribe con String.format sin Locale (apartado 10.2).
 */
@DisplayName("ConsolaParking")
class ConsolaParkingTest {

    private static final String ERROR_FORMATO =
            "Formato de fecha/hora inválido. Use exactamente dd/MM/yyyy HH:mm.";
    private static final String ERROR_ANTERIOR =
            "Error en los datos del ticket: La fecha de salida no puede ser anterior a la fecha de entrada.";

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private PrintStream outOriginal;
    private PrintStream errOriginal;
    private Locale localeOriginal;

    @BeforeEach
    void redirigir() {
        outOriginal = System.out;
        errOriginal = System.err;
        localeOriginal = Locale.getDefault();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
        Locale.setDefault(Locale.forLanguageTag("es-ES"));
    }

    @AfterEach
    void restaurar() {
        System.setOut(outOriginal);
        System.setErr(errOriginal);
        Locale.setDefault(localeOriginal);
    }

    private static Scanner teclado(String... lineas) {
        String texto = String.join("\n", lineas) + "\n";
        return new Scanner(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    private void ejecutar(String... lineas) {
        new ConsolaParking(teclado(lineas), new CalculadoraTarifaEstancia()).iniciar();
    }

    private String salida() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String errores() {
        return err.toString(StandardCharsets.UTF_8);
    }

    private static String importe(String cantidad) {
        return "El importe total de la estancia es: " + cantidad + " €";
    }

    // ------------------------------------------------------------------
    // Each Use de la interfaz (apdo. 6)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Each Use de la interfaz (apdo. 6)")
    class EachUse {

        @ParameterizedTest(name = "{0}: \"{1}\" / \"{2}\" -> {3}")
        @CsvSource(delimiter = '|', value = {
            "UI-EU-01 | 10/05/2026 10:00     | 10/05/2026 12:00 | 4,50",
            "UI-EU-03 | 10/05/2026 10:00     | 10/05/2026 10:30 | 0,00",
            // SMART acepta 24:00 como 11/05/2026 00:00 (Δt = 840 min)
            "UI-EU-05 | 10/05/2026 10:00     | 10/05/2026 24:00 | 20,00",
            // SMART ajusta el 31/02 al 28/02/2026 10:00 (Δt = 102360 min)
            "UI-EU-09 | 31/02/2026 10:00     | 10/05/2026 12:00 | 1426,00"
        })
        void importeCorrecto(String id, String entrada, String salidaTxt, String esperado) {
            ejecutar(entrada, salidaTxt);
            assertTrue(salida().contains(importe(esperado)), id + " -> " + salida());
            assertEquals("", errores(), id);
        }

        @Test
        @DisplayName("UI-EU-08: los espacios sobrantes se eliminan con trim (4,50 €)")
        void espaciosSobrantes() {
            ejecutar("  10/05/2026 10:00  ", "10/05/2026 12:00");
            assertTrue(salida().contains(importe("4,50")), salida());
            assertEquals("", errores());
        }

        @Test
        @DisplayName("UI-EU-02: salida anterior a la entrada muestra el error de ticket")
        void salidaAnterior() {
            ejecutar("10/05/2026 10:00", "10/05/2026 09:00");
            assertEquals(ERROR_ANTERIOR, errores().trim());
            assertTrue(!salida().contains("importe"), salida());
        }

        @ParameterizedTest(name = "{0}: entrada \"{1}\" / salida \"{2}\"")
        @CsvSource(delimiter = '|', value = {
            "UI-EU-04 | 10/05/2026 10:00 | abc",
            "UI-EU-06 | 2026-05-10 10:00 | 10/05/2026 12:00",
            "UI-EU-07 | ''               | 10/05/2026 12:00"
        })
        void formatoInvalido(String id, String entrada, String salidaTxt) {
            ejecutar(entrada, salidaTxt);
            assertEquals(ERROR_FORMATO, errores().trim(), id);
            assertTrue(!salida().contains("importe"), id);
        }
    }

    // ------------------------------------------------------------------
    // Cobertura de decisiones de la interfaz (apdo. 8)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Cobertura de decisiones de la interfaz (apdo. 8)")
    class Decisiones {

        @Test
        @DisplayName("UI-DEC-01: D8 = false, D9 = false (flujo normal)")
        void flujoNormal() {
            ejecutar("10/05/2026 10:00", "10/05/2026 12:00");
            String texto = salida();
            assertTrue(texto.contains("=== SISTEMA DE GESTIÓN DE APARCAMIENTO ==="));
            assertTrue(texto.contains("Introduzca fecha y hora de entrada (dd/MM/yyyy HH:mm): "));
            assertTrue(texto.contains("Introduzca fecha y hora de salida (dd/MM/yyyy HH:mm): "));
            assertTrue(texto.contains(importe("4,50")));
            assertEquals("", errores());
        }

        @Test
        @DisplayName("UI-DEC-02: D8 = true (catch de TicketInvalidoException)")
        void capturaTicketInvalido() {
            ejecutar("10/05/2026 10:00", "10/05/2026 09:00");
            assertEquals(ERROR_ANTERIOR, errores().trim());
        }

        @Test
        @DisplayName("UI-DEC-03: D9 = true (catch de DateTimeParseException); la salida no llega a leerse")
        void capturaFormatoInvalido() {
            ejecutar("2026-05-10 10:00", "10/05/2026 12:00");
            assertEquals(ERROR_FORMATO, errores().trim());
            assertTrue(!salida().contains("Introduzca fecha y hora de salida"),
                    "No debería pedir la salida tras un error en la entrada");
        }
    }

    // ------------------------------------------------------------------
    // Conjetura de errores: defectos detectados (apdo. 4 y 10.2)
    // ------------------------------------------------------------------
    // DEFECTO DETECTADO: DateTimeFormatter.ofPattern usa ResolverStyle.SMART, que
    // acepta fechas inexistentes y las ajusta en silencio (31/02 -> 28/02,
    // 24:00 -> 00:00 del día siguiente). Lo esperado es rechazarlas con el mensaje
    // de formato inválido. Los casos UI-EU-05 y UI-EU-09 comprueban el
    // comportamiento actual; estos dos tests, el esperado. Se dejan deshabilitados
    // para no modificar src/main en la rama hotfix. Arreglo comprobado: usar el patrón
    // "dd/MM/uuuu HH:mm" con .withResolverStyle(ResolverStyle.STRICT). Al aplicarlo hay
    // que quitar @Disabled aquí y cambiar el resultado esperado de UI-EU-05 y UI-EU-09
    // (pasan a dar el error de formato).
    @Nested
    @DisplayName("Conjetura de errores: defectos detectados")
    class Defectos {

        @Test
        @Disabled("Defecto: la consola acepta el 31/02/2026 y lo ajusta al 28/02 (ver informe de la wiki)")
        @DisplayName("UE5 \"31/02/2026 10:00\" debería rechazarse como fecha inválida")
        void diaInexistente_deberiaRechazarse() {
            ejecutar("31/02/2026 10:00", "10/05/2026 12:00");
            assertEquals(ERROR_FORMATO, errores().trim());
            assertTrue(!salida().contains("importe"), salida());
        }

        @Test
        @Disabled("Defecto: la consola acepta la hora 24:00 como las 00:00 del día siguiente (ver informe de la wiki)")
        @DisplayName("US5 \"10/05/2026 24:00\" debería rechazarse como hora inválida")
        void hora24_deberiaRechazarse() {
            ejecutar("10/05/2026 10:00", "10/05/2026 24:00");
            assertEquals(ERROR_FORMATO, errores().trim());
            assertTrue(!salida().contains("importe"), salida());
        }
    }

    // ------------------------------------------------------------------
    // Métodos públicos auxiliares y Main
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("leerFechaHora, mensajes y Main")
    class Auxiliares {

        @Test
        @DisplayName("leerFechaHora muestra el mensaje y convierte el texto en fecha")
        void leerFechaHoraValida() {
            ConsolaParking consola = new ConsolaParking(teclado("10/05/2026 10:00"), new CalculadoraTarifaEstancia());
            assertEquals(LocalDateTime.of(2026, 5, 10, 10, 0), consola.leerFechaHora("Fecha: "));
            assertEquals("Fecha: ", salida());
        }

        @Test
        @DisplayName("leerFechaHora propaga DateTimeParseException con formato incorrecto")
        void leerFechaHoraInvalida() {
            ConsolaParking consola = new ConsolaParking(teclado("abc"), new CalculadoraTarifaEstancia());
            assertThrows(DateTimeParseException.class, () -> consola.leerFechaHora("Fecha: "));
        }

        @Test
        @DisplayName("mostrarMensaje escribe en System.out y mostrarError en System.err")
        void mensajesPorCanalCorrecto() {
            ConsolaParking consola = new ConsolaParking(teclado(""), new CalculadoraTarifaEstancia());
            consola.mostrarMensaje("hola");
            consola.mostrarError("fallo");
            assertEquals("hola", salida().trim());
            assertEquals("fallo", errores().trim());
        }

        @Test
        @DisplayName("Main arranca la consola leyendo de System.in")
        void mainLeeDeSystemIn() {
            java.io.InputStream inOriginal = System.in;
            try {
                System.setIn(new ByteArrayInputStream(
                        "10/05/2026 10:00\n10/05/2026 12:00\n".getBytes(StandardCharsets.UTF_8)));
                Main.main(new String[0]);
            } finally {
                System.setIn(inOriginal);
            }
            assertTrue(salida().contains(importe("4,50")), salida());
        }
    }
}
