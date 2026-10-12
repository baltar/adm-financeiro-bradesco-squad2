package com.financaslite.service;

import com.financaslite.dto.AlertaRequest;
import com.financaslite.dto.AlertaResponse;
import com.financaslite.dto.OrcamentoUtilizadoResponse;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Alerta;
import com.financaslite.model.TipoAlerta;
import com.financaslite.repository.AlertaRepository;
import com.financaslite.repository.OrcamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class AlertaService {

    private static final BigDecimal LIMIAR_ATENCAO = new BigDecimal("80");
    private static final BigDecimal LIMIAR_ESTOURO = new BigDecimal("100");

    private final AlertaRepository repository;
    private final OrcamentoRepository orcamentoRepository;
    private final UsuarioService usuarioService;
    private final RelatorioService relatorioService;

    public AlertaService(AlertaRepository repository,
                         OrcamentoRepository orcamentoRepository,
                         UsuarioService usuarioService,
                         RelatorioService relatorioService) {
        this.repository = repository;
        this.orcamentoRepository = orcamentoRepository;
        this.usuarioService = usuarioService;
        this.relatorioService = relatorioService;
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listar(Integer usuarioId, Boolean lido) {
        usuarioService.obter(usuarioId);
        return repository.buscar(usuarioId, lido).stream().map(AlertaResponse::from).toList();
    }

    public AlertaResponse criar(AlertaRequest req) {
        return AlertaResponse.from(salvar(req.usuarioId(), req.tipo(), req.mensagem().trim()));
    }

    public AlertaResponse marcarLido(Integer id) {
        Alerta a = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta", id));
        a.setLido(true);
        return AlertaResponse.from(repository.save(a));
    }

    /**
     * Regra de negócio (sem IA): depois de lançar uma despesa, confere o orçamento da categoria no mês.
     * Gera alerta ao chegar em 80% e outro ao passar de 100% do limite (cada um só uma vez).
     */
    public void verificarOrcamento(Integer usuarioId, Integer categoriaId, int ano, int mes) {
        orcamentoRepository.findByUsuarioIdAndCategoriaIdAndAnoAndMes(usuarioId, categoriaId, ano, mes)
                .flatMap(o -> relatorioService.buscarOrcamentoUtilizado(o.getId()))
                .ifPresent(this::gerarAlertaSeNecessario);
    }

    private void gerarAlertaSeNecessario(OrcamentoUtilizadoResponse o) {
        if (o.percentualUtilizado() == null) {
            return;
        }
        String periodo = String.format("%s (%02d/%d)", o.categoria(), o.mes(), o.ano());
        if (o.percentualUtilizado().compareTo(LIMIAR_ESTOURO) > 0) {
            criarSeNaoExiste(o.usuarioId(), "O orçamento de " + periodo + " ultrapassou o limite.");
        } else if (o.percentualUtilizado().compareTo(LIMIAR_ATENCAO) >= 0) {
            criarSeNaoExiste(o.usuarioId(), "Atenção: o orçamento de " + periodo + " atingiu 80% do limite.");
        }
    }

    private void criarSeNaoExiste(Integer usuarioId, String mensagem) {
        if (!repository.existsByUsuarioIdAndTipoAndMensagem(usuarioId, TipoAlerta.ORCAMENTO, mensagem)) {
            salvar(usuarioId, TipoAlerta.ORCAMENTO, mensagem);
        }
    }

    private Alerta salvar(Integer usuarioId, TipoAlerta tipo, String mensagem) {
        Alerta a = new Alerta();
        a.setUsuario(usuarioService.obter(usuarioId));
        a.setTipo(tipo);
        a.setMensagem(mensagem);
        return repository.save(a);
    }
}
