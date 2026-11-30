package com.financaslite.service;

import com.financaslite.dto.ImportacaoRequest;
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
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TransacaoService {

    private final TransacaoRepository repository;
    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final SugestaoCategoriaService sugestaoService;
    private final AlertaService alertaService;

    public TransacaoService(TransacaoRepository repository,
                            UsuarioService usuarioService,
                            CategoriaService categoriaService,
                            SugestaoCategoriaService sugestaoService,
                            AlertaService alertaService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.categoriaService = categoriaService;
        this.sugestaoService = sugestaoService;
        this.alertaService = alertaService;
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar(Integer usuarioId, Integer categoriaId, TipoCategoria tipo,
                                          String estabelecimento, Boolean recorrente,
                                          LocalDate inicio, LocalDate fim) {
        usuarioService.obter(usuarioId);
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new RegraNegocioException("dataInicio não pode ser maior que dataFim");
        }
        return repository.buscar(usuarioId, categoriaId, tipo, limpar(estabelecimento), recorrente, inicio, fim)
            .stream().map(TransacaoResponse::from).toList();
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

    /** Importação em lote (integração bancária simulada): tudo ou nada, na mesma transação. */
    public List<TransacaoResponse> importar(ImportacaoRequest req) {
        return req.transacoes().stream().map(this::criar).toList();
    }

    public TransacaoResponse atualizar(Integer id, TransacaoRequest req) {
        Transacao t = obter(id);
        preencher(t, req);
        Transacao salva = repository.saveAndFlush(t);
        verificarAlerta(salva);
        return TransacaoResponse.from(salva);
    }

    /** Exclusão lógica (RN005): a transação some das consultas, mas continua no histórico do banco. */
    public void excluir(Integer id) {
        Transacao t = obter(id);
        t.setExcluidaEm(LocalDateTime.now());
        repository.save(t);
    }

    // ------------------------------------------------------------------

    private Transacao obter(Integer id) {
        Transacao transacao = repository.findByIdAndExcluidaEmIsNull(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Transação", id));
        usuarioService.obter(transacao.getUsuario().getId());
        return transacao;
    }

    private void preencher(Transacao t, TransacaoRequest req) {
        String estabelecimento = limpar(req.estabelecimento());

        Categoria categoria = null;
        if (req.categoriaId() != null) {
            categoria = categoriaService.obter(req.categoriaId());
        } else if (req.tipo() == TipoCategoria.DESPESA && estabelecimento != null) {
            categoria = sugestaoService.sugerir(estabelecimento).orElse(null);
        }

        if (categoria == null && req.tipo() == TipoCategoria.DESPESA) {
            throw new RegraNegocioException(
                "Toda despesa precisa de categoria: informe categoriaId ou um estabelecimento conhecido");
        }
        if (categoria != null && categoria.getTipo() != req.tipo()) {
            throw new RegraNegocioException("A categoria " + categoria.getNome() + " é de "
                + categoria.getTipo() + ", mas a transação foi enviada como " + req.tipo());
        }

        t.setUsuario(usuarioService.obter(req.usuarioId()));
        t.setCategoria(categoria);
        t.setTipo(req.tipo());
        t.setValor(req.valor());
        t.setDescricao(req.descricao().trim());
        t.setDataTransacao(req.dataTransacao());
        t.setEstabelecimento(estabelecimento);
        t.setRecorrente(Boolean.TRUE.equals(req.recorrente()));
        t.setPeriodicidadeRecorrencia(Boolean.TRUE.equals(req.recorrente())
            ? req.periodicidadeRecorrencia() : null);
    }

    /** Despesa nova/alterada pode mudar a faixa do orçamento da categoria naquele mês. */
    private void verificarAlerta(Transacao t) {
        if (t.getTipo() == TipoCategoria.DESPESA && t.getCategoria() != null) {
            alertaService.verificarOrcamento(t.getUsuario().getId(), t.getCategoria().getId(),
                t.getDataTransacao().getYear(), t.getDataTransacao().getMonthValue());
        }
    }

    private String limpar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
