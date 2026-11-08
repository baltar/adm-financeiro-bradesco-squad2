package com.financaslite.controller;

import com.financaslite.dto.CategoriaRequest;
import com.financaslite.dto.CategoriaResponse;
import com.financaslite.service.CategoriaService;
import com.financaslite.service.SugestaoCategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;
    private final SugestaoCategoriaService sugestaoService;

    public CategoriaController(CategoriaService service, SugestaoCategoriaService sugestaoService) {
        this.service = service;
        this.sugestaoService = sugestaoService;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return service.listar();
    }

    /** GET /api/categorias/sugestao?estabelecimento=Netflix  (204 se não houver sugestão) */
    @GetMapping("/sugestao")
    public ResponseEntity<CategoriaResponse> sugerir(@RequestParam String estabelecimento) {
        return sugestaoService.sugerir(estabelecimento)
            .map(CategoriaResponse::from)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse criar(@Valid @RequestBody CategoriaRequest req) {
        return service.criar(req);
    }
}
