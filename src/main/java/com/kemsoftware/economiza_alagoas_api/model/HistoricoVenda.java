package com.kemsoftware.economiza_alagoas_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "historico_vendas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistoricoVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "valor_venda", precision = 13, scale = 5)
    private BigDecimal valorVenda;

    private LocalDateTime dataVenda;

    @ManyToOne
    @JoinColumn(name = "estabelecimento_cnpj")
    private Estabelecimento estabelecimento;

    @ManyToOne
    @JoinColumn(name = "produto_id")
    private Produto produto;
}
