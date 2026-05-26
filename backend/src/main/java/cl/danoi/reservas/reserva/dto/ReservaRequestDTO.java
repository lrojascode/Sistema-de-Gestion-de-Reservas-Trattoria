package cl.danoi.reservas.reserva.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReservaRequestDTO {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String clienteNombre;

    @NotBlank(message = "El telefono del cliente es obligatorio")
    private String clienteTelefono;

    @Email(message = "El formato del email no es valido")
    private String clienteEmail;

    @NotNull(message = "La fecha y hora de la reserva son obligatorias")
    @FutureOrPresent(message = "La fecha y hora de la reserva deben ser en el presente o futuro")
    private LocalDateTime fechaHora;

    @NotNull(message = "El ID de la mesa es obligatorio")
    private Long mesaId;

    private Boolean unirseClub = false;

    private Boolean preseleccionaGnocchi = false;
}
