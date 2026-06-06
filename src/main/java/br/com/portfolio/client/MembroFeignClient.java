package br.com.portfolio.client;

import br.com.portfolio.dto.MembroExternoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// Usando localhost:8080 como fallback para apontar para o nosso próprio MockController durante o desenvolvimento local
@FeignClient(name = "membroClient", url = "${api.membros.url:http://localhost:8080/api/membros}")
public interface MembroFeignClient {

    @GetMapping("/{id}")
    MembroExternoDTO buscarPorId(@PathVariable("id") Long id);

    @GetMapping
    List<MembroExternoDTO> listarTodos();
}
