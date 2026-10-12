package com.financaslite.controller;

import com.financaslite.dto.MetaRequest;
import com.financaslite.dto.MetaResponse;
import com.financaslite.service.MetaFinanceiraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metas")
public class MetaFinanceiraController {

    private final MetaFinanceiraService service;

    public MetaFinanceiraController(MetaFinanceiraService service) {
        this.service = service;
    }

    @GetMapping
    public List<MetaResponse> listar(@RequestParam Integer usuarioId) {
        return service.listar(usuarioId);
    }

    @GetMapping("/{id}")
    public MetaResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MetaResponse criar(@Valid @RequestBody MetaRequest req) {
        return service.criar(req);
    }

    /** Também usado para registrar progresso (atualizar valorAtual). */
    @PutMapping("/{id}")
    public MetaResponse atualizar(@PathVariable Integer id, @Valid @RequestBody MetaRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
