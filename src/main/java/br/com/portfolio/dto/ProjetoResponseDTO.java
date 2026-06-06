package br.com.portfolio.dto;

import br.com.portfolio.domain.RiscoProjeto;
import br.com.portfolio.domain.StatusProjeto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record ProjetoResponseDTO(
    Long id,
    String nome,
    LocalDate dataInicio,
    LocalDate previsaoTermino,
    LocalDate dataRealTermino,
    BigDecimal orcamento,
    String descricao,
    StatusProjeto status,
    Long idGerente,
    RiscoProjeto risco,
    Set<Long> membros
) {
}
