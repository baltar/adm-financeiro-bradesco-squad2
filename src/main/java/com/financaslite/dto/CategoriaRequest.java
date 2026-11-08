package com.financaslite.dto;

import com.financaslite.model.GrupoCategoria;
import com.financaslite.model.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
    String nome,

    @NotNull(message = "O tipo é obrigatório (RECEITA ou DESPESA)")
    TipoCategoria tipo,

    /** Opcional: NECESSIDADE, DESEJO ou INVESTIMENTO (usado na regra 50/30/20). */
    GrupoCategoria grupo
) {
}
