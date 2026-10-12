package com.financaslite.controller;

import com.financaslite.dto.OrcamentoRequest;
import com.financaslite.dto.OrcamentoResponse;
import com.financaslite.dto.OrcamentoUtilizadoResponse;
import com.financaslite.service.OrcamentoService;
import com.financaslite.service.RelatorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {

    private final OrcamentoService service;
    private final RelatorioService relatorioService;

    public OrcamentoController(OrcamentoService service, RelatorioService relatorioService) {
        this.service = service;
        this.relatorioService = relatorioService;
    }

    /** GET /api/orcamentos?usuarioId=1&ano=2026&mes=10 */
    @GetMapping
    public List<OrcamentoResponse> listar(@RequestParam Integer usuarioId,
                                          @RequestParam(required = false) Integer ano,
                                          @RequestParam(required = false) Integer mes) {
        return service.listar(usuarioId, ano, mes);
    }

    /** Orçamento x quanto já foi gasto (view vw_orcamento_utilizado). */
    @GetMapping("/utilizacao")
    public List<OrcamentoUtilizadoResponse> utilizacao(@RequestParam Integer usuarioId,
                                                       @RequestParam(required = false) Integer ano,
                                                       @RequestParam(required = false) Integer mes) {
        return relatorioService.orcamentosUtilizados(usuarioId, ano, mes);
    }

    @GetMapping("/{id}")
    public OrcamentoResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrcamentoResponse criar(@Valid @RequestBody OrcamentoRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public OrcamentoResponse atualizar(@PathVariable Integer id, @Valid @RequestBody OrcamentoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
