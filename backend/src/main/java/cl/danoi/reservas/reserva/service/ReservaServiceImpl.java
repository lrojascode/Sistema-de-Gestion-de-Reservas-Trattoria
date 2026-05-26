package cl.danoi.reservas.reserva.service;

import cl.danoi.reservas.common.exception.BusinessException;
import cl.danoi.reservas.common.exception.ResourceNotFoundException;
import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.service.MesaService;
import cl.danoi.reservas.reserva.domain.EstadoReservaEnum;
import cl.danoi.reservas.reserva.domain.Reserva;
import cl.danoi.reservas.reserva.dto.ReservaRequestDTO;
import cl.danoi.reservas.reserva.dto.ReservaResponseDTO;
import cl.danoi.reservas.reserva.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final MesaService mesaService;

    @Override
    @Transactional
    public ReservaResponseDTO crearReserva(ReservaRequestDTO dto) {
        Mesa mesa = mesaService.getMesaEntityById(dto.getMesaId());

        if (!mesa.getActiva()) {
            throw new BusinessException("La mesa seleccionada no esta activa.");
        }

        // 1. Validar traslapes de horario (+/- 2 horas de diferencia)
        LocalDateTime startLimit = dto.getFechaHora().minusHours(2);
        LocalDateTime endLimit = dto.getFechaHora().plusHours(2);
        List<Reserva> conflictos = reservaRepository.findConflictingReservations(
                dto.getMesaId(), startLimit, endLimit);

        if (!conflictos.isEmpty()) {
            throw new BusinessException("La mesa #" + mesa.getNumeroMesa() + " ya cuenta con una reserva activa en el bloque horario seleccionado (estadia estandar de 2 horas).");
        }

        // 2. Determinar estado inicial segun la zona
        EstadoReservaEnum estadoInicial = EstadoReservaEnum.CONFIRMADA;
        if (mesa.getZona().getNombre() == ZonaEnum.COMEDOR_NONNA) {
            estadoInicial = EstadoReservaEnum.PENDIENTE; // Requiere confirmacion manual
        }

        // 3. Regla del 29: Dia del Gnocchi
        boolean esDiaDelGnocchi = dto.getFechaHora().getDayOfMonth() == 29;
        boolean preseleccionaGnocchi = dto.getPreseleccionaGnocchi() != null && dto.getPreseleccionaGnocchi();

        if (esDiaDelGnocchi && preseleccionaGnocchi) {
            System.out.println("HITO 29: El cliente " + dto.getClienteNombre() + " ha pre-seleccionado sus Gnocchis de la Fortuna!");
        }

        Reserva reserva = Reserva.builder()
                .clienteNombre(dto.getClienteNombre())
                .clienteTelefono(dto.getClienteTelefono())
                .clienteEmail(dto.getClienteEmail())
                .fechaHora(dto.getFechaHora())
                .mesa(mesa)
                .unirseClub(dto.getUnirseClub() != null && dto.getUnirseClub())
                .preseleccionaGnocchi(esDiaDelGnocchi && preseleccionaGnocchi)
                .estado(estadoInicial)
                .build();

        Reserva savedReserva = reservaRepository.save(reserva);
        return ReservaResponseDTO.fromEntity(savedReserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponseDTO> getReservasPorFecha(LocalDate fecha) {
        LocalDateTime startOfDay = fecha.atStartOfDay();
        LocalDateTime endOfDay = fecha.atTime(23, 59, 59);

        return reservaRepository.findByFecha(startOfDay, endOfDay).stream()
                .map(ReservaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservaResponseDTO cambiarEstado(Long id, EstadoReservaEnum estado) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));

        reserva.setEstado(estado);
        Reserva updatedReserva = reservaRepository.save(reserva);
        return ReservaResponseDTO.fromEntity(updatedReserva);
    }
}
