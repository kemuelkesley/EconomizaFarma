package com.kemsoftware.economiza_alagoas_api.dto;

import com.kemsoftware.economiza_alagoas_api.model.Estabelecimento;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SefazResponseDTO {

    private List<SefazItemDTO> conteudo;

    // Classes internas para mapeamento

    @Data
    public static class SefazItemDTO {
        private ProdutoDTO produto;
        private EstabelecimentoDTO estabelecimento;
    }

    @Data
    public static class VendaDTO{
        private BigDecimal valorVenda;
        private String dataVenda;
    }

    @Data
    public static class ProdutoDTO {
        private String codigo;
        private String descricaoSefaz;
        private String gtin;
        private String ncm;
        private String gpc;
        private VendaDTO venda;
    }

    @Data
    public static class EstabelecimentoDTO{
        private String cnpj;
        private String razaoSocial;
        private String nomeFantasia;
        private String telefone;
        private EnderecoDTO endereco;
    }

    @Data
    public static class EnderecoDTO{
        private String bairro;
        private String codigoIBGE;
        private double latitude;
        private double longitude;
    }


}
