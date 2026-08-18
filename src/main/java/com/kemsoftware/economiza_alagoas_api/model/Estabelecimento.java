package com.kemsoftware.economiza_alagoas_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "estabelecimento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Estabelecimento {

    @Id
    @Column(length = 14)
    private String cnpj; // O proprio CNPJ será noss ID unico

    @Column(name = "razao_social", length = 150)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 150)
    private String nomeFantasia;

    @Column(length = 21)
    private String telefone;

    @Column(length = 80)
    private String logradouro;

    @Column(length = 50)
    private String bairro;

    @Column(name = "codigo_ibge", length = 7)
    private String codigoIbge;

    // Vamos salvar a latitude e longitude como decimais padrão.
    // O PostGIS no banco vai usar esses números para fazer a mágica das distâncias depois!

    private Double latitude;
    private Double longitude;
}
