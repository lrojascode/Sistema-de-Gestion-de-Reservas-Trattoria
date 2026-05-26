package cl.danoi.reservas.mesa.service;

import cl.danoi.reservas.common.exception.BusinessException;
import cl.danoi.reservas.common.exception.ResourceNotFoundException;
import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.Zona;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.dto.MesaRequestDTO;
import cl.danoi.reservas.mesa.dto.MesaResponseDTO;
import cl.danoi.reservas.mesa.repository.MesaRepository;
import cl.danoi.reservas.mesa.repository.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MesaServiceImpl implements MesaService {

    private final MesaRepository mesaRepository;
    private final ZonaRepository zonaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MesaResponseDTO> getAllMesas() {
        return mesaRepository.findAll().stream()
                .map(MesaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MesaResponseDTO> getMesasByZona(ZonaEnum zona) {
        return mesaRepository.findByZonaNombreAndActivaTrue(zona).stream()
                .map(MesaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MesaResponseDTO createMesa(MesaRequestDTO dto) {
        if (mesaRepository.findByNumeroMesa(dto.getNumeroMesa()).isPresent()) {
            throw new BusinessException("La mesa numero " + dto.getNumeroMesa() + " ya existe.");
        }

        Zona zona = zonaRepository.findByNombre(dto.getZona())
                .orElseThrow(() -> new ResourceNotFoundException("La zona especificada no existe: " + dto.getZona()));

        Mesa mesa = Mesa.builder()
                .numeroMesa(dto.getNumeroMesa())
                .capacidad(dto.getCapacidad())
                .zona(zona)
                .activa(true)
                .build();

        Mesa savedMesa = mesaRepository.save(mesa);
        return MesaResponseDTO.fromEntity(savedMesa);
    }

    @Override
    @Transactional(readOnly = true)
    public Mesa getMesaEntityById(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada con ID: " + id));
    }
}
