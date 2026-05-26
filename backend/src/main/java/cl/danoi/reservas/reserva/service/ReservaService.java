package cl.danoi.reservas.reserva.service;

import cl.danoi.reservas.reserva.domain.EstadoReservaEnum;
import cl.danoi.reservas.reserva.dto.ReservaRequestDTO;
import cl.danoi.reservas.reserva.dto.ReservaResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface ReservaService {
    ReservaResponseDTO crearReserva(ReservaRequestDTO dto);
    List<ReservaResponseDTO> getReservasPorFecha(LocalDate fecha);
    ReservaResponseDTO cambiarEstado(Long id, EstadoReservaEnum estado);
}
