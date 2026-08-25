package com.kemsoftware.economiza_alagoas_api.controller;

import com.kemsoftware.economiza_alagoas_api.service.SefazSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final SefazSyncService sefazSyncService;

    @GetMapping("/forcar-robo")
    public ResponseEntity<String> forcarExecucaoRobo() {
        // Dispara o robô em uma nova Thread para não travar o seu navegador
        new Thread(() -> {
            System.out.println("🚀 [ADMIN] Iniciando varredura manualmente via Botão de Pânico...");
            sefazSyncService.buscarPrecosSefaz();
        }).start();

        return ResponseEntity.ok("O robô foi ativado nos bastidores! Acompanhe os logs no terminal do VS Code.");
    }
}
