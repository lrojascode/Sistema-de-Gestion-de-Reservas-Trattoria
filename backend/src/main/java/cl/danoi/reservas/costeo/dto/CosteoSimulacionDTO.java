package cl.danoi.reservas.costeo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CosteoSimulacionDTO {
    private String nombreReceta;

    @NotNull(message = "El costo de los ingredientes es obligatorio")
    @Positive(message = "El costo de los ingredientes debe ser mayor a 0")
    private Double ingredienteCosto;

    private Double precioVentaSugerido;
    private Double margenBruto;
    private Double foodCostPercentage;
}
