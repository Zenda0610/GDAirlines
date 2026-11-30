package cp.campus.gdairlines.service;

import cp.campus.gdairlines.dto.*;
import cp.campus.gdairlines.entity.Reserva;
import cp.campus.gdairlines.entity.Vuelo;
import cp.campus.gdairlines.repository.ReservaRepository;
import cp.campus.gdairlines.repository.VueloRepository;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ViajesService {
    public static final ZoneId ZONA = ZoneId.of("America/Bogota");

    private final VueloRepository vuelos;
    private final ReservaRepository reservas;
    private final CuentasService cuentas;

    @Transactional(readOnly = true)
    public List<VueloResponse> buscar(String origen, String destino, LocalDate fecha) {
        String desde = aeropuerto(origen);
        String hasta = aeropuerto(destino);
        if (desde.equals(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El origen y el destino deben ser distintos.");
        }

        LocalDateTime ahora = LocalDateTime.now(ZONA);
        if (fecha.isBefore(ahora.toLocalDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de viaje ya pasó.");
        }

        return vuelos.buscar(desde, hasta, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay(), ahora)
                .stream().map(VueloResponse::desde).toList();
    }

    @Transactional
    public ReservaResponse reservar(ReservaRequest solicitud, String correoCuenta) {
        Vuelo vuelo = vuelos.bloquear(solicitud.vueloId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El vuelo no existe."));

        OffsetDateTime ahora = OffsetDateTime.now(ZONA);
        if (!vuelo.getSalida().isAfter(ahora.toLocalDateTime()) || vuelo.getCupos() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El vuelo ya no está disponible.");
        }

        vuelo.ocuparCupo();
        String codigo = UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
        OffsetDateTime creadaEn = ahora.withOffsetSameInstant(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);
        Reserva reserva = new Reserva(codigo, vuelo, solicitud.nombre().strip(), solicitud.correo(), creadaEn,
                correoCuenta == null ? null : cuentas.obtener(correoCuenta));
        return ReservaResponse.desde(reservas.save(reserva));
    }

    @Transactional(readOnly = true)
    public ReservaResponse consultar(String codigo) {
        String normalizado = codigo.strip().toUpperCase(Locale.ROOT);
        if (!normalizado.matches("[0-9A-F]{32}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código debe contener 32 caracteres hexadecimales.");
        }

        return reservas.findById(normalizado).map(ReservaResponse::desde).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No encontramos una reserva con ese código."));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> historial(String correoCuenta) {
        return reservas.findAllByUsuario_CorreoOrderByCreadaEnDesc(correoCuenta)
                .stream().map(ReservaResponse::desde).toList();
    }

    private String aeropuerto(String valor) {
        String codigo = valor.strip().toUpperCase(Locale.ROOT);
        if (!codigo.matches("[A-Z]{3}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usa códigos de aeropuerto de tres letras.");
        }
        return codigo;
    }
}
