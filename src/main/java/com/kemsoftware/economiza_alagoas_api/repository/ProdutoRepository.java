package com.kemsoftware.economiza_alagoas_api.repository;

import com.kemsoftware.economiza_alagoas_api.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, UUID> {

    // Busca pelo codigo de barras.
    Optional<Produto> findByGtin(String gtin);
}
