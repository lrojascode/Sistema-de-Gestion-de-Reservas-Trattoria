package cl.danoi.reservas.mesa.service;

import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.dto.MesaRequestDTO;
import cl.danoi.reservas.mesa.dto.MesaResponseDTO;

import java.util.List;

public interface MesaService {
    List<MesaResponseDTO> getAllMesas();
    List<MesaResponseDTO> getMesasByZona(ZonaEnum zona);
    MesaResponseDTO createMesa(MesaRequestDTO dto);
    Mesa getMesaEntityById(Long id);
}
