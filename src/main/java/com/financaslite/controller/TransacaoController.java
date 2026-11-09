package com.financaslite.controller;

import com.financaslite.dto.ImportacaoRequest;
import com.financaslite.dto.TransacaoRequest;
import com.financaslite.dto.TransacaoResponse;
import com.financaslite.model.TipoCategoria;
import com.financaslite.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService service;

    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    /**
     * GET /api/transacoes?usuarioId=1&categoriaId=4&tipo=DESPESA&estabelecimento=shell
     *                    &recorrente=true&dataInicio=2026-10-01&dataFim=2026-10-31
     * Só usuarioId é obrigatório.
     */
    @GetMapping
    public List<TransacaoResponse> listar(
        @RequestParam Integer usuarioId,
        @RequestParam(required = false) Integer categoriaId,
        @RequestParam(required = false) TipoCategoria tipo,
        @RequestParam(required = false) String estabelecimento,
        @RequestParam(required = false) Boolean recorrente,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return service.listar(usuarioId, categoriaId, tipo, estabelecimento, recorrente, dataInicio, dataFim);
    }

    @GetMapping("/{id}")
    public TransacaoResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransacaoResponse criar(@Valid @RequestBody TransacaoRequest req) {
        return service.criar(req);
    }

    /** Importação em lote (integração bancária simulada). */
    @PostMapping("/importacao")
    @ResponseStatus(HttpStatus.CREATED)
    public List<TransacaoResponse> importar(@Valid @RequestBody ImportacaoRequest req) {
        return service.importar(req);
    }

    @PutMapping("/{id}")
    public TransacaoResponse atualizar(@PathVariable Integer id, @Valid @RequestBody TransacaoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
