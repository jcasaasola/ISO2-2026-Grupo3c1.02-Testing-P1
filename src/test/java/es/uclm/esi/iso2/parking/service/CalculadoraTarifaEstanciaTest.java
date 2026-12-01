package es.uclm.esi.iso2.parking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uclm.esi.iso2.parking.exception.TicketInvalidoException;
import es.uclm.esi.iso2.parking.model.TicketEstancia;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de CalculadoraTarifaEstancia según el documento de diseño de casos de
 * prueba del Problema 1 (Paso 2, Pareja 2).
 *
 * <p>Cada caso lleva el identificador del documento (CP-EU-xx, PW-xx, CP-DEC-xx,
 * CP-MCDC-xx). En los CSV, "null" es una fecha nula y "EXC" indica que se espera
 * TicketInvalidoException. La vía "e.s" llama a calcularCoste(entrada, salida) y
 * la vía "ticket" construye antes el TicketEstancia y llama a calcularCoste(ticket).
 */
@DisplayName("CalculadoraTarifaEstancia")
class CalculadoraTarifaEstanciaTest {

    /** Margen para comparar importes en double (apartado 10.2 del documento). */
    private static final double DELTA = 0.001;

    private ICalculadoraTarifa calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraTarifaEstancia();
    }

    private static LocalDateTime fecha(String texto) {
        return "null".equals(texto) ? null : LocalDateTime.parse(texto);
    }

    /** Ejecuta un caso por la vía indicada y comprueba el importe o la excepción. */
    private void comprobar(String id, String via, String entrada, String salida, String esperado) {
        LocalDateTime e = fecha(entrada);
        LocalDateTime s = fecha(salida);
        if ("EXC".equals(esperado)) {
            assertThrows(TicketInvalidoException.class, () -> calcular(via, e, s), id);
        } else {
            try {
                assertEquals(Double.parseDouble(esperado), calcular(via, e, s), DELTA, id);
            } catch (TicketInvalidoException ex) {
                throw new AssertionError(id + ": excepción inesperada: " + ex.getMessage(), ex);
            }
        }
    }

    private double calcular(String via, LocalDateTime e, LocalDateTime s) throws TicketInvalidoException {
        if ("ticket".equals(via)) {
            return calculadora.calcularCoste(new TicketEstancia(e, s));
        }
        return calculadora.calcularCoste(e, s);
    }

    // ------------------------------------------------------------------
    // Apartado 6: Each Use (CP-EU-01 a CP-EU-25)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Each Use (apdo. 6)")
    class EachUse {

        @ParameterizedTest(name = "{0}: {2} -> {3} = {4}")
        @CsvSource({
            "CP-EU-01, e.s,    2026-05-10T10:00, null,                EXC",
            "CP-EU-02, e.s,    null,             2026-05-10T10:15,    EXC",
            "CP-EU-03, e.s,    2026-05-10T10:00, 2026-05-10T09:00,    EXC",
            "CP-EU-04, e.s,    2026-05-10T10:00, 2026-05-10T09:59,    EXC",
            "CP-EU-05, e.s,    2026-05-10T10:00, 2026-05-10T10:00,    0.00",
            "CP-EU-06, e.s,    2026-05-10T10:00, 2026-05-10T10:01,    0.00",
            "CP-EU-07, e.s,    2026-05-10T10:00, 2026-05-10T10:15,    0.00",
            "CP-EU-08, e.s,    2026-05-10T10:00, 2026-05-10T10:29,    0.00",
            "CP-EU-09, e.s,    2026-05-10T10:00, 2026-05-10T10:30,    0.00",
            "CP-EU-10, e.s,    2026-05-10T10:00, 2026-05-10T10:31,    0.05",
            "CP-EU-11, e.s,    2026-05-10T10:00, 2026-05-10T12:00,    4.50",
            "CP-EU-12, e.s,    2026-05-10T10:00, 2026-05-10T17:09,    19.95",
            "CP-EU-13, e.s,    2026-05-10T10:00, 2026-05-10T17:10,    20.00",
            "CP-EU-14, e.s,    2026-05-10T10:00, 2026-05-10T17:11,    20.00",
            "CP-EU-15, e.s,    2026-05-10T10:00, 2026-05-11T09:59,    20.00",
            "CP-EU-16, e.s,    2024-02-28T23:30, 2024-02-29T23:30,    20.00",
            "CP-EU-17, e.s,    2026-12-31T23:45, 2027-01-02T00:45,    23.00",
            "CP-EU-18, e.s,    2026-05-10T10:00, 2026-05-10T10:30:59, 0.00",
            "CP-EU-19, e.s,    2026-05-10T10:00, 2026-05-11T01:00,    20.00",
            "CP-EU-20, e.s,    2026-05-10T10:00, 2026-05-11T10:01,    20.05",
            "CP-EU-21, e.s,    2026-05-10T10:00, 2026-05-11T16:39,    39.95",
            "CP-EU-22, e.s,    2026-05-10T10:00, 2026-05-11T16:41,    40.00",
            "CP-EU-23, e.s,    2024-02-28T23:30, 2024-03-02T01:30,    46.00",
            "CP-EU-24, ticket, 2026-05-10T10:00, 2026-05-10T12:00,    4.50"
        })
        void casosEachUse(String id, String via, String entrada, String salida, String esperado) {
            comprobar(id, via, entrada, salida, esperado);
        }

        @Test
        @DisplayName("CP-EU-25: calcularCoste(ticket = null) lanza TicketInvalidoException")
        void ticketNulo() {
            TicketInvalidoException ex = assertThrows(TicketInvalidoException.class,
                    () -> calculadora.calcularCoste((TicketEstancia) null));
            assertEquals("El ticket de estancia no puede ser nulo.", ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Apartado 7: Pairwise (PW-01 a PW-89)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Pairwise (apdo. 7)")
    class Pairwise {

        @ParameterizedTest(name = "{0} [{1}]: {2} -> {3} = {4}")
        @CsvSource({
            // E1 = 2026-05-10 10:00
            "PW-01, e.s,    2026-05-10T10:00, null,                EXC",
            "PW-02, e.s,    2026-05-10T10:00, 2026-05-10T09:00,    EXC",
            "PW-03, e.s,    2026-05-10T10:00, 2026-05-10T09:59,    EXC",
            "PW-04, ticket, 2026-05-10T10:00, 2026-05-10T10:00,    0.00",
            "PW-05, e.s,    2026-05-10T10:00, 2026-05-10T10:01,    0.00",
            "PW-06, e.s,    2026-05-10T10:00, 2026-05-10T10:15,    0.00",
            "PW-07, ticket, 2026-05-10T10:00, 2026-05-10T10:29,    0.00",
            "PW-08, e.s,    2026-05-10T10:00, 2026-05-10T10:30,    0.00",
            "PW-09, e.s,    2026-05-10T10:00, 2026-05-10T10:31,    0.05",
            "PW-10, ticket, 2026-05-10T10:00, 2026-05-10T12:00,    4.50",
            "PW-11, e.s,    2026-05-10T10:00, 2026-05-10T17:09,    19.95",
            "PW-12, e.s,    2026-05-10T10:00, 2026-05-10T17:10,    20.00",
            "PW-13, ticket, 2026-05-10T10:00, 2026-05-10T17:11,    20.00",
            "PW-14, e.s,    2026-05-10T10:00, 2026-05-11T09:59,    20.00",
            "PW-15, e.s,    2026-05-10T10:00, 2026-05-11T10:00,    20.00",
            "PW-16, ticket, 2026-05-10T10:00, 2026-05-11T11:00,    23.00",
            "PW-17, e.s,    2026-05-10T10:00, 2026-05-10T10:30:59, 0.00",
            "PW-18, e.s,    2026-05-10T10:00, 2026-05-11T01:00,    20.00",
            "PW-19, ticket, 2026-05-10T10:00, 2026-05-11T10:01,    20.05",
            "PW-20, e.s,    2026-05-10T10:00, 2026-05-11T16:39,    39.95",
            "PW-21, e.s,    2026-05-10T10:00, 2026-05-11T16:41,    40.00",
            "PW-22, ticket, 2026-05-10T10:00, 2026-05-12T12:00,    46.00",
            // E2 = null
            "PW-23, e.s,    null,             null,                EXC",
            "PW-24, e.s,    null,             2026-05-10T09:00,    EXC",
            "PW-25, e.s,    null,             2026-05-10T09:59,    EXC",
            "PW-26, e.s,    null,             2026-05-10T10:00,    EXC",
            "PW-27, e.s,    null,             2026-05-10T10:01,    EXC",
            "PW-28, e.s,    null,             2026-05-10T10:15,    EXC",
            "PW-29, e.s,    null,             2026-05-10T10:29,    EXC",
            "PW-30, e.s,    null,             2026-05-10T10:30,    EXC",
            "PW-31, e.s,    null,             2026-05-10T10:31,    EXC",
            "PW-32, e.s,    null,             2026-05-10T12:00,    EXC",
            "PW-33, e.s,    null,             2026-05-10T17:09,    EXC",
            "PW-34, e.s,    null,             2026-05-10T17:10,    EXC",
            "PW-35, e.s,    null,             2026-05-10T17:11,    EXC",
            "PW-36, e.s,    null,             2026-05-11T09:59,    EXC",
            "PW-37, e.s,    null,             2026-05-11T10:00,    EXC",
            "PW-38, e.s,    null,             2026-05-11T11:00,    EXC",
            "PW-39, e.s,    null,             2026-05-10T10:30:59, EXC",
            "PW-40, e.s,    null,             2026-05-11T01:00,    EXC",
            "PW-41, e.s,    null,             2026-05-11T10:01,    EXC",
            "PW-42, e.s,    null,             2026-05-11T16:39,    EXC",
            "PW-43, e.s,    null,             2026-05-11T16:41,    EXC",
            "PW-44, e.s,    null,             2026-05-12T12:00,    EXC",
            // E3 = 2024-02-28 23:30 (año bisiesto)
            "PW-45, e.s,    2024-02-28T23:30, null,                EXC",
            "PW-46, e.s,    2024-02-28T23:30, 2024-02-28T22:30,    EXC",
            "PW-47, e.s,    2024-02-28T23:30, 2024-02-28T23:29,    EXC",
            "PW-48, e.s,    2024-02-28T23:30, 2024-02-28T23:30,    0.00",
            "PW-49, ticket, 2024-02-28T23:30, 2024-02-28T23:31,    0.00",
            "PW-50, e.s,    2024-02-28T23:30, 2024-02-28T23:45,    0.00",
            "PW-51, e.s,    2024-02-28T23:30, 2024-02-28T23:59,    0.00",
            "PW-52, ticket, 2024-02-28T23:30, 2024-02-29T00:00,    0.00",
            "PW-53, e.s,    2024-02-28T23:30, 2024-02-29T00:01,    0.05",
            "PW-54, e.s,    2024-02-28T23:30, 2024-02-29T01:30,    4.50",
            "PW-55, ticket, 2024-02-28T23:30, 2024-02-29T06:39,    19.95",
            "PW-56, e.s,    2024-02-28T23:30, 2024-02-29T06:40,    20.00",
            "PW-57, e.s,    2024-02-28T23:30, 2024-02-29T06:41,    20.00",
            "PW-58, ticket, 2024-02-28T23:30, 2024-02-29T23:29,    20.00",
            "PW-59, e.s,    2024-02-28T23:30, 2024-02-29T23:30,    20.00",
            "PW-60, e.s,    2024-02-28T23:30, 2024-03-01T00:30,    23.00",
            "PW-61, ticket, 2024-02-28T23:30, 2024-02-29T00:00:59, 0.00",
            "PW-62, e.s,    2024-02-28T23:30, 2024-02-29T14:30,    20.00",
            "PW-63, e.s,    2024-02-28T23:30, 2024-02-29T23:31,    20.05",
            "PW-64, ticket, 2024-02-28T23:30, 2024-03-01T06:09,    39.95",
            "PW-65, e.s,    2024-02-28T23:30, 2024-03-01T06:11,    40.00",
            "PW-66, e.s,    2024-02-28T23:30, 2024-03-02T01:30,    46.00",
            // E4 = 2026-12-31 23:45 (cambio de año)
            "PW-67, e.s,    2026-12-31T23:45, null,                EXC",
            "PW-68, e.s,    2026-12-31T23:45, 2026-12-31T22:45,    EXC",
            "PW-69, e.s,    2026-12-31T23:45, 2026-12-31T23:44,    EXC",
            "PW-70, e.s,    2026-12-31T23:45, 2026-12-31T23:45,    0.00",
            "PW-71, e.s,    2026-12-31T23:45, 2026-12-31T23:46,    0.00",
            "PW-72, ticket, 2026-12-31T23:45, 2027-01-01T00:00,    0.00",
            "PW-73, e.s,    2026-12-31T23:45, 2027-01-01T00:14,    0.00",
            "PW-74, e.s,    2026-12-31T23:45, 2027-01-01T00:15,    0.00",
            "PW-75, ticket, 2026-12-31T23:45, 2027-01-01T00:16,    0.05",
            "PW-76, e.s,    2026-12-31T23:45, 2027-01-01T01:45,    4.50",
            "PW-77, e.s,    2026-12-31T23:45, 2027-01-01T06:54,    19.95",
            "PW-78, ticket, 2026-12-31T23:45, 2027-01-01T06:55,    20.00",
            "PW-79, e.s,    2026-12-31T23:45, 2027-01-01T06:56,    20.00",
            "PW-80, e.s,    2026-12-31T23:45, 2027-01-01T23:44,    20.00",
            "PW-81, ticket, 2026-12-31T23:45, 2027-01-01T23:45,    20.00",
            "PW-82, e.s,    2026-12-31T23:45, 2027-01-02T00:45,    23.00",
            "PW-83, e.s,    2026-12-31T23:45, 2027-01-01T00:15:59, 0.00",
            "PW-84, ticket, 2026-12-31T23:45, 2027-01-01T14:45,    20.00",
            "PW-85, e.s,    2026-12-31T23:45, 2027-01-01T23:46,    20.05",
            "PW-86, e.s,    2026-12-31T23:45, 2027-01-02T06:24,    39.95",
            "PW-87, ticket, 2026-12-31T23:45, 2027-01-02T06:26,    40.00",
            "PW-88, e.s,    2026-12-31T23:45, 2027-01-03T01:45,    46.00"
        })
        void casosPairwise(String id, String via, String entrada, String salida, String esperado) {
            comprobar(id, via, entrada, salida, esperado);
        }

        @Test
        @DisplayName("PW-89: calcularCoste(ticket = null) lanza TicketInvalidoException")
        void ticketNulo() {
            assertThrows(TicketInvalidoException.class,
                    () -> calculadora.calcularCoste((TicketEstancia) null));
        }
    }

    // ------------------------------------------------------------------
    // Apartado 8: Cobertura de decisiones (CP-DEC-01 a CP-DEC-08)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Cobertura de decisiones (apdo. 8)")
    class Decisiones {

        @ParameterizedTest(name = "{0}: {2} -> {3} = {4}")
        @CsvSource({
            "CP-DEC-01, e.s, null,             2026-05-10T10:00, EXC",   // D1 = true
            "CP-DEC-02, e.s, 2026-05-10T10:00, 2026-05-10T09:00, EXC",   // D1 = false, D2 = true
            "CP-DEC-04, e.s, 2026-05-10T10:00, 2026-05-10T10:20, 0.00",  // D2, D3 = false, D4 = true
            "CP-DEC-05, e.s, 2026-05-10T10:00, 2026-05-10T11:00, 1.50",  // D4 = false, D5 = true, D6 = false
            "CP-DEC-06, e.s, 2026-05-10T10:00, 2026-05-11T11:00, 23.00", // D5 = false, D7 = false
            "CP-DEC-07, e.s, 2026-05-10T10:00, 2026-05-10T17:11, 20.00", // D6 = true (tope intradía)
            "CP-DEC-08, e.s, 2026-05-10T10:00, 2026-05-11T16:41, 40.00"  // D7 = true (tope multidía)
        })
        void casosDecisiones(String id, String via, String entrada, String salida, String esperado) {
            comprobar(id, via, entrada, salida, esperado);
        }

        @Test
        @DisplayName("CP-DEC-03: D3 = true, calcularCoste((TicketEstancia) null)")
        void ticketNulo() {
            assertThrows(TicketInvalidoException.class,
                    () -> calculadora.calcularCoste((TicketEstancia) null));
        }
    }

    // ------------------------------------------------------------------
    // Apartado 9: MC/DC (CP-MCDC-01 a CP-MCDC-09)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("MC/DC (apdo. 9)")
    class McDc {

        @ParameterizedTest(name = "{0}: {2} -> {3} = {4}")
        @CsvSource({
            "CP-MCDC-01, e.s,    2026-05-10T10:00, 2026-05-10T10:20, 0.00",  // A=0, B=0, C=0, D=0, E=1
            "CP-MCDC-02, e.s,    2026-05-10T10:00, null,             EXC",   // B=1
            "CP-MCDC-03, e.s,    null,             2026-05-10T10:20, EXC",   // A=1
            "CP-MCDC-04, e.s,    2026-05-10T10:00, 2026-05-10T09:59, EXC",   // C=1
            "CP-MCDC-06, ticket, 2026-05-10T10:00, 2026-05-10T11:00, 1.50",  // E=0, F=1, G=0
            "CP-MCDC-07, ticket, 2026-05-10T10:00, 2026-05-11T11:00, 23.00", // E=0, F=0, H=0
            "CP-MCDC-08, ticket, 2026-05-10T10:00, 2026-05-10T17:11, 20.00", // G=1
            "CP-MCDC-09, ticket, 2026-05-10T10:00, 2026-05-11T16:41, 40.00"  // H=1
        })
        void casosMcDc(String id, String via, String entrada, String salida, String esperado) {
            comprobar(id, via, entrada, salida, esperado);
        }

        @Test
        @DisplayName("CP-MCDC-05: D=1, ticket nulo")
        void ticketNulo() {
            assertThrows(TicketInvalidoException.class,
                    () -> calculadora.calcularCoste((TicketEstancia) null));
        }
    }

    // ------------------------------------------------------------------
    // Comprobaciones complementarias
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Comprobaciones complementarias")
    class Complementarias {

        @Test
        @DisplayName("Las constantes del dominio coinciden con el enunciado (apdo. 3.3)")
        void constantesDelDominio() {
            assertEquals(30, CalculadoraTarifaEstancia.MINUTOS_GRATIS);
            assertEquals(0.05, CalculadoraTarifaEstancia.PRECIO_POR_MINUTO, DELTA);
            assertEquals(20.00, CalculadoraTarifaEstancia.TOPE_MAXIMO_DIARIO, DELTA);
            assertEquals(1440, CalculadoraTarifaEstancia.MINUTOS_POR_DIA);
        }

        @Test
        @DisplayName("Las dos vías (e, s) y (ticket) dan el mismo importe")
        void ambasViasCoinciden() throws TicketInvalidoException {
            LocalDateTime e = LocalDateTime.parse("2026-05-10T10:00");
            LocalDateTime s = LocalDateTime.parse("2026-05-11T16:39");
            assertEquals(calculadora.calcularCoste(e, s),
                    calculadora.calcularCoste(new TicketEstancia(e, s)), DELTA);
        }

        @Test
        @DisplayName("El importe siempre tiene como mucho dos decimales (redondeo HALF_UP)")
        void importeConDosDecimales() throws TicketInvalidoException {
            LocalDateTime e = LocalDateTime.parse("2026-05-10T10:00");
            double importe = calculadora.calcularCoste(e, e.plusMinutes(97));
            assertEquals(3.35, importe, DELTA);
            assertTrue(Math.abs(importe * 100 - Math.round(importe * 100)) < 1e-9);
        }
    }
}
