package com.financaslite.controller;

import com.financaslite.dto.LoginRequest;
import com.financaslite.dto.UsuarioAtualizacaoRequest;
import com.financaslite.dto.UsuarioRequest;
import com.financaslite.dto.UsuarioResponse;
import com.financaslite.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest req) {
        return service.criar(req);
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioResponse atualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioAtualizacaoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }

    /** Apaga transações, orçamentos, metas, alertas e relatórios do usuário; a conta continua. */
    @DeleteMapping("/usuarios/{id}/dados")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagarDados(@PathVariable Integer id) {
        service.apagarDados(id);
    }

    @PostMapping("/auth/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
