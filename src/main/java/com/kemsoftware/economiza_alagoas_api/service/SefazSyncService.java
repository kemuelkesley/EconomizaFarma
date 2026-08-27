package com.kemsoftware.economiza_alagoas_api.service;

import com.kemsoftware.economiza_alagoas_api.dto.SefazResponseDTO;
import com.kemsoftware.economiza_alagoas_api.model.Estabelecimento;
import com.kemsoftware.economiza_alagoas_api.model.HistoricoVenda;
import com.kemsoftware.economiza_alagoas_api.model.MedicamentoMonitorado;
import com.kemsoftware.economiza_alagoas_api.model.Produto;
import com.kemsoftware.economiza_alagoas_api.repository.EstabelecimentoRepository;
import com.kemsoftware.economiza_alagoas_api.repository.HistoricoVendaRepository;
import com.kemsoftware.economiza_alagoas_api.repository.MedicamentoMonitoradoRepository;
import com.kemsoftware.economiza_alagoas_api.repository.ProdutoRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
    // INJEÇÃO NOVA: Repositório que controla o que o robô deve buscar
    private final MedicamentoMonitoradoRepository monitoradoRepository;

    // 2. Os Endereços e Senhas
    private RestTemplate restTemplate;
    private final String apiUrl = "http://api.sefaz.al.gov.br/sfz-economiza-alagoas-api/api/public/produto/pesquisa";

    @Value("${sefaz.api.token}")
    private String appToken;

    @PostConstruct
    public void prepararFerramentas(){
        ignorarCertificadoSsl();
        this.restTemplate = new RestTemplate();
    }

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

    // O Robô : Roda todos os dias às 03:00 da manhã
    @Scheduled(cron = "0 0 3 * * *", zone = "America/Maceio")
    public void buscarPrecosSefaz() {
        System.out.println("🤖 [ROBÔ] Acordando e conectando na API real da SEFAZ...");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("AppToken", appToken);

            // A MÁGICA: Agora a lista vem dinamicamente do seu banco de dados
            List<MedicamentoMonitorado> alvos = monitoradoRepository.findByAtivoTrue();
            System.out.println("📋 O robô encontrou " + alvos.size() + " medicamentos ativos para monitorar hoje.");

            for (MedicamentoMonitorado alvo : alvos) {
                String remedioAtual = alvo.getNomeBusca();
                System.out.println("---------------------------------------------------");
                System.out.println("🔍 Buscando dados na SEFAZ para: " + remedioAtual);

                // Adicionado o filtro GPC 51000000 (Setor da Saúde) para precisão cirúrgica
                String corpoRequisicao = """
                        {
                          "produto": {
                            "descricao": "%s",
                            "gpc": "51000000"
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
                    ResponseEntity<SefazResponseDTO> response = restTemplate.postForEntity(apiUrl, request, SefazResponseDTO.class);

                    if (response.getBody() != null && response.getBody().getConteudo() != null) {
                        System.out.println("✅ " + response.getBody().getConteudo().size() + " notas encontradas para " + remedioAtual);

                        for (SefazResponseDTO.SefazItemDTO item : response.getBody().getConteudo()) {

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

                            Produto remedio = produtoRepository.findByGtin(item.getProduto().getGtin())
                                    .orElseGet(() -> new Produto());

                            remedio.setGtin(item.getProduto().getGtin());
                            remedio.setDescricaoSefaz(item.getProduto().getDescricaoSefaz());
                            remedio.setNcm(item.getProduto().getNcm());
                            remedio.setGpc(item.getProduto().getGpc());
                            remedio = produtoRepository.save(remedio);

                            HistoricoVenda venda = new HistoricoVenda();
                            venda.setValorVenda(item.getProduto().getVenda().getValorVenda());

                            Instant instant = Instant.parse(item.getProduto().getVenda().getDataVenda());
                            LocalDateTime dataVenda = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                            venda.setDataVenda(dataVenda);

                            venda.setEstabelecimento(farmacia);
                            venda.setProduto(remedio);

                            historicoVendaRepository.save(venda);
                        }
                    } else {
                        System.out.println("⚠️ Nenhuma nota encontrada nos últimos 3 dias para " + remedioAtual);
                    }

                    // Pausa estratégica de 4 segundos para evitar bloqueio da SEFAZ
                    System.out.println("⏳ Pausando 4 segundos por segurança...");
                    Thread.sleep(4000);

                } catch (Exception e) {
                    System.out.println("❌ Erro ao processar " + remedioAtual + ": " + e.getMessage());
                }
            }

            System.out.println("🏁 Varredura completa finalizada!");

        } catch (Exception e) {
            System.out.println("❌ Erro crítico na execução geral do robô: " + e.getMessage());
        }
    }
}