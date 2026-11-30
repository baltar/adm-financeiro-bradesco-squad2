package com.financaslite.service;

import com.financaslite.dto.AlertaRequest;
import com.financaslite.dto.AlertaResponse;
import com.financaslite.dto.OrcamentoUtilizadoResponse;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Alerta;
import com.financaslite.model.StatusOrcamento;
import com.financaslite.model.TipoAlerta;
import com.financaslite.repository.AlertaRepository;
import com.financaslite.repository.OrcamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class AlertaService {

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
        return AlertaResponse.from(salvar(req.usuarioId(), req.tipo(), req.mensagem().trim(), null));
    }

    public AlertaResponse marcarLido(Integer id) {
        Alerta a = repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta", id));
        usuarioService.obter(a.getUsuario().getId());
        a.setLido(true);
        return AlertaResponse.from(repository.save(a));
    }

    /**
     * Regra de negócio (sem IA): depois de lançar uma despesa, confere o orçamento da categoria no mês.
     * Gera um alerta ao entrar em cada faixa (Atenção, Risco, Estourado), uma vez por faixa.
     */
    public void verificarOrcamento(Integer usuarioId, Integer categoriaId, int ano, int mes) {
        orcamentoRepository.findByUsuarioIdAndCategoriaIdAndAnoAndMes(usuarioId, categoriaId, ano, mes)
            .flatMap(o -> relatorioService.buscarOrcamentoUtilizado(o.getId()))
            .ifPresent(this::gerarAlertaSeNecessario);
    }

    private void gerarAlertaSeNecessario(OrcamentoUtilizadoResponse o) {
        StatusOrcamento status = o.status();
        if (status == StatusOrcamento.NORMAL) {
            return;
        }
        String periodo = String.format("%s (%02d/%d)", o.categoria(), o.mes(), o.ano());
        String percentual = o.percentualUtilizado() == null
            ? "?" : o.percentualUtilizado().setScale(0, RoundingMode.HALF_UP) + "%";

        String mensagem = switch (status) {
            case ATENCAO -> "Atenção: você já utilizou " + percentual + " do orçamento de " + periodo + ".";
            case RISCO -> "Risco: você já utilizou " + percentual + " do orçamento de " + periodo
                + ". Restam R$ " + formatar(o.saldoRestante()) + ".";
            case ESTOURADO -> "Seu gasto com " + periodo + " ultrapassou o limite em R$ "
                + formatar(o.saldoRestante().negate()) + ".";
            default -> null;
        };

        String referencia = "ORCAMENTO:" + o.orcamentoId() + ":" + status;
        if (!repository.existsByUsuarioIdAndTipoAndReferencia(o.usuarioId(), TipoAlerta.ORCAMENTO, referencia)) {
            salvar(o.usuarioId(), TipoAlerta.ORCAMENTO, mensagem, referencia);
        }
    }

    private String formatar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private Alerta salvar(Integer usuarioId, TipoAlerta tipo, String mensagem, String referencia) {
        Alerta a = new Alerta();
        a.setUsuario(usuarioService.obter(usuarioId));
        a.setTipo(tipo);
        a.setMensagem(mensagem);
        a.setReferencia(referencia);
        return repository.save(a);
    }
}
