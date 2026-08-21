package com.kemsoftware.economiza_alagoas_api.controller;

import com.kemsoftware.economiza_alagoas_api.dto.MenorPrecoDTO;
import com.kemsoftware.economiza_alagoas_api.repository.HistoricoVendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProdutoController {

    private final HistoricoVendaRepository historicoVendaRepository;

    @GetMapping("/menor-preco")
    public ResponseEntity<List<MenorPrecoDTO>> buscarMenorPreco(@RequestParam String nome) {

        List<MenorPrecoDTO> resultados = historicoVendaRepository.buscarMenoresPrecos(nome.toUpperCase());

        if (resultados.isEmpty()){
            return ResponseEntity.notFound().build(); // Retorna 204 se não achar nada.
        }

        return ResponseEntity.ok(resultados); // retorna 200 ok com JSON
    }
}
