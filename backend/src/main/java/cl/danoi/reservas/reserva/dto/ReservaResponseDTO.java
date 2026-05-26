package cl.danoi.reservas.reserva.dto;

import cl.danoi.reservas.reserva.domain.EstadoReservaEnum;
import cl.danoi.reservas.reserva.domain.Reserva;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class ReservaResponseDTO {
    private Long id;
    private String clienteNombre;
    private String clienteTelefono;
    private String clienteEmail;
    private LocalDateTime fechaHora;
    private Long mesaId;
    private Integer numeroMesa;
    private Integer capacidadMesa;
    private ZonaEnum zona;
    private String zonaDescripcion;
    private Boolean unirseClub;
    private Boolean preseleccionaGnocchi;
    private EstadoReservaEnum estado;
    private LocalDateTime creadoEn;

    public static ReservaResponseDTO fromEntity(Reserva reserva) {
        return ReservaResponseDTO.builder()
                .id(reserva.getId())
                .clienteNombre(reserva.getClienteNombre())
                .clienteTelefono(reserva.getClienteTelefono())
                .clienteEmail(reserva.getClienteEmail())
                .fechaHora(reserva.getFechaHora())
                .mesaId(reserva.getMesa().getId())
                .numeroMesa(reserva.getMesa().getNumeroMesa())
                .capacidadMesa(reserva.getMesa().getCapacidad())
                .zona(reserva.getMesa().getZona().getNombre())
                .zonaDescripcion(reserva.getMesa().getZona().getDescripcion())
                .unirseClub(reserva.getUnirseClub())
                .preseleccionaGnocchi(reserva.getPreseleccionaGnocchi())
                .estado(reserva.getEstado())
                .creadoEn(reserva.getCreadoEn())
                .build();
    }
}
