package com.kemsoftware.economiza_alagoas_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_medicamentos_monitorados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicamentoMonitorado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nomeBusca;

    @Column(nullable = false)
    private Boolean ativo = true;
}
