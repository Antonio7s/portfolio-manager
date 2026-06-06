package br.com.portfolio.controller;

import br.com.portfolio.dto.MembroExternoDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/membros")
@Profile({"default", "local", "dev"}) // Garante que este Mock nunca suba para Produção
public class MockMembrosController {

    private final Map<Long, MembroExternoDTO> membros = Map.of(
        1L, new MembroExternoDTO(1L, "João Silva", "gerente"),
        2L, new MembroExternoDTO(2L, "Maria Souza", "funcionário"),
        3L, new MembroExternoDTO(3L, "Carlos Mendes", "gerente"),
        4L, new MembroExternoDTO(4L, "Ana Paula", "funcionário")
    );

    @GetMapping("/{id}")
    public ResponseEntity<MembroExternoDTO> buscarPorId(@PathVariable Long id) {
        if (membros.containsKey(id)) {
            return ResponseEntity.ok(membros.get(id));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<MembroExternoDTO>> listarTodos() {
        return ResponseEntity.ok(membros.values().stream().toList());
    }
}
