package com.financaslite.service;

import com.financaslite.dto.RelatorioHistoricoResponse;
import com.financaslite.dto.RelatorioMensalResponse;
import com.financaslite.exception.RegraNegocioException;
import com.financaslite.model.RelatorioMensal;
import com.financaslite.model.Usuario;
import com.financaslite.repository.RelatorioMensalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RN009: guarda os relatórios mensais gerados. */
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

    /** Calcula os totais do mês pela view e guarda uma cópia no histórico. */
    public RelatorioHistoricoResponse gerar(Integer usuarioId, Integer ano, Integer mes) {
        Usuario usuario = usuarioService.obter(usuarioId);
        RelatorioMensalResponse totais = relatorioService.relatorioMensal(usuarioId, ano, mes).stream()
            .findFirst()
            .orElseThrow(() -> new RegraNegocioException(
                String.format("Não há transações em %02d/%d para gerar o relatório", mes, ano)));

        RelatorioMensal r = new RelatorioMensal();
        r.setUsuario(usuario);
        r.setAno(ano);
        r.setMes(mes);
        r.setTotalReceitas(totais.totalReceitas());
        r.setTotalDespesas(totais.totalDespesas());
        r.setSaldo(totais.saldo());
        return RelatorioHistoricoResponse.from(repository.save(r));
    }

    @Transactional(readOnly = true)
    public List<RelatorioHistoricoResponse> listar(Integer usuarioId) {
        usuarioService.obter(usuarioId);
        return repository.findByUsuarioIdOrderByGeradoEmDescIdDesc(usuarioId).stream()
            .map(RelatorioHistoricoResponse::from).toList();
    }
}
