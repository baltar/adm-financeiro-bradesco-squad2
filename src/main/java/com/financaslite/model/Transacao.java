package com.financaslite.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacao")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Opcional para receitas. Toda despesa tem categoria (regra aplicada no TransacaoService). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCategoria tipo;

    /** Sempre positivo: quem define se entra ou sai é o campo tipo. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(name = "data_transacao", nullable = false)
    private LocalDate dataTransacao;

    @Column(length = 100)
    private String estabelecimento;

    @Column(nullable = false)
    private boolean recorrente = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidade_recorrencia")
    private PeriodicidadeRecorrencia periodicidadeRecorrencia;

    /** Exclusão lógica (RN005): preenchido = transação apagada, mas preservada no histórico. */
    @Column(name = "excluida_em")
    private LocalDateTime excluidaEm;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public TipoCategoria getTipo() { return tipo; }
    public void setTipo(TipoCategoria tipo) { this.tipo = tipo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataTransacao() { return dataTransacao; }
    public void setDataTransacao(LocalDate dataTransacao) { this.dataTransacao = dataTransacao; }

    public String getEstabelecimento() { return estabelecimento; }
    public void setEstabelecimento(String estabelecimento) { this.estabelecimento = estabelecimento; }

    public boolean isRecorrente() { return recorrente; }
    public void setRecorrente(boolean recorrente) { this.recorrente = recorrente; }

    public PeriodicidadeRecorrencia getPeriodicidadeRecorrencia() { return periodicidadeRecorrencia; }
    public void setPeriodicidadeRecorrencia(PeriodicidadeRecorrencia periodicidadeRecorrencia) {
        this.periodicidadeRecorrencia = periodicidadeRecorrencia;
    }

    public LocalDateTime getExcluidaEm() { return excluidaEm; }
    public void setExcluidaEm(LocalDateTime excluidaEm) { this.excluidaEm = excluidaEm; }
}
