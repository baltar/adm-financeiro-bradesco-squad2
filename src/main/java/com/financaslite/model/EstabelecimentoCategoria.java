package com.financaslite.model;

import jakarta.persistence.*;

/** Palavra-chave de um estabelecimento e a categoria sugerida para ela (ex.: netflix -> Assinaturas). */
@Entity
@Table(name = "estabelecimento_categoria")
public class EstabelecimentoCategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "palavra_chave", nullable = false, unique = true, length = 80)
    private String palavraChave;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getPalavraChave() { return palavraChave; }
    public void setPalavraChave(String palavraChave) { this.palavraChave = palavraChave; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
