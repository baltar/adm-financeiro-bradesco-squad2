
package com.financaslite.service;

import com.financaslite.dto.LoginRequest;
import com.financaslite.dto.UsuarioAtualizacaoRequest;
import com.financaslite.dto.UsuarioRequest;
import com.financaslite.dto.UsuarioResponse;
import com.financaslite.exception.ConflitoException;
import com.financaslite.exception.NaoAutorizadoException;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Usuario;
import com.financaslite.repository.UsuarioRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    /** Tabelas com dados financeiros do usuário (todas têm a coluna usuario_id). */
    private static final List<String> TABELAS_DO_USUARIO =
        List.of("alerta", "relatorio_mensal", "meta_financeira", "orcamento", "transacao");

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;

    public UsuarioService(
        UsuarioRepository repository,
        PasswordEncoder passwordEncoder,
        JdbcTemplate jdbc
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
    }

    public UsuarioResponse criar(UsuarioRequest req) {
        String email = req.email().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new ConflitoException("Já existe um usuário com o e-mail " + email);
        }

        Usuario u = new Usuario();
        u.setNome(req.nome().trim());
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode(req.senha()));
        u.setRendaMensal(req.rendaMensal());

        return UsuarioResponse.from(repository.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Integer id) {
        return UsuarioResponse.from(obter(id));
    }

    /** Atualiza o nome, a renda mensal e as demais receitas do usuário. */
    public UsuarioResponse atualizar(Integer id, UsuarioAtualizacaoRequest req) {
        Usuario u = obter(id);

        u.setNome(req.nome().trim());
        u.setRendaMensal(req.rendaMensal());

        if (req.receitasRecorrentes() != null) {
            u.setReceitasRecorrentes(req.receitasRecorrentes());
        }

        if (req.receitasVariaveis() != null) {
            u.setReceitasVariaveis(req.receitasVariaveis());
        }

        return UsuarioResponse.from(repository.save(u));
    }

    /** Exclui a conta. As chaves estrangeiras com ON DELETE CASCADE removem os dados do usuário. */
    public void excluir(Integer id) {
        repository.delete(obter(id));
    }

    /** Apaga todos os dados financeiros do usuário (físico) e mantém a conta. */
    public void apagarDados(Integer id) {
        obter(id);

        for (String tabela : TABELAS_DO_USUARIO) {
            jdbc.update("DELETE FROM " + tabela + " WHERE usuario_id = ?", id);
        }
    }

    /** Login simples: confere e-mail + senha. (Ainda sem token/JWT.) */
    @Transactional(readOnly = true)
    public UsuarioResponse login(LoginRequest req) {
        Usuario u = repository.findByEmail(req.email().trim().toLowerCase())
            .orElseThrow(() -> new NaoAutorizadoException("E-mail ou senha inválidos"));

        if (!passwordEncoder.matches(req.senha(), u.getSenhaHash())) {
            throw new NaoAutorizadoException("E-mail ou senha inválidos");
        }

        return UsuarioResponse.from(u);
    }

    /** Usado pelos outros services para validar o usuarioId recebido. */
    @Transactional(readOnly = true)
    public Usuario obter(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }
}
