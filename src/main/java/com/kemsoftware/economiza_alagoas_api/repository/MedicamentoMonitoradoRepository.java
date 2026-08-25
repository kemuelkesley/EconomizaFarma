package com.kemsoftware.economiza_alagoas_api.repository;

import com.kemsoftware.economiza_alagoas_api.model.MedicamentoMonitorado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicamentoMonitoradoRepository extends JpaRepository<MedicamentoMonitorado, Long> {

    //Esse método mágico do Spring já faz um SELECT  WHERE ativo = true sozinho!
    List<MedicamentoMonitorado> findByAtivoTrue();
}
