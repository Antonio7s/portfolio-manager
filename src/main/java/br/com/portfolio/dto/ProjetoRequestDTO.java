package br.com.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoRequestDTO(
    @NotBlank(message = "O nome do projeto é obrigatório.")
    String nome,
    
    LocalDate dataInicio,
    
    LocalDate previsaoTermino,
    
    LocalDate dataRealTermino,
    
    @NotNull(message = "O orçamento do projeto é obrigatório.")
    BigDecimal orcamento,
    
    String descricao,
    
    Long idGerente
) {
}
