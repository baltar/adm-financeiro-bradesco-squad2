package com.financaslite.service;

import com.financaslite.dto.LoginRequest;
import com.financaslite.dto.UsuarioRequest;
import com.financaslite.dto.UsuarioResponse;
import com.financaslite.exception.ConflitoException;
import com.financaslite.exception.NaoAutorizadoException;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.model.Usuario;
import com.financaslite.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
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
