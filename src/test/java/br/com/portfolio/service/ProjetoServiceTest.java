package br.com.portfolio.service;

import br.com.portfolio.client.MembroFeignClient;
import br.com.portfolio.domain.Projeto;
import br.com.portfolio.domain.RiscoProjeto;
import br.com.portfolio.domain.StatusProjeto;
import br.com.portfolio.dto.MembroExternoDTO;
import br.com.portfolio.exception.RegraNegocioException;
import br.com.portfolio.repository.ProjetoRepository;
import br.com.portfolio.service.impl.ProjetoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private MembroFeignClient membroClient;

    @InjectMocks
    private ProjetoServiceImpl projetoService;

    @Test
    void deveCalcularRiscoBaixoCorretamente() {
        Projeto projeto = new Projeto();
        projeto.setOrcamento(new BigDecimal("90000.00"));
        projeto.setDataInicio(LocalDate.now());
        projeto.setPrevisaoTermino(LocalDate.now().plusMonths(2));
        
        assertEquals(RiscoProjeto.BAIXO, projeto.getRisco());
    }

    @Test
    void deveLancarExcecaoAoTentarExcluirProjetoIniciado() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setStatus(StatusProjeto.INICIADO);
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        
        assertThrows(RegraNegocioException.class, () -> projetoService.excluir(1L));
        verify(projetoRepository, never()).delete(projeto);
    }

    @Test
    void devePermitirTransicaoDeStatusValida() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setStatus(StatusProjeto.EM_ANALISE);
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.save(any(Projeto.class))).thenAnswer(i -> i.getArguments()[0]);
        
        Projeto atualizado = projetoService.alterarStatus(1L, StatusProjeto.ANALISE_REALIZADA);
        
        assertEquals(StatusProjeto.ANALISE_REALIZADA, atualizado.getStatus());
    }

    @Test
    void deveLancarExcecaoAoPularFaseDeStatus() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setStatus(StatusProjeto.EM_ANALISE);
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        
        assertThrows(RegraNegocioException.class, () -> projetoService.alterarStatus(1L, StatusProjeto.INICIADO));
    }

    @Test
    void deveLancarExcecaoAoAssociarMaisDe10Membros() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        Set<Long> membros = new HashSet<>();
        for (long i = 1; i <= 10; i++) {
            membros.add(i);
        }
        projeto.setMembros(membros);
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        
        assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 11L));
    }

    @Test
    void deveLancarExcecaoAoAssociarMembroNaoFuncionario() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setMembros(new HashSet<>());
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        
        MembroExternoDTO gerente = new MembroExternoDTO(2L, "Carlos", "gerente");
        when(membroClient.buscarPorId(2L)).thenReturn(gerente);
        
        assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 2L));
    }

    @Test
    void deveAssociarMembroComSucesso() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setMembros(new HashSet<>());
        
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        
        MembroExternoDTO funcionario = new MembroExternoDTO(2L, "Ana", "funcionário");
        when(membroClient.buscarPorId(2L)).thenReturn(funcionario);
        
        when(projetoRepository.countByMembrosContainsAndStatusNotIn(eq(2L), anyList())).thenReturn(1L);
        when(projetoRepository.save(any(Projeto.class))).thenAnswer(i -> i.getArguments()[0]);
        
        Projeto atualizado = projetoService.associarMembro(1L, 2L);
        
        assertTrue(atualizado.getMembros().contains(2L));
        verify(projetoRepository).save(projeto);
    }
}
