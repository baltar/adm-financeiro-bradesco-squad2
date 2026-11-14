package com.financaslite.controller;

import com.financaslite.dto.InvestimentoResponse;
import com.financaslite.dto.PlanejamentoRendaResponse;
import com.financaslite.service.PlanejamentoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planejamento")
public class PlanejamentoController {

    private final PlanejamentoService service;

    public PlanejamentoController(PlanejamentoService service) {
        this.service = service;
    }

    /** Regra 50/30/20 sobre o salário líquido. */
    @GetMapping("/renda")
    public PlanejamentoRendaResponse renda(@RequestParam Integer usuarioId,
                                           @RequestParam Integer ano,
                                           @RequestParam Integer mes) {
        return service.renda(usuarioId, ano, mes);
    }

    /** Investimento mínimo, reserva de emergência, patrimônio e metas sugeridas. */
    @GetMapping("/investimentos")
    public InvestimentoResponse investimentos(@RequestParam Integer usuarioId) {
        return service.investimentos(usuarioId);
    }
}
