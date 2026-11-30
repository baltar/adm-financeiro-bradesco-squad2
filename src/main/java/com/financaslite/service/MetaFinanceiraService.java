package com.financaslite.service;

import com.financaslite.dto.MetaRequest;
import com.financaslite.dto.MetaResponse;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.MetaFinanceira;
import com.financaslite.repository.MetaFinanceiraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class MetaFinanceiraService {

    private final MetaFinanceiraRepository repository;
    private final UsuarioService usuarioService;

    public MetaFinanceiraService(MetaFinanceiraRepository repository, UsuarioService usuarioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<MetaResponse> listar(Integer usuarioId) {
        usuarioService.obter(usuarioId);
        return repository.findByUsuarioIdOrderByPrazoAsc(usuarioId).stream().map(MetaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MetaResponse buscar(Integer id) {
        return MetaResponse.from(obter(id));
    }

    public MetaResponse criar(MetaRequest req) {
        MetaFinanceira m = new MetaFinanceira();
        preencher(m, req);
        return MetaResponse.from(repository.save(m));
    }

    /** PUT /api/metas/{id}: também é por aqui que o sistema atualiza o valor_atual (registrar progresso). */
    public MetaResponse atualizar(Integer id, MetaRequest req) {
        MetaFinanceira m = obter(id);
        preencher(m, req);
        return MetaResponse.from(repository.save(m));
    }

    public void excluir(Integer id) {
        repository.delete(obter(id));
    }

    // ------------------------------------------------------------------

    private MetaFinanceira obter(Integer id) {
        MetaFinanceira meta = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Meta", id));
        usuarioService.obter(meta.getUsuario().getId());
        return meta;
    }

    private void preencher(MetaFinanceira m, MetaRequest req) {
        m.setUsuario(usuarioService.obter(req.usuarioId()));
        m.setNome(req.nome().trim());
        m.setValorObjetivo(req.valorObjetivo());
        m.setValorAtual(req.valorAtual() != null ? req.valorAtual() : BigDecimal.ZERO);
        m.setPrazo(req.prazo());
    }
}
