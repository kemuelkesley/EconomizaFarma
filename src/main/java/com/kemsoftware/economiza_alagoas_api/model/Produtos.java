package com.kemsoftware.economiza_alagoas_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "produtos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produtos {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 14)
    private String gtin; // nosso codigo de barras

    @Column(name = "descricao_sefaz", length = 120)
    private String descricaoSefaz;

    @Column(length = 8)
    private String ncm;

    @Column(length = 8)
    private String gpc; // Onde vamos salvar o 5100000(setor de saúde)
}
