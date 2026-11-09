package com.financaslite.service;

import com.financaslite.dto.CategoriaRequest;
import com.financaslite.dto.CategoriaResponse;
import com.financaslite.exception.ConflitoException;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Categoria;
import com.financaslite.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repository.findAll().stream().map(CategoriaResponse::from).toList();
    }

    public CategoriaResponse criar(CategoriaRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNome(nome)) {
            throw new ConflitoException("Já existe uma categoria chamada " + nome);
        }
        Categoria c = new Categoria();
        c.setNome(nome);
        c.setTipo(req.tipo());
        c.setGrupo(req.grupo());
        return CategoriaResponse.from(repository.save(c));
    }

    /** Usado pelos outros services para validar o categoriaId recebido. */
    @Transactional(readOnly = true)
    public Categoria obter(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }
}
