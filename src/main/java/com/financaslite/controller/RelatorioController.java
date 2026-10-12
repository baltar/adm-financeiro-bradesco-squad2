package com.financaslite.controller;

import com.financaslite.dto.RelatorioMensalResponse;
import com.financaslite.dto.SaudeFinanceiraResponse;
import com.financaslite.service.RelatorioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    /** View vw_relatorio_mensal: receitas, despesas e saldo por mês. */
    @GetMapping("/relatorios/mensal")
    public List<RelatorioMensalResponse> mensal(@RequestParam Integer usuarioId,
                                                @RequestParam(required = false) Integer ano,
                                                @RequestParam(required = false) Integer mes) {
        return service.relatorioMensal(usuarioId, ano, mes);
    }

    /** View vw_saude_financeira: taxa de poupança e faixa (EXCELENTE, BOA, ATENCAO, CRITICA, SEM_RECEITA). */
    @GetMapping("/saude-financeira")
    public List<SaudeFinanceiraResponse> saudeFinanceira(@RequestParam Integer usuarioId,
                                                         @RequestParam(required = false) Integer ano,
                                                         @RequestParam(required = false) Integer mes) {
        return service.saudeFinanceira(usuarioId, ano, mes);
    }
}
