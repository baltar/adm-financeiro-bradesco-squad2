package com.financaslite.service;

import com.financaslite.dto.RelatorioHistoricoResponse;
import com.financaslite.dto.RelatorioMensalResponse;
import com.financaslite.exception.RegraNegocioException;
import com.financaslite.model.RelatorioMensal;
import com.financaslite.model.Usuario;
import com.financaslite.repository.RelatorioMensalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** RN009: guarda um relatório atualizado por usuário e período mensal. */
@Service
@Transactional
public class RelatorioHistoricoService {

    private final RelatorioMensalRepository repository;
    private final UsuarioService usuarioService;
    private final RelatorioService relatorioService;

    public RelatorioHistoricoService(RelatorioMensalRepository repository,
                                     UsuarioService usuarioService,
                                     RelatorioService relatorioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.relatorioService = relatorioService;
    }

    /**
     * Gera ou atualiza o relatório do mês. Se já existir um registro para o mesmo
     * usuário/ano/mês, atualiza-o em vez de criar uma duplicata.
     */
    public RelatorioHistoricoResponse gerar(Integer usuarioId, Integer ano, Integer mes) {
        Usuario usuario = usuarioService.obter(usuarioId);
        RelatorioMensalResponse totais = relatorioService.relatorioMensal(usuarioId, ano, mes).stream()
            .findFirst()
            .orElseThrow(() -> new RegraNegocioException(
                String.format("Não há transações em %02d/%d para gerar o relatório", mes, ano)));

        RelatorioMensal relatorio = repository
            .findFirstByUsuarioIdAndAnoAndMesOrderByGeradoEmDescIdDesc(usuarioId, ano, mes)
            .orElseGet(RelatorioMensal::new);

        relatorio.setUsuario(usuario);
        relatorio.setAno(ano);
        relatorio.setMes(mes);
        relatorio.setTotalReceitas(totais.totalReceitas());
        relatorio.setTotalDespesas(totais.totalDespesas());
        relatorio.setSaldo(totais.saldo());
        relatorio.setGeradoEm(LocalDateTime.now());

        return RelatorioHistoricoResponse.from(repository.save(relatorio));
    }

    /** Lista somente o registro mais recente de cada mês, sem apagar históricos antigos do banco. */
    @Transactional(readOnly = true)
    public List<RelatorioHistoricoResponse> listar(Integer usuarioId) {
        usuarioService.obter(usuarioId);
        Set<String> periodosIncluidos = new HashSet<>();

        return repository.findByUsuarioIdOrderByGeradoEmDescIdDesc(usuarioId).stream()
            .filter(relatorio -> periodosIncluidos.add(relatorio.getAno() + "-" + relatorio.getMes()))
            .map(RelatorioHistoricoResponse::from)
            .toList();
    }
}
