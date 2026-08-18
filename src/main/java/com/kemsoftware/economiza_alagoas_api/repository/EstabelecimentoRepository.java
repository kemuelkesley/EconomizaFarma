package com.kemsoftware.economiza_alagoas_api.repository;

import com.kemsoftware.economiza_alagoas_api.model.Estabelecimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstabelecimentoRepository extends JpaRepository<Estabelecimento, String> {
}
