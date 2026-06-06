package br.com.portfolio.mapper;

import br.com.portfolio.domain.Projeto;
import br.com.portfolio.dto.ProjetoRequestDTO;
import br.com.portfolio.dto.ProjetoResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjetoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "membros", ignore = true)
    Projeto toEntity(ProjetoRequestDTO dto);

    ProjetoResponseDTO toDto(Projeto entity);
}
