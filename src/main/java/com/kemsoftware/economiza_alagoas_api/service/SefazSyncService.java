package com.kemsoftware.economiza_alagoas_api.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class SefazSyncService {

    // Essa é a ferramenta que vai fazer as requisições HTTP para a SEFAZ
    private final RestTemplate restTemplate;

    public SefazSyncService(){
        this.restTemplate = new RestTemplate();
    }

    @Scheduled(fixedDelay = 3600000) // 1h
    public void buscarPrecosSefaz(){
        System.out.println("🤖 [ROBÔ] Iniciando busca de preços na SEFAZ...");
    }
}
