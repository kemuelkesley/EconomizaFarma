package com.kemsoftware.economiza_alagoas_api.repository;

import com.kemsoftware.economiza_alagoas_api.model.HistoricoVenda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoricoVendasRepository extends JpaRepository<HistoricoVenda, Long> {
}
