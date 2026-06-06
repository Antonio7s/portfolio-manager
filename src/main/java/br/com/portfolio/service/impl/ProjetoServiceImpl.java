package br.com.portfolio.service.impl;

import br.com.portfolio.client.MembroFeignClient;
import br.com.portfolio.domain.Projeto;
import br.com.portfolio.domain.StatusProjeto;
import br.com.portfolio.dto.MembroExternoDTO;
import br.com.portfolio.dto.RelatorioPortfolioDTO;
import br.com.portfolio.exception.EntidadeNaoEncontradaException;
import br.com.portfolio.exception.RegraNegocioException;
import br.com.portfolio.repository.ProjetoRepository;
import br.com.portfolio.service.ProjetoService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final MembroFeignClient membroClient;

    @Override
    @Transactional
    public Projeto salvar(Projeto projeto) {
        if (projeto.getStatus() == null) {
            projeto.setStatus(StatusProjeto.EM_ANALISE);
        }
        return projetoRepository.save(projeto);
    }

    @Override
    @Transactional(readOnly = true)
    public Projeto buscarPorId(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Projeto não encontrado com o id: " + id));
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        Projeto projeto = buscarPorId(id);
        
        StatusProjeto status = projeto.getStatus();
        if (status == StatusProjeto.INICIADO || 
            status == StatusProjeto.EM_ANDAMENTO || 
            status == StatusProjeto.ENCERRADO) {
            throw new RegraNegocioException("Não é possível excluir um projeto com o status: " + status);
        }
        
        projetoRepository.delete(projeto);
    }

    @Override
    @Transactional
    public Projeto alterarStatus(Long id, StatusProjeto novoStatus) {
        Projeto projeto = buscarPorId(id);
        
        if (!projeto.getStatus().podeTransicionarPara(novoStatus)) {
            throw new RegraNegocioException("Transição de status inválida de " + projeto.getStatus() + " para " + novoStatus);
        }
        
        projeto.setStatus(novoStatus);
        return projetoRepository.save(projeto);
    }

    @Override
    @Transactional
    public Projeto associarMembro(Long idProjeto, Long idMembro) {
        Projeto projeto = buscarPorId(idProjeto);

        if (projeto.getMembros().size() >= 10) {
            throw new RegraNegocioException("O projeto já atingiu o limite máximo de 10 membros.");
        }

        MembroExternoDTO membro;
        try {
            membro = membroClient.buscarPorId(idMembro);
            if (membro == null) {
                throw new RegraNegocioException("Membro não encontrado na API.");
            }
        } catch (Exception e) {
            throw new RegraNegocioException("Erro ao buscar membro na API externa: " + e.getMessage());
        }

        String atribuicao = membro.atribuicao() != null ? membro.atribuicao().toLowerCase() : "";
        if (!atribuicao.equals("funcionário") && !atribuicao.equals("funcionario")) {
            throw new RegraNegocioException("Apenas membros com a atribuição de funcionário podem ser associados ao projeto.");
        }

        List<StatusProjeto> statusInativos = List.of(StatusProjeto.ENCERRADO, StatusProjeto.CANCELADO);
        long projetosAtivos = projetoRepository.countByMembrosContainsAndStatusNotIn(idMembro, statusInativos);
        
        if (projetosAtivos >= 3) {
            throw new RegraNegocioException("O membro já está alocado no limite máximo de 3 projetos ativos.");
        }

        projeto.getMembros().add(idMembro);
        return projetoRepository.save(projeto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Projeto> buscarComFiltros(String nome, StatusProjeto status, Pageable pageable) {
        return projetoRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (nome != null && !nome.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public RelatorioPortfolioDTO gerarRelatorioPortfolio() {
        List<Projeto> projetos = projetoRepository.findAll();

        Map<StatusProjeto, Long> quantidadePorStatus = projetos.stream()
                .filter(p -> p.getStatus() != null)
                .collect(Collectors.groupingBy(Projeto::getStatus, Collectors.counting()));

        Map<StatusProjeto, BigDecimal> orcadoPorStatus = projetos.stream()
                .filter(p -> p.getStatus() != null)
                .collect(Collectors.groupingBy(
                        Projeto::getStatus,
                        Collectors.mapping(
                                p -> p.getOrcamento() != null ? p.getOrcamento() : BigDecimal.ZERO,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        Double mediaDuracaoEncerrados = projetos.stream()
                .filter(p -> p.getStatus() == StatusProjeto.ENCERRADO)
                .filter(p -> p.getDataInicio() != null && p.getDataRealTermino() != null)
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getDataInicio(), p.getDataRealTermino()))
                .average()
                .orElse(0.0);

        Long totalMembrosUnicos = projetos.stream()
                .flatMap(p -> p.getMembros().stream())
                .distinct()
                .count();

        return new RelatorioPortfolioDTO(
                quantidadePorStatus,
                orcadoPorStatus,
                mediaDuracaoEncerrados,
                totalMembrosUnicos
        );
    }
}
