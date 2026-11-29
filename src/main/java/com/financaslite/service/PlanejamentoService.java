package com.financaslite.service;

import com.financaslite.dto.InvestimentoResponse;
import com.financaslite.dto.PlanejamentoRendaResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Requisitos 3.7 e 3.8: regra 50/30/20 e recomendação de investimentos. */
@Service
@Transactional(readOnly = true)
public class PlanejamentoService {

    private static final int PERC_NECESSIDADES = 50;
    private static final int PERC_DESEJOS = 30;
    private static final int PERC_INVESTIMENTOS = 20;
    private static final int MESES_RESERVA = 6;
    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final JdbcTemplate jdbc;
    private final UsuarioService usuarioService;

    public PlanejamentoService(JdbcTemplate jdbc, UsuarioService usuarioService) {
        this.jdbc = jdbc;
        this.usuarioService = usuarioService;
    }

    /** Divide o salário líquido em 50/30/20 e mostra quanto foi gasto em cada grupo no mês. */
    public PlanejamentoRendaResponse renda(Integer usuarioId, Integer ano, Integer mes) {
        BigDecimal salario = usuarioService.obter(usuarioId).getRendaMensal();
        String sql = "SELECT "
            + "COALESCE(SUM(CASE WHEN t.tipo = 'RECEITA' AND t.recorrente = TRUE THEN t.valor END), 0), "
            + "COALESCE(SUM(CASE WHEN t.tipo = 'RECEITA' AND t.recorrente = FALSE THEN t.valor END), 0), "
            + "COALESCE(SUM(CASE WHEN t.tipo = 'DESPESA' AND c.grupo = 'NECESSIDADE' THEN t.valor END), 0), "
            + "COALESCE(SUM(CASE WHEN t.tipo = 'DESPESA' AND c.grupo = 'DESEJO' THEN t.valor END), 0), "
            + "COALESCE(SUM(CASE WHEN t.tipo = 'DESPESA' AND c.grupo = 'INVESTIMENTO' THEN t.valor END), 0) "
            + "FROM transacao t LEFT JOIN categoria c ON c.id = t.categoria_id "
            + "WHERE t.usuario_id = ? AND t.excluida_em IS NULL "
            + "AND YEAR(t.data_transacao) = ? AND MONTH(t.data_transacao) = ?";

        return jdbc.queryForObject(sql, (rs, i) -> new PlanejamentoRendaResponse(
                ano, mes, salario,
                rs.getBigDecimal(1), rs.getBigDecimal(2),
                faixa(salario, PERC_NECESSIDADES, rs.getBigDecimal(3)),
                faixa(salario, PERC_DESEJOS, rs.getBigDecimal(4)),
                faixa(salario, PERC_INVESTIMENTOS, rs.getBigDecimal(5))),
            usuarioId, ano, mes);
    }

    /**
     * Investimento mínimo = 20% da renda. Reserva ideal = 6 x média mensal das
     * despesas de consumo, excluindo Investimentos e Bens. Patrimônio registrado
     * soma aplicações financeiras e aquisições de bens, sem tratá-los como reserva.
     */
    public InvestimentoResponse investimentos(Integer usuarioId) {
        BigDecimal salario = usuarioService.obter(usuarioId).getRendaMensal();
        BigDecimal investimentoMensal = salario.multiply(BigDecimal.valueOf(PERC_INVESTIMENTOS))
            .divide(CEM, 2, RoundingMode.HALF_UP);

        // A reserva considera somente despesas de consumo. Aplicações financeiras e
        // aquisições de bens não aumentam o custo de vida usado como referência.
        BigDecimal despesaMedia = jdbc.queryForObject(
            "SELECT COALESCE(AVG(COALESCE(m.total_despesas, 0)), 0) FROM ("
                + "SELECT DISTINCT YEAR(data_transacao) AS ano, MONTH(data_transacao) AS mes "
                + "FROM transacao WHERE usuario_id = ? AND excluida_em IS NULL"
                + ") meses LEFT JOIN ("
                + "SELECT YEAR(t.data_transacao) AS ano, MONTH(t.data_transacao) AS mes, "
                + "SUM(t.valor) AS total_despesas "
                + "FROM transacao t LEFT JOIN categoria c ON c.id = t.categoria_id "
                + "WHERE t.usuario_id = ? AND t.tipo = 'DESPESA' AND t.excluida_em IS NULL "
                + "AND COALESCE(LOWER(TRIM(c.nome)), '') NOT IN ('investimentos', 'bens') "
                + "GROUP BY YEAR(t.data_transacao), MONTH(t.data_transacao)"
                + ") m ON m.ano = meses.ano AND m.mes = meses.mes",
            BigDecimal.class, usuarioId, usuarioId).setScale(2, RoundingMode.HALF_UP);
        BigDecimal reserva = despesaMedia.multiply(BigDecimal.valueOf(MESES_RESERVA));

        List<InvestimentoResponse.PatrimonioMes> evolucao = evolucaoPatrimonio(usuarioId);
        BigDecimal patrimonio = evolucao.isEmpty()
            ? BigDecimal.ZERO : evolucao.get(evolucao.size() - 1).acumulado();

        // Patrimônio registrado não é automaticamente reserva de emergência:
        // bens podem não ter liquidez e investimentos podem ter risco/prazo de resgate.
        BigDecimal falta = reserva;
        Integer meses = investimentoMensal.signum() > 0
            ? falta.divide(investimentoMensal, 0, RoundingMode.CEILING).intValue() : null;

        List<InvestimentoResponse.MetaSugerida> metas = new ArrayList<>();
        if (reserva.signum() > 0) {
            metas.add(new InvestimentoResponse.MetaSugerida(
                "Reserva de emergência", reserva, investimentoMensal, meses));
        }

        return new InvestimentoResponse(salario, PERC_INVESTIMENTOS, investimentoMensal, despesaMedia, reserva,
            patrimonio, meses, insight(investimentoMensal, reserva, falta, meses), evolucao, metas);
    }

    // ------------------------------------------------------------------

    private record Mensal(int ano, int mes, BigDecimal investido, BigDecimal bens) {
    }

    private List<InvestimentoResponse.PatrimonioMes> evolucaoPatrimonio(Integer usuarioId) {
        List<Mensal> mensais = jdbc.query(
            "SELECT YEAR(t.data_transacao), MONTH(t.data_transacao), "
                + "SUM(CASE WHEN LOWER(TRIM(c.nome)) = 'investimentos' THEN t.valor ELSE 0 END), "
                + "SUM(CASE WHEN LOWER(TRIM(c.nome)) = 'bens' THEN t.valor ELSE 0 END) "
                + "FROM transacao t JOIN categoria c ON c.id = t.categoria_id "
                + "WHERE t.usuario_id = ? AND t.tipo = 'DESPESA' AND t.excluida_em IS NULL "
                + "AND LOWER(TRIM(c.nome)) IN ('investimentos', 'bens') "
                + "GROUP BY YEAR(t.data_transacao), MONTH(t.data_transacao) "
                + "ORDER BY YEAR(t.data_transacao), MONTH(t.data_transacao)",
            (rs, i) -> new Mensal(rs.getInt(1), rs.getInt(2), rs.getBigDecimal(3), rs.getBigDecimal(4)),
            usuarioId);

        List<InvestimentoResponse.PatrimonioMes> evolucao = new ArrayList<>();
        BigDecimal acumulado = BigDecimal.ZERO;
        for (Mensal m : mensais) {
            acumulado = acumulado.add(m.investido()).add(m.bens());
            evolucao.add(new InvestimentoResponse.PatrimonioMes(
                m.ano(), m.mes(), m.investido(), m.bens(), acumulado));
        }
        return evolucao;
    }

    private static PlanejamentoRendaResponse.Faixa faixa(BigDecimal renda, int percentual, BigDecimal gasto) {
        BigDecimal recomendado = renda.multiply(BigDecimal.valueOf(percentual))
            .divide(CEM, 2, RoundingMode.HALF_UP);
        return new PlanejamentoRendaResponse.Faixa(percentual, recomendado, gasto);
    }

    private static String insight(BigDecimal investimentoMensal, BigDecimal reserva, BigDecimal falta, Integer meses) {
        if (reserva.signum() == 0 || investimentoMensal.signum() == 0) {
            return null;
        }
        if (falta.signum() == 0) {
            return "Sua reserva de emergência já cobre " + MESES_RESERVA + " meses de despesas.";
        }
        return String.format(Locale.US,
            "Com sua renda atual, recomenda-se investir pelo menos R$ %.2f por mês para atingir "
                + "uma reserva equivalente a %d meses de despesas em aproximadamente %d meses.",
            investimentoMensal, MESES_RESERVA, meses);
    }
}
