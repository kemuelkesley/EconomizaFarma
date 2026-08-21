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
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SefazSyncService {

    // 1. Dependências injetadas automaticamente pelo Lombok
    private final ProdutoRepository produtoRepository;
    private final EstabelecimentoRepository estabelecimentoRepository;
    private final HistoricoVendaRepository historicoVendaRepository;

    // 2. Os Endereços e Senhas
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
    //@Scheduled(fixedDelay = 60000) // Roda a cada 60 segundos
    public void buscarPrecosSefaz() {
        System.out.println("🤖 [ROBÔ] Conectando na API real da SEFAZ...");

        try {
            // A. Preparar o Crachá
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("AppToken", appToken);

            // B. Preparar a Pergunta
            // 1. A nossa "Lista de Compras" inteligente
            List<String> remediosParaMonitorar = Arrays.asList(
                    "DIPIRONA",
                    "PARACETAMOL",
                    "LOSARTANA",
                    "AMOXICILINA",
                    "IBUPROFENO",
                    "ONDANSETRONA"
            );

            // 2. O laço que vai varrer cada remédio da lista
            for (String remedioAtual : remediosParaMonitorar) {
                System.out.println("---------------------------------------------------");
                System.out.println("🔍 Iniciando busca de dados para: " + remedioAtual);

                // B. Preparar a Pergunta (Substituindo o %s pelo nome do remédio atual)
                String corpoRequisicao = """
                        {
                          "produto": {
                            "descricao": "%s"
                          },
                          "estabelecimento": {
                            "municipio": {
                              "codigoIBGE": 2704302
                            }
                          },
                          "dias": 3
                        }
                        """.formatted(remedioAtual);

                HttpEntity<String> request = new HttpEntity<>(corpoRequisicao, headers);

                try {
                    // C. Disparar a requisição
                    ResponseEntity<SefazResponseDTO> response = restTemplate.postForEntity(apiUrl, request, SefazResponseDTO.class);

                    // D. Processar e Salvar no Banco (Com Upsert)
                    if (response.getBody() != null && response.getBody().getConteudo() != null) {
                        System.out.println("✅ " + response.getBody().getConteudo().size() + " notas encontradas para " + remedioAtual);

                        for (SefazResponseDTO.SefazItemDTO item : response.getBody().getConteudo()) {

                            // Upsert da Farmácia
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

                            // Upsert do Produto
                            Produto remedio = produtoRepository.findByGtin(item.getProduto().getGtin())
                                    .orElseGet(() -> new Produto());

                            remedio.setGtin(item.getProduto().getGtin());
                            remedio.setDescricaoSefaz(item.getProduto().getDescricaoSefaz());
                            remedio.setNcm(item.getProduto().getNcm());
                            remedio.setGpc(item.getProduto().getGpc());
                            remedio = produtoRepository.save(remedio);

                            // Salvar Histórico
                            HistoricoVenda venda = new HistoricoVenda();
                            venda.setValorVenda(item.getProduto().getVenda().getValorVenda());

                            Instant instant = Instant.parse(item.getProduto().getVenda().getDataVenda());
                            LocalDateTime dataVenda = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                            venda.setDataVenda(dataVenda);

                            venda.setEstabelecimento(farmacia);
                            venda.setProduto(remedio);

                            historicoVendaRepository.save(venda);
                        }
                    }

                    // Pausa de 2 segundos antes de buscar o próximo remédio para proteger o servidor do Governo
                    Thread.sleep(2000);

                } catch (Exception e) {
                    System.out.println("❌ Erro ao processar " + remedioAtual + ": " + e.getMessage());
                }
            }

            System.out.println("🏁 Varredura completa finalizada!");

        } catch (Exception e) {
            // Este catch faltava no seu código para fechar o bloco do robô com segurança!
            System.out.println("❌ Erro crítico na execução geral do robô: " + e.getMessage());
        }
    }
}