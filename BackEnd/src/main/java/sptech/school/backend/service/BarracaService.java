package sptech.school.backend.service;

import org.springframework.stereotype.Service;

import sptech.school.backend.dto.barraca.BarracaRequestDto;
import sptech.school.backend.dto.barraca.BarracaResponseDto;
import sptech.school.backend.entity.Barraca;
import sptech.school.backend.exception.BarracaNaoEncontradaException;
import sptech.school.backend.mapper.BarracaMapper;
import sptech.school.backend.repository.BarracaRepository;

import java.util.List;

@Service
public class BarracaService {

    private final BarracaRepository barracaRepository;

    public BarracaService(BarracaRepository barracaRepository) {
        this.barracaRepository = barracaRepository;
    }

    public List<BarracaResponseDto> listar() {
        return barracaRepository.listar()
                .stream()
                .map(BarracaMapper::toResponse)
                .toList();
    }

    public BarracaResponseDto buscarPorId(Integer id) {
        Barraca barraca = barracaRepository.buscarPorId(id)
                .orElseThrow(() -> new BarracaNaoEncontradaException("Barraca não encontrada"));

        return BarracaMapper.toResponse(barraca);
    }

    public BarracaResponseDto cadastrar(BarracaRequestDto dto) {
        validarNomeDisponivel(dto.getNome(), null);

        Barraca barraca = new Barraca(
                null,
                dto.getNome().trim(),
                dto.getResponsavel().trim(),
                normalizarStatus(dto.getStatus()),
                dto.getObservacao()
        );

        Integer id = barracaRepository.cadastrar(barraca);
        barraca.setId(id);

        return BarracaMapper.toResponse(barraca);
    }

    public BarracaResponseDto atualizar(Integer id, BarracaRequestDto dto) {
        Barraca barraca = barracaRepository.buscarPorId(id)
                .orElseThrow(() -> new BarracaNaoEncontradaException("Barraca não encontrada"));

        validarNomeDisponivel(dto.getNome(), id);

        barraca.setNome(dto.getNome().trim());
        barraca.setResponsavel(dto.getResponsavel().trim());
        barraca.setStatus(normalizarStatus(dto.getStatus()));
        barraca.setObservacao(dto.getObservacao());

        if (!barracaRepository.atualizar(barraca)) {
            throw new BarracaNaoEncontradaException("Não foi possível atualizar a barraca");
        }

        return BarracaMapper.toResponse(barraca);
    }

    public void excluir(Integer id) {
        if (!barracaRepository.excluir(id)) {
            throw new BarracaNaoEncontradaException("Barraca não encontrada");
        }
    }

    private void validarNomeDisponivel(String nome, Integer idAtual) {
        barracaRepository.buscarPorNome(nome.trim())
                .filter(outra -> !outra.getId().equals(idAtual))
                .ifPresent(outra -> {
                    throw new IllegalArgumentException("Já existe uma barraca com este nome");
                });
    }

    private String normalizarStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ATIVA";
        }

        String normalizado = status.trim().toUpperCase();
        if (!normalizado.equals("ATIVA") && !normalizado.equals("INATIVA")) {
            throw new IllegalArgumentException("Status inválido");
        }

        return normalizado;
    }
}
