package com.financaslite.controller;

import com.financaslite.dto.LoginRequest;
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

    @PostMapping("/auth/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
