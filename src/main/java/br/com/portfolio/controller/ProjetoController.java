package br.com.portfolio.controller;

import br.com.portfolio.domain.Projeto;
import br.com.portfolio.domain.StatusProjeto;
import br.com.portfolio.dto.ProjetoRequestDTO;
import br.com.portfolio.dto.ProjetoResponseDTO;
import br.com.portfolio.dto.RelatorioPortfolioDTO;
import br.com.portfolio.mapper.ProjetoMapper;
import br.com.portfolio.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos")
@Tag(name = "Projetos", description = "Gerenciamento do portfólio de projetos")
@RequiredArgsConstructor
public class ProjetoController {

    private final ProjetoService projetoService;
    private final ProjetoMapper projetoMapper;

    @PostMapping
    @Operation(summary = "Criar um novo projeto")
    public ResponseEntity<ProjetoResponseDTO> criar(@RequestBody @Valid ProjetoRequestDTO dto) {
        Projeto projeto = projetoMapper.toEntity(dto);
        Projeto projetoSalvo = projetoService.salvar(projeto);
        ProjetoResponseDTO response = projetoMapper.toDto(projetoSalvo);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar um projeto pelo ID")
    public ResponseEntity<ProjetoResponseDTO> buscarPorId(@PathVariable Long id) {
        Projeto projeto = projetoService.buscarPorId(id);
        ProjetoResponseDTO response = projetoMapper.toDto(projeto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar projetos com paginação e filtros opcionais")
    public ResponseEntity<Page<ProjetoResponseDTO>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) StatusProjeto status,
            Pageable pageable) {
        
        Page<Projeto> projetos = projetoService.buscarComFiltros(nome, status, pageable);
        Page<ProjetoResponseDTO> response = projetos.map(projetoMapper::toDto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir um projeto")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        projetoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar o status de um projeto")
    public ResponseEntity<ProjetoResponseDTO> alterarStatus(
            @PathVariable Long id,
            @RequestParam StatusProjeto novoStatus) {
        
        Projeto projetoAtualizado = projetoService.alterarStatus(id, novoStatus);
        ProjetoResponseDTO response = projetoMapper.toDto(projetoAtualizado);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/membros/{idMembro}")
    @Operation(summary = "Associar um membro a um projeto")
    public ResponseEntity<ProjetoResponseDTO> associarMembro(
            @PathVariable Long id,
            @PathVariable Long idMembro) {
        
        Projeto projetoAtualizado = projetoService.associarMembro(id, idMembro);
        ProjetoResponseDTO response = projetoMapper.toDto(projetoAtualizado);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/relatorio")
    @Operation(summary = "Gerar relatório resumido do portfólio")
    public ResponseEntity<RelatorioPortfolioDTO> gerarRelatorio() {
        RelatorioPortfolioDTO relatorio = projetoService.gerarRelatorioPortfolio();
        return ResponseEntity.ok(relatorio);
    }
}
