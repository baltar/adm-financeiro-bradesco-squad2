package com.financaslite.dto;

import com.financaslite.model.Categoria;
import com.financaslite.model.GrupoCategoria;
import com.financaslite.model.TipoCategoria;

public record CategoriaResponse(Integer id, String nome, TipoCategoria tipo, GrupoCategoria grupo) {

    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getTipo(), c.getGrupo());
    }
}
