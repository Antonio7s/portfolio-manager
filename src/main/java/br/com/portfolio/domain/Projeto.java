package br.com.portfolio.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projeto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do projeto não pode estar vazio")
    @Column(nullable = false, length = 200)
    private String nome;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "previsao_termino")
    private LocalDate previsaoTermino;

    @Column(name = "data_real_termino")
    private LocalDate dataRealTermino;

    @Column(precision = 15, scale = 2)
    private BigDecimal orcamento;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatusProjeto status;

    @Column(name = "id_gerente")
    private Long idGerente;

    // Associação de IDs de membros da API Externa (Tabela Associativa)
    @ElementCollection
    @CollectionTable(name = "projeto_membro", joinColumns = @JoinColumn(name = "projeto_id"))
    @Column(name = "id_membro")
    @Builder.Default
    private Set<Long> membros = new HashSet<>();

    @Transient
    public RiscoProjeto getRisco() {
        if (orcamento == null && dataInicio == null && previsaoTermino == null) {
            return RiscoProjeto.MEDIO;
        }

        BigDecimal orcLimitBaixo = new BigDecimal("100000.00");
        BigDecimal orcLimitAlto = new BigDecimal("500000.00");

        long prazoMeses = 0;
        boolean possuiPrazo = (dataInicio != null && previsaoTermino != null);
        
        if (possuiPrazo) {
            prazoMeses = ChronoUnit.MONTHS.between(dataInicio, previsaoTermino);
        }

        boolean isOrcamentoAlto = orcamento != null && orcamento.compareTo(orcLimitAlto) > 0;
        boolean isPrazoAlto = possuiPrazo && prazoMeses > 6;

        if (isOrcamentoAlto || isPrazoAlto) {
            return RiscoProjeto.ALTO;
        }

        boolean isOrcamentoBaixo = orcamento != null && orcamento.compareTo(orcLimitBaixo) <= 0;
        boolean isPrazoBaixo = possuiPrazo && prazoMeses <= 3;

        if (isOrcamentoBaixo && isPrazoBaixo) {
            return RiscoProjeto.BAIXO;
        }

        return RiscoProjeto.MEDIO;
    }
}
