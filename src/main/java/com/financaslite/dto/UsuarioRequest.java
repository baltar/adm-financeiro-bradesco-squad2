package com.financaslite.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UsuarioRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 120, message = "O e-mail deve ter no máximo 120 caracteres")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
        String senha,

        @NotNull(message = "A renda mensal é obrigatória")
        @PositiveOrZero(message = "A renda mensal não pode ser negativa")
        @Digits(integer = 8, fraction = 2, message = "Renda mensal inválida (máx. 8 inteiros e 2 decimais)")
        BigDecimal rendaMensal
) {
}
