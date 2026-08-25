package com.kemsoftware.economiza_alagoas_api.repository;

import com.kemsoftware.economiza_alagoas_api.dto.MenorPrecoDTO;
import com.kemsoftware.economiza_alagoas_api.model.HistoricoVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HistoricoVendaRepository extends JpaRepository<HistoricoVenda, Long> {

    @Query("SELECT new com.kemsoftware.economiza_alagoas_api.dto.MenorPrecoDTO(" +
            "COALESCE(e.nomeFantasia, e.razaoSocial), e.logradouro, e.bairro, e.telefone, e.latitude, e.longitude, p.descricaoSefaz, h.valorVenda, h.dataVenda) " +
            "FROM HistoricoVenda h " +
            "JOIN h.estabelecimento e " +
            "JOIN h.produto p " +
            "WHERE p.descricaoSefaz LIKE %:nomeRemedio% " +
            "ORDER BY h.valorVenda ASC")
    List<MenorPrecoDTO> buscarMenoresPrecos(@Param("nomeRemedio") String nomeRemedio);
}
