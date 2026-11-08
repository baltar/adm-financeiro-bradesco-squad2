package com.financaslite.service;

import com.financaslite.model.Categoria;
import com.financaslite.model.EstabelecimentoCategoria;
import com.financaslite.repository.EstabelecimentoCategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.Optional;

/** Sugere a categoria de uma despesa a partir do nome do estabelecimento (ex.: "Netflix" -> Assinaturas). */
@Service
@Transactional(readOnly = true)
public class SugestaoCategoriaService {

    private final EstabelecimentoCategoriaRepository repository;

    public SugestaoCategoriaService(EstabelecimentoCategoriaRepository repository) {
        this.repository = repository;
    }

    /** Vale a palavra-chave mais longa contida no nome (ignora maiúsculas e acentos). */
    public Optional<Categoria> sugerir(String estabelecimento) {
        if (estabelecimento == null || estabelecimento.isBlank()) {
            return Optional.empty();
        }
        String nome = normalizar(estabelecimento);
        return repository.findAll().stream()
            .filter(e -> nome.contains(normalizar(e.getPalavraChave())))
            .sorted(Comparator.comparingInt((EstabelecimentoCategoria e) -> e.getPalavraChave().length()).reversed())
            .map(EstabelecimentoCategoria::getCategoria)
            .findFirst();
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase()
            .trim();
    }
}
