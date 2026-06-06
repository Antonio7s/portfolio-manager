package br.com.portfolio.repository;

import br.com.portfolio.domain.Projeto;
import br.com.portfolio.domain.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long>, JpaSpecificationExecutor<Projeto> {
    
    long countByMembrosContainsAndStatusNotIn(Long idMembro, List<StatusProjeto> statusList);
}
