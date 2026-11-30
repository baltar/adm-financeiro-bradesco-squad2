package com.financaslite.repository;

import com.financaslite.model.RelatorioMensal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RelatorioMensalRepository extends JpaRepository<RelatorioMensal, Integer> {

    List<RelatorioMensal> findByUsuarioIdOrderByGeradoEmDescIdDesc(Integer usuarioId);

    Optional<RelatorioMensal> findFirstByUsuarioIdAndAnoAndMesOrderByGeradoEmDescIdDesc(
        Integer usuarioId, Integer ano, Integer mes);
}
