package sptech.school.backend.mapper;

import sptech.school.backend.dto.barraca.BarracaResponseDto;
import sptech.school.backend.entity.Barraca;

public class BarracaMapper {

    public static BarracaResponseDto toResponse(Barraca barraca) {
        return new BarracaResponseDto(
                barraca.getId(),
                barraca.getNome(),
                barraca.getResponsavel(),
                barraca.getStatus(),
                barraca.getObservacao()
        );
    }
}
