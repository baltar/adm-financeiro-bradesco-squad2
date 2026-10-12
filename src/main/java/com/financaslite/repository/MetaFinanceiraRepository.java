package com.financaslite.repository;

import com.financaslite.model.MetaFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetaFinanceiraRepository extends JpaRepository<MetaFinanceira, Integer> {

    List<MetaFinanceira> findByUsuarioIdOrderByPrazoAsc(Integer usuarioId);
}
