package com.financaslite.service;

import com.financaslite.dto.ComparativoMensalResponse;
import com.financaslite.dto.IndicadoresResponse;
import com.financaslite.dto.RankingGastoResponse;
import com.financaslite.exception.RegraNegocioException;
import com.financaslite.model.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Análises do requisito 3.3 e 3.6: rankings, comparativo mensal e indicadores. */
@Service
@Transactional(readOnly = true)
public class AnaliseService {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final JdbcTemplate jdbc;
    private final UsuarioService usuarioService;
    private final RelatorioService relatorioService;

    public AnaliseService(JdbcTemplate jdbc, UsuarioService usuarioService, RelatorioService relatorioService) {
        this.jdbc = jdbc;
        this.usuarioService = usuarioService;
        this.relatorioService = relatorioService;
    }

    /** Gastos do mês por categoria, do maior para o menor (view vw_gasto_categoria_mes). */
    public List<RankingGastoResponse> gastosPorCategoria(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return ranking("SELECT categoria, total FROM vw_gasto_categoria_mes "
                + "WHERE usuario_id = ? AND ano = ? AND mes = ? ORDER BY total DESC",
            usuarioId, ano, mes);
    }

    /** Gastos do mês por estabelecimento. O percentual é sobre os gastos que têm estabelecimento informado. */
    public List<RankingGastoResponse> gastosPorEstabelecimento(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return ranking("SELECT estabelecimento, SUM(valor) AS total FROM transacao "
                + "WHERE usuario_id = ? AND tipo = 'DESPESA' AND excluida_em IS NULL "
                + "AND estabelecimento IS NOT NULL "
                + "AND YEAR(data_transacao) = ? AND MONTH(data_transacao) = ? "
                + "GROUP BY estabelecimento ORDER BY total DESC",
            usuarioId, ano, mes);
    }

    /** Mês consultado x mês anterior, com a variação percentual de receitas e despesas. */
    public ComparativoMensalResponse comparativo(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        validarMes(mes);
        YearMonth atual = YearMonth.of(ano, mes);
        Totais agora = totais(usuarioId, atual);
        Totais antes = totais(usuarioId, atual.minusMonths(1));
        return new ComparativoMensalResponse(ano, mes,
            agora.receitas(), agora.despesas(),
            antes.receitas(), antes.despesas(),
            variacao(agora.receitas(), antes.receitas()),
            variacao(agora.despesas(), antes.despesas()));
    }

    /**
     * Saldo disponível = receitas - despesas do mês.
     * Economia acumulada = soma dos saldos de todos os meses até o mês consultado.
     * Comprometimento da renda = despesas do mês / renda mensal do usuário.
     */
    public IndicadoresResponse indicadores(Integer usuarioId, Integer ano, Integer mes) {
        Usuario usuario = usuarioService.obter(usuarioId);
        validarMes(mes);
        Totais totais = totais(usuarioId, YearMonth.of(ano, mes));
        BigDecimal saldo = totais.receitas().subtract(totais.despesas());
        BigDecimal acumulada = jdbc.queryForObject(
            "SELECT COALESCE(SUM(saldo), 0) FROM vw_relatorio_mensal "
                + "WHERE usuario_id = ? AND (ano < ? OR (ano = ? AND mes <= ?))",
            BigDecimal.class, usuarioId, ano, ano, mes);
        return new IndicadoresResponse(ano, mes, totais.receitas(), totais.despesas(), saldo, acumulada,
            percentual(totais.despesas(), usuario.getRendaMensal()));
    }

    // ------------------------------------------------------------------

    private record Gasto(String nome, BigDecimal total) {
    }

    private record Totais(BigDecimal receitas, BigDecimal despesas) {
    }

    private List<RankingGastoResponse> ranking(String sql, Object... args) {
        List<Gasto> gastos = jdbc.query(sql, (rs, i) -> new Gasto(rs.getString(1), rs.getBigDecimal(2)), args);
        BigDecimal soma = gastos.stream().map(Gasto::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<RankingGastoResponse> ranking = new ArrayList<>();
        for (int i = 0; i < gastos.size(); i++) {
            Gasto g = gastos.get(i);
            ranking.add(new RankingGastoResponse(i + 1, g.nome(), g.total(), percentual(g.total(), soma)));
        }
        return ranking;
    }

    private Totais totais(Integer usuarioId, YearMonth mes) {
        return relatorioService.relatorioMensal(usuarioId, mes.getYear(), mes.getMonthValue()).stream()
            .findFirst()
            .map(r -> new Totais(r.totalReceitas(), r.totalDespesas()))
            .orElse(new Totais(BigDecimal.ZERO, BigDecimal.ZERO));
    }

    private void validarMes(Integer mes) {
        if (mes < 1 || mes > 12) {
            throw new RegraNegocioException("O mês deve estar entre 1 e 12");
        }
    }

    /** parte / total em %, com 1 casa. Null quando o total é zero. */
    private static BigDecimal percentual(BigDecimal parte, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return null;
        }
        return parte.multiply(CEM).divide(total, 1, RoundingMode.HALF_UP);
    }

    /** (atual - anterior) / anterior em %, com 1 casa. Null quando o anterior é zero. */
    private static BigDecimal variacao(BigDecimal atual, BigDecimal anterior) {
        if (anterior.signum() == 0) {
            return null;
        }
        return atual.subtract(anterior).multiply(CEM).divide(anterior, 1, RoundingMode.HALF_UP);
    }
}
