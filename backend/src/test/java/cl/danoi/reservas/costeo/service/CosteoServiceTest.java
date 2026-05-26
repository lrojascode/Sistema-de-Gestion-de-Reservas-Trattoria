package cl.danoi.reservas.costeo.service;

import cl.danoi.reservas.costeo.dto.CosteoSimulacionDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CosteoServiceTest {

    private final CosteoService costeoService = new CosteoService();

    @Test
    public void testSimularPrecioVentaDaNoiSpec() {
        CosteoSimulacionDTO request = CosteoSimulacionDTO.builder()
                .nombreReceta("Agnolotti de Alcachofas")
                .ingredienteCosto(3000.0)
                .build();

        CosteoSimulacionDTO response = costeoService.simularPrecioVenta(request);

        assertNotNull(response);
        assertEquals("Agnolotti de Alcachofas", response.getNombreReceta());
        assertEquals(3000.0, response.getIngredienteCosto());
        assertEquals(10000.0, response.getPrecioVentaSugerido());
        assertEquals(70.0, response.getMargenBruto());
        assertEquals(30.0, response.getFoodCostPercentage());
    }
}
