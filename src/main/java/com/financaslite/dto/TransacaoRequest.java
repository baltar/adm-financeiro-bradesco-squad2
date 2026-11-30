package com.financaslite.dto;

import com.financaslite.model.TipoCategoria;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
    @NotNull(message = "usuarioId é obrigatório")
    Integer usuarioId,

    /** Opcional. Em despesas sem categoria, o sistema tenta sugerir pelo estabelecimento. */
    Integer categoriaId,

    @NotNull(message = "O tipo é obrigatório (RECEITA ou DESPESA)")
    TipoCategoria tipo,

    @NotNull(message = "O valor é obrigatório")
    @Positive(message = "O valor deve ser maior que zero")
    @Digits(integer = 8, fraction = 2, message = "Valor inválido (máx. 8 inteiros e 2 decimais)")
    BigDecimal valor,

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
    String descricao,

    @NotNull(message = "A data da transação é obrigatória")
    LocalDate dataTransacao,

    @Size(max = 100, message = "O estabelecimento deve ter no máximo 100 caracteres")
    String estabelecimento,

    /** Opcional: se vier vazio, assume false. */
    Boolean recorrente,

    com.financaslite.model.PeriodicidadeRecorrencia periodicidadeRecorrencia
) {
}
