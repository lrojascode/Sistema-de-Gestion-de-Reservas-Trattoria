package cl.danoi.reservas.costeo.service;

import cl.danoi.reservas.costeo.dto.CosteoSimulacionDTO;
import org.springframework.stereotype.Service;

@Service
public class CosteoService {

    private static final double MARGEN_OBJETIVO = 0.70; // 70%

    public CosteoSimulacionDTO simularPrecioVenta(CosteoSimulacionDTO dto) {
        double costoIngredientes = dto.getIngredienteCosto();

        // Formula: Pv = Ci / (1 - 0.70) = Ci / 0.30
        double precioSugerido = costoIngredientes / (1 - MARGEN_OBJETIVO);

        // Redondear el precio para propositos comerciales en CLP
        double precioRedondeado = Math.ceil(precioSugerido);

        return CosteoSimulacionDTO.builder()
                .nombreReceta(dto.getNombreReceta() != null ? dto.getNombreReceta() : "Nueva Receta del Emporio")
                .ingredienteCosto(costoIngredientes)
                .precioVentaSugerido(precioRedondeado)
                .margenBruto(MARGEN_OBJETIVO * 100)
                .foodCostPercentage((1 - MARGEN_OBJETIVO) * 100)
                .build();
    }
}
