package reportbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import reportbot.MetaClient.Campanha;

class RelatorioTest {

    private static final Periodo NOVEMBRO =
            new Periodo(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 18), false);

    private static final List<ReportProperties.Grupo> GRUPOS = List.of(
            new ReportProperties.Grupo("Produto A", List.of("Produto A")),
            new ReportProperties.Grupo("Produto A Premium", List.of("Produto A Premium")));

    @Test
    void campanhaEntraNoGrupoDoFiltroMaisLongo() {
        List<Campanha> campanhas = List.of(new Campanha("Produto A Premium - Leads", 100, 5));

        Map<String, List<Campanha>> grupos = Relatorio.agrupar(campanhas, GRUPOS);

        assertEquals(List.of("Produto A Premium"), new ArrayList<>(grupos.keySet()));
    }

    @Test
    void campanhaSemGrupoVaiParaOutras() {
        List<Campanha> campanhas = List.of(new Campanha("Institucional", 100, 0));

        Map<String, List<Campanha>> grupos = Relatorio.agrupar(campanhas, GRUPOS);

        assertEquals(List.of("Outras campanhas"), new ArrayList<>(grupos.keySet()));
    }

    @Test
    void campanhaSemInvestimentoFicaDeFora() {
        List<Campanha> campanhas = List.of(new Campanha("Produto A", 0, 3));

        Map<String, List<Campanha>> grupos = Relatorio.agrupar(campanhas, GRUPOS);

        assertTrue(grupos.isEmpty());
    }

    @Test
    void campanhasSaemDaMaiorVerbaParaAMenor() {
        List<Campanha> campanhas = List.of(
                new Campanha("Produto A - menor", 50, 1),
                new Campanha("Produto A - maior", 200, 1));

        List<Campanha> lista = Relatorio.agrupar(campanhas, GRUPOS).get("Produto A");

        assertEquals("Produto A - maior", lista.get(0).nome());
        assertEquals("Produto A - menor", lista.get(1).nome());
    }

    @Test
    void mensagemSomaOGrupoEFormataEmReais() {
        List<Campanha> campanhas = List.of(
                new Campanha("Produto A - busca", 1500.40, 10),
                new Campanha("Produto A - feed", 500, 1));

        String texto = mensagem(campanhas, null, Double.NaN);

        assertTrue(texto.contains("*Produto A* - R$ 2.000 - 11 leads\n"));
        assertTrue(texto.contains("* Produto A - feed: R$ 500 - 1 lead\n"));
        assertTrue(texto.contains("• *Google Ads* : R$ 1.234,50\n"));
    }

    @Test
    void contaExtraApareceComOTituloConfigurado() {
        String texto = mensagem(List.of(), "Produto C", 5800);

        assertTrue(texto.contains("*Produto C*:\n     • Novembro/26: R$ 5,8k\n"));
        assertTrue(texto.contains("     • Outubro/26: R$ 6k\n"));
        assertTrue(texto.contains("     • Novembro/25: R$ 834\n"));
    }

    @Test
    void contaExtraFicaAntesDeOutrasCampanhas() {
        List<Campanha> campanhas = List.of(new Campanha("Institucional", 100, 0));

        String texto = mensagem(campanhas, "Produto C", 5800);

        assertTrue(texto.indexOf("*Produto C*") < texto.indexOf("*Outras campanhas*"));
        assertEquals(texto.indexOf("*Produto C*"), texto.lastIndexOf("*Produto C*"));
    }

    @Test
    void semContaExtraOBlocoNaoAparece() {
        List<Campanha> campanhas = List.of(new Campanha("Institucional", 100, 0));

        String texto = mensagem(campanhas, null, Double.NaN);

        assertFalse(texto.contains("null"));
        assertFalse(texto.contains("não configurada"));
    }

    @Test
    void contaExtraSemDadosAvisaQueFaltaConfigurar() {
        String texto = mensagem(List.of(), "Produto C", Double.NaN);

        assertTrue(texto.contains("*Produto C*:\n     • (conta ainda não configurada no bot)\n"));
    }

    @Test
    void nomeCurtoTiraONomeTecnicoDaCampanha() {
        assertEquals("Time SDR", Relatorio.nomeCurto("pareto.in.fba.convs{Time SDR} - Advantage+"));
        assertEquals("Campanha simples", Relatorio.nomeCurto("Campanha simples"));
    }

    private static String mensagem(List<Campanha> campanhas, String tituloContaExtra, double extraAtual) {
        Map<String, List<Campanha>> grupos = Relatorio.agrupar(campanhas, GRUPOS);
        return Relatorio.mensagem(grupos, Map.of(), 1234.5, Map.of(), NOVEMBRO,
                tituloContaExtra, extraAtual, 6000, 834);
    }
}
