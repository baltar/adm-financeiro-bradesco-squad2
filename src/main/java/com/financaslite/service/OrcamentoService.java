package com.financaslite.service;

import com.financaslite.dto.OrcamentoRequest;
import com.financaslite.dto.OrcamentoResponse;
import com.financaslite.exception.ConflitoException;
import com.financaslite.exception.RecursoNaoEncontradoException;
import com.financaslite.exception.RegraNegocioException;
import com.financaslite.model.Categoria;
import com.financaslite.model.Orcamento;
import com.financaslite.model.TipoCategoria;
import com.financaslite.repository.OrcamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrcamentoService {

    private final OrcamentoRepository repository;
    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;

    public OrcamentoService(OrcamentoRepository repository,
                            UsuarioService usuarioService,
                            CategoriaService categoriaService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<OrcamentoResponse> listar(Integer usuarioId, Integer ano, Integer mes) {
        usuarioService.obter(usuarioId);
        return repository.buscar(usuarioId, ano, mes).stream().map(OrcamentoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrcamentoResponse buscar(Integer id) {
        return OrcamentoResponse.from(obter(id));
    }

    public OrcamentoResponse criar(OrcamentoRequest req) {
        usuarioService.obter(req.usuarioId());
        if (repository.existsByUsuarioIdAndCategoriaIdAndAnoAndMes(
                req.usuarioId(), req.categoriaId(), req.ano(), req.mes())) {
            throw new ConflitoException("Já existe um orçamento para essa categoria nesse mês");
        }
        Orcamento o = new Orcamento();
        preencher(o, req);
        return OrcamentoResponse.from(repository.save(o));
    }

    public OrcamentoResponse atualizar(Integer id, OrcamentoRequest req) {
        Orcamento o = obter(id);
        usuarioService.obter(req.usuarioId());
        boolean mudouChave = !o.getUsuario().getId().equals(req.usuarioId())
                || !o.getCategoria().getId().equals(req.categoriaId())
                || !o.getAno().equals(req.ano())
                || !o.getMes().equals(req.mes());
        if (mudouChave && repository.existsByUsuarioIdAndCategoriaIdAndAnoAndMes(
                req.usuarioId(), req.categoriaId(), req.ano(), req.mes())) {
            throw new ConflitoException("Já existe um orçamento para essa categoria nesse mês");
        }
        preencher(o, req);
        return OrcamentoResponse.from(repository.save(o));
    }

    public void excluir(Integer id) {
        repository.delete(obter(id));
    }

    // ------------------------------------------------------------------

    private Orcamento obter(Integer id) {
        Orcamento orcamento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orçamento", id));
        usuarioService.obter(orcamento.getUsuario().getId());
        return orcamento;
    }

    private void preencher(Orcamento o, OrcamentoRequest req) {
        Categoria categoria = categoriaService.obter(req.categoriaId());
        if (categoria.getTipo() != TipoCategoria.DESPESA) {
            throw new RegraNegocioException("Orçamento só pode ser definido para categorias de DESPESA");
        }
        o.setUsuario(usuarioService.obter(req.usuarioId()));
        o.setCategoria(categoria);
        o.setAno(req.ano());
        o.setMes(req.mes());
        o.setLimite(req.limite());
    }
}
