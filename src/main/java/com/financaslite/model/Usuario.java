
package com.financaslite.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "renda_mensal", nullable = false, precision = 10, scale = 2)
    private BigDecimal rendaMensal = BigDecimal.ZERO;

    @Column(name = "receitas_recorrentes", nullable = false, precision = 10, scale = 2)
    private BigDecimal receitasRecorrentes = BigDecimal.ZERO;

    @Column(name = "receitas_variaveis", nullable = false, precision = 10, scale = 2)
    private BigDecimal receitasVariaveis = BigDecimal.ZERO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void prePersist() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public BigDecimal getRendaMensal() { return rendaMensal; }
    public void setRendaMensal(BigDecimal rendaMensal) { this.rendaMensal = rendaMensal; }

    public BigDecimal getReceitasRecorrentes() { return receitasRecorrentes; }
    public void setReceitasRecorrentes(BigDecimal receitasRecorrentes) {
        this.receitasRecorrentes = receitasRecorrentes;
    }

    public BigDecimal getReceitasVariaveis() { return receitasVariaveis; }
    public void setReceitasVariaveis(BigDecimal receitasVariaveis) {
        this.receitasVariaveis = receitasVariaveis;
    }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
