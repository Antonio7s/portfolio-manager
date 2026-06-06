package br.com.portfolio.service;

import br.com.portfolio.domain.Projeto;
import br.com.portfolio.domain.StatusProjeto;
import br.com.portfolio.dto.RelatorioPortfolioDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjetoService {
    Projeto salvar(Projeto projeto);
    Projeto buscarPorId(Long id);
    void excluir(Long id);
    Projeto alterarStatus(Long id, StatusProjeto novoStatus);
    Projeto associarMembro(Long idProjeto, Long idMembro);
    Page<Projeto> buscarComFiltros(String nome, StatusProjeto status, Pageable pageable);
    RelatorioPortfolioDTO gerarRelatorioPortfolio();
}
