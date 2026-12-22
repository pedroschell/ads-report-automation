package reportbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PeriodoTest {

    @Test
    void semanaComumVaiDoDiaPrimeiroAteOntem() {
        Periodo periodo = Periodo.para(LocalDate.of(2026, 11, 19));

        assertEquals(LocalDate.of(2026, 11, 1), periodo.inicio());
        assertEquals(LocalDate.of(2026, 11, 18), periodo.fim());
        assertFalse(periodo.fechamento());
    }

    @Test
    void primeiraSemanaDoMesFechaOMesAnterior() {
        Periodo periodo = Periodo.para(LocalDate.of(2026, 12, 3));

        assertEquals(LocalDate.of(2026, 11, 1), periodo.inicio());
        assertEquals(LocalDate.of(2026, 11, 30), periodo.fim());
        assertTrue(periodo.fechamento());
    }

    @Test
    void primeiraSemanaDeJaneiroFechaDezembroDoAnoAnterior() {
        Periodo periodo = Periodo.para(LocalDate.of(2027, 1, 7));

        assertEquals(LocalDate.of(2026, 12, 1), periodo.inicio());
        assertEquals(LocalDate.of(2026, 12, 31), periodo.fim());
    }

    @Test
    void oitavoDiaVoltaAoPeriodoParcial() {
        Periodo periodo = Periodo.para(LocalDate.of(2026, 12, 8));

        assertEquals(LocalDate.of(2026, 12, 7), periodo.fim());
        assertFalse(periodo.fechamento());
    }

    @Test
    void parcialDeslocadoRespeitaMesMaisCurto() {
        Periodo marco = new Periodo(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 30), false);

        Periodo fevereiro = marco.deslocado(-1);

        assertEquals(LocalDate.of(2027, 2, 1), fevereiro.inicio());
        assertEquals(LocalDate.of(2027, 2, 28), fevereiro.fim());
    }

    @Test
    void fechamentoDeslocadoPegaOMesInteiro() {
        Periodo fevereiro = new Periodo(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28), true);

        Periodo janeiro = fevereiro.deslocado(-1);

        assertEquals(LocalDate.of(2027, 1, 31), janeiro.fim());
        assertTrue(janeiro.fechamento());
    }

    @Test
    void rotuloUsaMesPorExtensoEAnoCurto() {
        Periodo periodo = new Periodo(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), true);

        assertEquals("Outubro/26", periodo.rotuloMes());
    }
}
