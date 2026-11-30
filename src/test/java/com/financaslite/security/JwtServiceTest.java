package com.financaslite.security;

import com.financaslite.model.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService criarService() {
        String segredo = Base64.getEncoder().encodeToString(new byte[32]);
        return new JwtService(segredo, 60_000);
    }

    @Test
    void geraTokenERecuperaIdDoUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(42);
        usuario.setEmail("teste@exemplo.com");

        JwtService service = criarService();
        String token = service.gerarToken(usuario);

        assertNotNull(token);
        assertEquals(Integer.valueOf(42), service.extrairUsuarioId(token));
    }

    @Test
    void rejeitaTokenAlterado() {
        Usuario usuario = new Usuario();
        usuario.setId(7);
        usuario.setEmail("teste@exemplo.com");

        JwtService service = criarService();
        String token = service.gerarToken(usuario);
        String[] partes = token.split("\\.");
        partes[2] = (partes[2].startsWith("A") ? "B" : "A") + partes[2].substring(1);
        String alterado = String.join(".", partes);

        assertThrows(RuntimeException.class, () -> service.extrairUsuarioId(alterado));
    }

    @Test
    void rejeitaSegredoMenorQueTrintaEDoisBytes() {
        String segredoCurto = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(IllegalStateException.class, () -> new JwtService(segredoCurto, 60_000));
    }
}
