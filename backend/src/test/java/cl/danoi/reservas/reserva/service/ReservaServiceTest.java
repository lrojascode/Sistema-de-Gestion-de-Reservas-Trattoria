package cl.danoi.reservas.reserva.service;

import cl.danoi.reservas.common.exception.BusinessException;
import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.Zona;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.service.MesaService;
import cl.danoi.reservas.reserva.domain.EstadoReservaEnum;
import cl.danoi.reservas.reserva.domain.Reserva;
import cl.danoi.reservas.reserva.dto.ReservaRequestDTO;
import cl.danoi.reservas.reserva.dto.ReservaResponseDTO;
import cl.danoi.reservas.reserva.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private MesaService mesaService;

    @InjectMocks
    private ReservaServiceImpl reservaService;

    private Mesa mesaNonna;
    private Mesa mesaSalon;
    private ReservaRequestDTO requestNonna;
    private ReservaRequestDTO requestSalon;

    @BeforeEach
    public void setUp() {
        Zona zonaNonna = Zona.builder()
                .id(1L)
                .nombre(ZonaEnum.COMEDOR_NONNA)
                .descripcion("Comedor de la Nonna")
                .capacidadTotal(6)
                .build();

        Zona zonaSalon = Zona.builder()
                .id(2L)
                .nombre(ZonaEnum.SALON_PRINCIPAL)
                .descripcion("Salón Principal")
                .capacidadTotal(12)
                .build();

        mesaNonna = Mesa.builder()
                .id(1L)
                .numeroMesa(1)
                .capacidad(4)
                .zona(zonaNonna)
                .activa(true)
                .build();

        mesaSalon = Mesa.builder()
                .id(7L)
                .numeroMesa(7)
                .capacidad(4)
                .zona(zonaSalon)
                .activa(true)
                .build();

        requestNonna = new ReservaRequestDTO();
        requestNonna.setClienteNombre("Carlos");
        requestNonna.setClienteTelefono("+56911111111");
        requestNonna.setClienteEmail("carlos@danoi.cl");
        requestNonna.setFechaHora(LocalDateTime.now().plusDays(1).withHour(20).withMinute(30));
        requestNonna.setMesaId(1L);
        requestNonna.setUnirseClub(true);

        requestSalon = new ReservaRequestDTO();
        requestSalon.setClienteNombre("María");
        requestSalon.setClienteTelefono("+56922222222");
        requestSalon.setClienteEmail("maria@danoi.cl");
        requestSalon.setFechaHora(LocalDateTime.now().plusDays(1).withHour(20).withMinute(30));
        requestSalon.setMesaId(7L);
        requestSalon.setUnirseClub(false);
    }

    @Test
    public void testCrearReservaNonnaQuedaPendiente() {
        when(mesaService.getMesaEntityById(1L)).thenReturn(mesaNonna);
        when(reservaRepository.findConflictingReservations(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva r = invocation.getArgument(0);
            r.setId(10L);
            return r;
        });

        ReservaResponseDTO response = reservaService.crearReserva(requestNonna);

        assertNotNull(response);
        assertEquals(EstadoReservaEnum.PENDIENTE, response.getEstado());
        assertEquals("Carlos", response.getClienteNombre());
        assertTrue(response.getUnirseClub());
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }

    @Test
    public void testCrearReservaSalonQuedaConfirmada() {
        when(mesaService.getMesaEntityById(7L)).thenReturn(mesaSalon);
        when(reservaRepository.findConflictingReservations(eq(7L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva r = invocation.getArgument(0);
            r.setId(11L);
            return r;
        });

        ReservaResponseDTO response = reservaService.crearReserva(requestSalon);

        assertNotNull(response);
        assertEquals(EstadoReservaEnum.CONFIRMADA, response.getEstado());
        assertEquals("María", response.getClienteNombre());
        assertFalse(response.getUnirseClub());
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }

    @Test
    public void testCrearReservaConConflictoLanzaExcepcion() {
        when(mesaService.getMesaEntityById(1L)).thenReturn(mesaNonna);
        // Simulamos que ya hay una reserva activa que causa conflicto
        when(reservaRepository.findConflictingReservations(eq(1L), any(), any()))
                .thenReturn(List.of(new Reserva()));

        assertThrows(BusinessException.class, () -> {
            reservaService.crearReserva(requestNonna);
        });

        verify(reservaRepository, never()).save(any(Reserva.class));
    }
}
