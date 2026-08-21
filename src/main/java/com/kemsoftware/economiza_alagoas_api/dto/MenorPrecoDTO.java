package com.kemsoftware.economiza_alagoas_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenorPrecoDTO {
    private String nomeFarmacia;
    private String logradouro;
    private String bairro;
    private String telefone;
    private double latitude;
    private double longitude;
    private String nomeProduto;
    private BigDecimal preco;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataAtualizacao;
}
