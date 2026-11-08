package com.financaslite.service;

import com.financaslite.dto.OrcamentoUtilizadoResponse;
import com.financaslite.dto.RelatorioMensalResponse;
import com.financaslite.dto.SaudeFinanceiraResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financaslite.model.StatusOrcamento;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lê as 3 views do banco (vw_relatorio_mensal, vw_orcamento_utilizado, vw_saude_financeira).
 * Views são só leitura e calculadas na hora, então usamos JdbcTemplate em vez de entidades JPA.
 */
@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final JdbcTemplate jdbc;
    private final UsuarioService usuarioService;

    public RelatorioService(JdbcTemplate jdbc, UsuarioService usuarioService) {
        this.jdbc = jdbc;
        this.usuarioService = usuarioService;
    }

    public List<RelatorioMensalResponse> relatorioMensal(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return consultar("SELECT usuario_id, ano, mes, total_receitas, total_despesas, saldo FROM vw_relatorio_mensal",
                usuarioId, ano, mes,
                (rs, i) -> new RelatorioMensalResponse(
                        rs.getInt("usuario_id"), rs.getInt("ano"), rs.getInt("mes"),
                        rs.getBigDecimal("total_receitas"), rs.getBigDecimal("total_despesas"),
                        rs.getBigDecimal("saldo")));
    }

    public List<OrcamentoUtilizadoResponse> orcamentosUtilizados(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return consultar("SELECT orcamento_id, usuario_id, categoria, ano, mes, limite, gasto, percentual_utilizado "
                        + "FROM vw_orcamento_utilizado",
                usuarioId, ano, mes, (rs, i) -> mapearOrcamento(rs));
    }

    public List<SaudeFinanceiraResponse> saudeFinanceira(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return consultar("SELECT usuario_id, ano, mes, total_receitas, total_despesas, saldo, taxa_poupanca, faixa "
                        + "FROM vw_saude_financeira",
                usuarioId, ano, mes,
                (rs, i) -> new SaudeFinanceiraResponse(
                        rs.getInt("usuario_id"), rs.getInt("ano"), rs.getInt("mes"),
                        rs.getBigDecimal("total_receitas"), rs.getBigDecimal("total_despesas"),
                        rs.getBigDecimal("saldo"),
                        rs.getBigDecimal("taxa_poupanca"), // pode ser null (mês sem receita)
                        rs.getString("faixa")));
    }

    /** Usado pelo AlertaService para checar quanto de um orçamento já foi consumido. */
    public Optional<OrcamentoUtilizadoResponse> buscarOrcamentoUtilizado(Integer orcamentoId) {
        return jdbc.query("SELECT orcamento_id, usuario_id, categoria, ano, mes, limite, gasto, percentual_utilizado "
                        + "FROM vw_orcamento_utilizado WHERE orcamento_id = ?",
                (rs, i) -> mapearOrcamento(rs), orcamentoId).stream().findFirst();
    }

    // ------------------------------------------------------------------

    private OrcamentoUtilizadoResponse mapearOrcamento(java.sql.ResultSet rs) throws java.sql.SQLException {
        BigDecimal limite = rs.getBigDecimal("limite");
        BigDecimal gasto = rs.getBigDecimal("gasto");
        return new OrcamentoUtilizadoResponse(
            rs.getInt("orcamento_id"), rs.getInt("usuario_id"), rs.getString("categoria"),
            rs.getInt("ano"), rs.getInt("mes"),
            limite, gasto,
            rs.getBigDecimal("percentual_utilizado"),
            limite.subtract(gasto),                    // saldo restante (negativo = estourou)
            StatusOrcamento.de(gasto, limite));
    }

    /** Monta "WHERE usuario_id = ? [AND ano = ?] [AND mes = ?] ORDER BY ano DESC, mes DESC" com parâmetros seguros. */
    private <T> List<T> consultar(String selectBase, Integer usuarioId, Integer ano, Integer mes,
                                  org.springframework.jdbc.core.RowMapper<T> mapper) {
        StringBuilder sql = new StringBuilder(selectBase).append(" WHERE usuario_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(usuarioId);
        if (ano != null) {
            sql.append(" AND ano = ?");
            args.add(ano);
        }
        if (mes != null) {
            sql.append(" AND mes = ?");
            args.add(mes);
        }
        sql.append(" ORDER BY ano DESC, mes DESC");
        return jdbc.query(sql.toString(), mapper, args.toArray());
    }
}
