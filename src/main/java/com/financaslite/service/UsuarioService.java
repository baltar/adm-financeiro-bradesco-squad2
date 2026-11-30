package com.financaslite.service;

import com.financaslite.dto.*;
import com.financaslite.exception.ConflitoException;
import com.financaslite.exception.NaoAutorizadoException;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Usuario;
import com.financaslite.repository.UsuarioRepository;
import com.financaslite.security.JwtService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {
    private static final List<String> TABELAS_DO_USUARIO =
        List.of("alerta", "relatorio_mensal", "meta_financeira", "orcamento", "transacao");

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;
    private final JwtService jwtService;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                          JdbcTemplate jdbc, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
        this.jwtService = jwtService;
    }

    public UsuarioResponse criar(UsuarioRequest req) {
        String email = req.email().trim().toLowerCase();
        if (repository.existsByEmail(email))
            throw new ConflitoException("Já existe um usuário com o e-mail " + email);
        Usuario u = new Usuario();
        u.setNome(req.nome().trim());
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode(req.senha()));
        u.setRendaMensal(req.rendaMensal());
        return UsuarioResponse.from(repository.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Integer id) { return UsuarioResponse.from(obter(id)); }

    public UsuarioResponse atualizar(Integer id, UsuarioAtualizacaoRequest req) {
        Usuario u = obter(id);
        u.setNome(req.nome().trim());
        u.setRendaMensal(req.rendaMensal());
        if (req.receitasRecorrentes() != null) u.setReceitasRecorrentes(req.receitasRecorrentes());
        if (req.receitasVariaveis() != null) u.setReceitasVariaveis(req.receitasVariaveis());
        return UsuarioResponse.from(repository.save(u));
    }

    public void excluir(Integer id) { repository.delete(obter(id)); }

    public void apagarDados(Integer id) {
        obter(id);
        for (String tabela : TABELAS_DO_USUARIO)
            jdbc.update("DELETE FROM " + tabela + " WHERE usuario_id = ?", id);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario u = repository.findByEmail(req.email().trim().toLowerCase())
            .orElseThrow(() -> new NaoAutorizadoException("E-mail ou senha inválidos"));
        if (!passwordEncoder.matches(req.senha(), u.getSenhaHash()))
            throw new NaoAutorizadoException("E-mail ou senha inválidos");
        return new LoginResponse(jwtService.gerarToken(u), UsuarioResponse.from(u));
    }

    /** Resolve usuário autenticado e impede que usuarioId enviado pelo cliente seja falsificado. */
    @Transactional(readOnly = true)
    public Usuario obter(Integer id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
            throw new NaoAutorizadoException("Autenticação necessária.");
        Integer autenticado;
        try { autenticado = Integer.valueOf(auth.getName()); }
        catch (NumberFormatException ex) { throw new NaoAutorizadoException("Token inválido."); }
        if (!autenticado.equals(id))
            throw new NaoAutorizadoException("Acesso negado: usuário não corresponde à sessão autenticada.");
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }
}
