package cl.danoi.reservas.mesa.dto;

import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class MesaResponseDTO {
    private Long id;
    private Integer numeroMesa;
    private Integer capacidad;
    private ZonaEnum zona;
    private String zonaDescripcion;
    private Boolean activa;

    public static MesaResponseDTO fromEntity(Mesa mesa) {
        return MesaResponseDTO.builder()
                .id(mesa.getId())
                .numeroMesa(mesa.getNumeroMesa())
                .capacidad(mesa.getCapacidad())
                .zona(mesa.getZona().getNombre())
                .zonaDescripcion(mesa.getZona().getDescripcion())
                .activa(mesa.getActiva())
                .build();
    }
}
