package es.uclm.esi.iso2.parking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import es.uclm.esi.iso2.parking.exception.TicketInvalidoException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de la unidad TicketEstancia (constructor y getDuracionEnMinutos), según
 * los apartados 2, 8 y 9 del documento de diseño del Problema 1.
 * Las decisiones D1 (entrada == null || salida == null) y D2 (salida antes que
 * entrada) se cubren aquí de forma aislada, sin pasar por la calculadora.
 */
@DisplayName("TicketEstancia")
class TicketEstanciaTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.parse("2026-05-10T10:00");

    @Test
    @DisplayName("CP-MCDC-03 (A=1, B=0): entrada nula lanza TicketInvalidoException")
    void entradaNula() {
        TicketInvalidoException ex = assertThrows(TicketInvalidoException.class,
                () -> new TicketEstancia(null, ENTRADA.plusMinutes(20)));
        assertEquals("Las fechas de entrada y salida no pueden ser nulas.", ex.getMessage());
    }

    @Test
    @DisplayName("CP-MCDC-02 (A=0, B=1): salida nula lanza TicketInvalidoException")
    void salidaNula() {
        TicketInvalidoException ex = assertThrows(TicketInvalidoException.class,
                () -> new TicketEstancia(ENTRADA, null));
        assertEquals("Las fechas de entrada y salida no pueden ser nulas.", ex.getMessage());
    }

    @Test
    @DisplayName("Fila 4 de la tabla MC/DC (A=1, B=1): ambas nulas también se rechazan")
    void ambasNulas() {
        assertThrows(TicketInvalidoException.class, () -> new TicketEstancia(null, null));
    }

    @ParameterizedTest(name = "D2 = true: salida {0} min antes de la entrada")
    @CsvSource({"1", "60"}) // S3 y S2 del apartado 4
    @DisplayName("CP-DEC-02 / CP-MCDC-04: salida anterior a la entrada")
    void salidaAnterior(long minutosAntes) {
        TicketInvalidoException ex = assertThrows(TicketInvalidoException.class,
                () -> new TicketEstancia(ENTRADA, ENTRADA.minusMinutes(minutosAntes)));
        assertEquals("La fecha de salida no puede ser anterior a la fecha de entrada.", ex.getMessage());
    }

    @Test
    @DisplayName("CP-MCDC-01 (A=0, B=0, C=0): ticket válido conserva las fechas")
    void ticketValidoConservaFechas() throws TicketInvalidoException {
        LocalDateTime salida = ENTRADA.plusMinutes(20);
        TicketEstancia ticket = new TicketEstancia(ENTRADA, salida);
        assertSame(ENTRADA, ticket.getFechaEntrada());
        assertSame(salida, ticket.getFechaSalida());
    }

    @ParameterizedTest(name = "{0} -> {1} = {2} min")
    @CsvSource({
        "2026-05-10T10:00, 2026-05-10T10:00,    0",     // S4: Δt = 0 (salida igual a entrada)
        "2026-05-10T10:00, 2026-05-10T10:01,    1",     // S5
        "2026-05-10T10:00, 2026-05-10T10:30:59, 30",    // S17: se truncan los segundos
        "2026-05-10T10:00, 2026-05-11T10:00,    1440",  // S15: un día exacto
        "2024-02-28T23:30, 2024-03-01T23:30,    2880",  // año bisiesto (incluye el 29/02)
        "2026-12-31T23:45, 2027-01-01T00:15,    30"     // cambio de año
    })
    @DisplayName("getDuracionEnMinutos devuelve la duración en minutos enteros")
    void duracionEnMinutos(String entrada, String salida, long minutos) throws TicketInvalidoException {
        TicketEstancia ticket = new TicketEstancia(LocalDateTime.parse(entrada), LocalDateTime.parse(salida));
        assertEquals(minutos, ticket.getDuracionEnMinutos());
    }
}
