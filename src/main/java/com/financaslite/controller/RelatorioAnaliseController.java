package com.financaslite.controller;

import com.financaslite.dto.ComparativoMensalResponse;
import com.financaslite.dto.IndicadoresResponse;
import com.financaslite.dto.RankingGastoResponse;
import com.financaslite.dto.RelatorioHistoricoResponse;
import com.financaslite.service.AnaliseService;
import com.financaslite.service.RelatorioHistoricoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioAnaliseController {

    private final AnaliseService analiseService;
    private final RelatorioHistoricoService historicoService;

    public RelatorioAnaliseController(AnaliseService analiseService, RelatorioHistoricoService historicoService) {
        this.analiseService = analiseService;
        this.historicoService = historicoService;
    }

    /** Ranking de gastos por categoria, com valor e percentual. */
    @GetMapping("/categorias")
    public List<RankingGastoResponse> categorias(@RequestParam Integer usuarioId,
                                                 @RequestParam Integer ano,
                                                 @RequestParam Integer mes) {
        return analiseService.gastosPorCategoria(usuarioId, ano, mes);
    }

    @GetMapping("/estabelecimentos")
    public List<RankingGastoResponse> estabelecimentos(@RequestParam Integer usuarioId,
                                                       @RequestParam Integer ano,
                                                       @RequestParam Integer mes) {
        return analiseService.gastosPorEstabelecimento(usuarioId, ano, mes);
    }

    /** Mês consultado x mês anterior. */
    @GetMapping("/comparativo")
    public ComparativoMensalResponse comparativo(@RequestParam Integer usuarioId,
                                                 @RequestParam Integer ano,
                                                 @RequestParam Integer mes) {
        return analiseService.comparativo(usuarioId, ano, mes);
    }

    @GetMapping("/indicadores")
    public IndicadoresResponse indicadores(@RequestParam Integer usuarioId,
                                           @RequestParam Integer ano,
                                           @RequestParam Integer mes) {
        return analiseService.indicadores(usuarioId, ano, mes);
    }

    /** Gera o relatório do mês e guarda no histórico. */
    @PostMapping("/historico")
    @ResponseStatus(HttpStatus.CREATED)
    public RelatorioHistoricoResponse gerar(@RequestParam Integer usuarioId,
                                            @RequestParam Integer ano,
                                            @RequestParam Integer mes) {
        return historicoService.gerar(usuarioId, ano, mes);
    }

    @GetMapping("/historico")
    public List<RelatorioHistoricoResponse> historico(@RequestParam Integer usuarioId) {
        return historicoService.listar(usuarioId);
    }
}
