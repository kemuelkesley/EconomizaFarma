package com.kemsoftware.economiza_alagoas_api.service;

import com.kemsoftware.economiza_alagoas_api.dto.SefazResponseDTO;
import com.kemsoftware.economiza_alagoas_api.model.Estabelecimento;
import com.kemsoftware.economiza_alagoas_api.model.HistoricoVenda;
import com.kemsoftware.economiza_alagoas_api.model.Produto;
import com.kemsoftware.economiza_alagoas_api.repository.EstabelecimentoRepository;
import com.kemsoftware.economiza_alagoas_api.repository.HistoricoVendaRepository;
import com.kemsoftware.economiza_alagoas_api.repository.ProdutoRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class SefazSyncService {

    // 1. Dependências injetadas automaticamente pelo Lombok
    private final ProdutoRepository produtoRepository;
    private final EstabelecimentoRepository estabelecimentoRepository;
    private final HistoricoVendaRepository historicoVendaRepository;

    // Os Endereços e Senhas
    private RestTemplate restTemplate;
    private final String apiUrl = "http://api.sefaz.al.gov.br/sfz-economiza-alagoas-api/api/public/produto/pesquisa";
    private final String appToken = "6dc6ee2d98cb323f1337b5df4d01fb754be6b95b";

    @PostConstruct
    public void prepararFerramentas(){
        // Assim que a classe nasce, desligamos o bloqueio de segurança e criamos o RestTemplate
        ignorarCertificadoSsl();
        this.restTemplate = new RestTemplate();
    }

    // --- O "Hack" para ignorar o erro do certificado do Governo ---
    private void ignorarCertificadoSsl() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // 5. O Agendador e a Lógica Principal

    @Scheduled(fixedDelay = 60000) // Roda a cada 60 segundos
    public void buscarPrecosSefaz() {
        System.out.println("🤖 [ROBÔ] Conectando na API real da SEFAZ...");

        try {
            // A. Preparar o Crachá
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("AppToken", appToken);

            // B. Preparar a Pergunta
            String corpoRequisicao = """
                    {
                      "produto": {
                        "descricao": "DIPIRONA"
                      },
                      "estabelecimento": {
                        "municipio": {
                          "codigoIBGE": 2704302
                        }
                      },
                      "dias": 3
                    }
                    """;

            HttpEntity<String> request = new HttpEntity<>(corpoRequisicao, headers);

            // C. Disparar a requisição POST
            ResponseEntity<SefazResponseDTO> response = restTemplate.postForEntity(
                    apiUrl,
                    request,
                    SefazResponseDTO.class
            );

            // D. Processar a Resposta e Salvar no Banco
            if (response.getBody() != null && response.getBody().getConteudo() != null) {
                System.out.println("✅ Sucesso! O governo devolveu " + response.getBody().getConteudo().size() + " notas fiscais.");

                for (SefazResponseDTO.SefazItemDTO item : response.getBody().getConteudo()) {

                    // 1. Salvar Farmácia  ou atualizar farmacia (Upsert)

                    Estabelecimento farmacia = estabelecimentoRepository.findById(item.getEstabelecimento().getCnpj())
                            .orElseGet(() -> new Estabelecimento());

                    farmacia.setCnpj(item.getEstabelecimento().getCnpj());
                    farmacia.setRazaoSocial(item.getEstabelecimento().getRazaoSocial());
                    farmacia.setNomeFantasia(item.getEstabelecimento().getNomeFantasia());
                    farmacia.setTelefone(item.getEstabelecimento().getTelefone());

                    if(item.getEstabelecimento().getEndereco() != null) {
                        farmacia.setLogradouro(item.getEstabelecimento().getEndereco().getNomeLogradouro());
                        farmacia.setBairro(item.getEstabelecimento().getEndereco().getBairro());
                        farmacia.setCodigoIbge(item.getEstabelecimento().getEndereco().getCodigoIBGE());
                        farmacia.setLatitude(item.getEstabelecimento().getEndereco().getLatitude());
                        farmacia.setLongitude(item.getEstabelecimento().getEndereco().getLongitude());
                    }

                    farmacia = estabelecimentoRepository.save(farmacia);

                    // 2. Salvar ou Atualizar Produto (Upsert)
                    // Busca pelo código de barras, pois o ID principal é um UUID
                    Produto remedio = produtoRepository.findByGtin(item.getProduto().getGtin())
                                    .orElseGet(()-> new Produto());

                    remedio.setGtin(item.getProduto().getGtin());
                    remedio.setDescricaoSefaz(item.getProduto().getDescricaoSefaz());
                    remedio.setNcm(item.getProduto().getNcm());
                    remedio.setGpc(item.getProduto().getGpc());

                    remedio = produtoRepository.save(remedio);

                    // 3. Salvar Histórico de Venda (Sempre novo)
                    // Como a Chave Primária é um Long gerado automaticamente, é só instanciar e salvar
                    HistoricoVenda venda = new HistoricoVenda();
                    venda.setValorVenda(item.getProduto().getVenda().getValorVenda());

                    Instant instant = Instant.parse(item.getProduto().getVenda().getDataVenda());
                    LocalDateTime dataVenda = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                    venda.setDataVenda(dataVenda);

                    venda.setEstabelecimento(farmacia);
                    venda.setProduto(remedio);

                    historicoVendaRepository.save(venda);
                }

                System.out.println("💾 Todos os dados da DIPIRONA foram salvos/atualizados sem duplicações!");
            }

        } catch (Exception e) {
            System.out.println("❌ Erro ao buscar dados na SEFAZ: " + e.getMessage());
        }
    }
}
