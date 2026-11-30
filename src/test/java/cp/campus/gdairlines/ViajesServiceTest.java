package cp.campus.gdairlines;

import cp.campus.gdairlines.dto.ReservaRequest;
import cp.campus.gdairlines.entity.Reserva;
import cp.campus.gdairlines.entity.Usuario;
import cp.campus.gdairlines.entity.Vuelo;
import cp.campus.gdairlines.repository.ReservaRepository;
import cp.campus.gdairlines.repository.VueloRepository;
import cp.campus.gdairlines.service.CuentasService;
import cp.campus.gdairlines.service.ViajesService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ViajesServiceTest {
    private final VueloRepository vuelos = mock(VueloRepository.class);
    private final ReservaRepository reservas = mock(ReservaRepository.class);
    private final CuentasService cuentas = mock(CuentasService.class);
    private final ViajesService viajes = new ViajesService(vuelos, reservas, cuentas);
    private final ReservaRequest solicitud = new ReservaRequest(1L, "Ana", "ana@example.com");

    @Test
    void pierdeElUltimoCupoSinGuardarOtraReserva() {
        when(vuelos.bloquear(1L)).thenReturn(Optional.of(vuelo(0)));
        var error = assertThrows(ResponseStatusException.class, () -> viajes.reservar(solicitud, null));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verifyNoInteractions(reservas);
    }

    @Test
    void asociaLaReservaAlUsuarioAutenticado() {
        var usuario = new Usuario("cuenta@example.com", "Ana", "hash", Usuario.Rol.PASAJERO);
        Vuelo vuelo = vuelo(1);
        when(vuelos.bloquear(1L)).thenReturn(Optional.of(vuelo));
        when(cuentas.obtener(usuario.getCorreo())).thenReturn(usuario);
        when(reservas.save(any(Reserva.class))).thenAnswer(invocacion -> {
            Reserva reserva = invocacion.getArgument(0);
            assertSame(usuario, reserva.getUsuario());
            assertEquals(solicitud.correo(), reserva.getCorreo());
            return reserva;
        });

        assertNotNull(viajes.reservar(solicitud, usuario.getCorreo()).codigo());
        assertEquals(0, vuelo.getCupos());
    }

    private Vuelo vuelo(int cupos) {
        var salida = LocalDateTime.now(ViajesService.ZONA).plusDays(1);
        return new Vuelo("GD101", "BOG", "MDE", salida, salida.plusHours(1), BigDecimal.TEN, cupos);
    }
}
