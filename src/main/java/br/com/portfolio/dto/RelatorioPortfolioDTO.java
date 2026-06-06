package br.com.portfolio.dto;

import br.com.portfolio.domain.StatusProjeto;
import java.math.BigDecimal;
import java.util.Map;

public record RelatorioPortfolioDTO(
    Map<StatusProjeto, Long> quantidadePorStatus,
    Map<StatusProjeto, BigDecimal> orcadoPorStatus,
    Double mediaDuracaoEncerradosEmDias,
    Long totalMembrosUnicos
) {
}
