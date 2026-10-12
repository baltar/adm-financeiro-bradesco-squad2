package com.financaslite.service;

import com.financaslite.dto.TransacaoRequest;
import com.financaslite.dto.TransacaoResponse;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.exception.RegraNegocioException;
import com.financaslite.model.Categoria;
import com.financaslite.model.TipoCategoria;
import com.financaslite.model.Transacao;
import com.financaslite.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TransacaoService {

    private final TransacaoRepository repository;
    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final AlertaService alertaService;

    public TransacaoService(TransacaoRepository repository,
                            UsuarioService usuarioService,
                            CategoriaService categoriaService,
                            AlertaService alertaService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.categoriaService = categoriaService;
        this.alertaService = alertaService;
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar(Integer usuarioId, Integer categoriaId, LocalDate inicio, LocalDate fim) {
        usuarioService.obter(usuarioId);
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new RegraNegocioException("dataInicio não pode ser maior que dataFim");
        }
        return repository.buscar(usuarioId, categoriaId, inicio, fim).stream()
                .map(TransacaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscar(Integer id) {
        return TransacaoResponse.from(obter(id));
    }

    public TransacaoResponse criar(TransacaoRequest req) {
        Transacao t = new Transacao();
        preencher(t, req);
        // saveAndFlush: o INSERT/UPDATE precisa estar no banco antes de a view de orçamento ser consultada
        Transacao salva = repository.saveAndFlush(t);
        verificarAlerta(salva);
        return TransacaoResponse.from(salva);
    }

    public TransacaoResponse atualizar(Integer id, TransacaoRequest req) {
        Transacao t = obter(id);
        preencher(t, req);
        Transacao salva = repository.saveAndFlush(t);
        verificarAlerta(salva);
        return TransacaoResponse.from(salva);
    }

    public void excluir(Integer id) {
        repository.delete(obter(id));
    }

    // ------------------------------------------------------------------

    private Transacao obter(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação", id));
    }

    private void preencher(Transacao t, TransacaoRequest req) {
        t.setUsuario(usuarioService.obter(req.usuarioId()));
        t.setCategoria(categoriaService.obter(req.categoriaId()));
        t.setValor(req.valor());
        t.setDescricao(req.descricao().trim());
        t.setDataTransacao(req.dataTransacao());
    }

    /** Despesa nova/alterada pode estourar o orçamento da categoria naquele mês. */
    private void verificarAlerta(Transacao t) {
        Categoria c = t.getCategoria();
        if (c.getTipo() == TipoCategoria.DESPESA) {
            alertaService.verificarOrcamento(t.getUsuario().getId(), c.getId(),
                    t.getDataTransacao().getYear(), t.getDataTransacao().getMonthValue());
        }
    }
}
