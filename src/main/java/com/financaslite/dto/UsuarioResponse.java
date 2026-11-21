
package com.financaslite.dto;

import com.financaslite.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Nunca expõe senha_hash. */
public record UsuarioResponse(
    Integer id,
    String nome,
    String email,
    BigDecimal rendaMensal,
    BigDecimal receitasRecorrentes,
    BigDecimal receitasVariaveis,
    LocalDateTime criadoEm
) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
            u.getId(),
            u.getNome(),
            u.getEmail(),
            u.getRendaMensal(),
            u.getReceitasRecorrentes(),
            u.getReceitasVariaveis(),
            u.getCriadoEm()
        );
    }
}
