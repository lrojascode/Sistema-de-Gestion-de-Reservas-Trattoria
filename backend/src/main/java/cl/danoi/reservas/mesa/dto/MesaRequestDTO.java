package cl.danoi.reservas.mesa.dto;

import cl.danoi.reservas.mesa.domain.ZonaEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MesaRequestDTO {
    @NotNull(message = "El numero de mesa es obligatorio")
    @Min(value = 1, message = "El numero de mesa debe ser al menos 1")
    private Integer numeroMesa;

    @NotNull(message = "La capacidad es obligatoria")
    @Min(value = 1, message = "La capacidad de la mesa debe ser al menos 1")
    @Max(value = 30, message = "La capacidad de la mesa no puede superar los 30 asientos")
    private Integer capacidad;

    @NotNull(message = "La zona es obligatoria")
    private ZonaEnum zona;
}
