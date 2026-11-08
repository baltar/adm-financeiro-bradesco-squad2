package com.financaslite.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Lote de transações vindas de uma integração bancária (simulada por JSON). */
public record ImportacaoRequest(
    @NotEmpty(message = "Envie ao menos uma transação")
    @Size(max = 500, message = "Máximo de 500 transações por importação")
    @Valid
    List<TransacaoRequest> transacoes
) {
}
