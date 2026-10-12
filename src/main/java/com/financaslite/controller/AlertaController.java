package com.financaslite.controller;

import com.financaslite.dto.AlertaRequest;
import com.financaslite.dto.AlertaResponse;
import com.financaslite.service.AlertaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    /** GET /api/alertas?usuarioId=1&lido=false */
    @GetMapping
    public List<AlertaResponse> listar(@RequestParam Integer usuarioId,
                                       @RequestParam(required = false) Boolean lido) {
        return service.listar(usuarioId, lido);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlertaResponse criar(@Valid @RequestBody AlertaRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}/lido")
    public AlertaResponse marcarLido(@PathVariable Integer id) {
        return service.marcarLido(id);
    }
}
