package cp.campus.gdairlines.controller;

import cp.campus.gdairlines.dto.*;
import cp.campus.gdairlines.service.ViajesService;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ViajesController {
    private final ViajesService viajes;

    @GetMapping("/vuelos")
    public List<VueloResponse> buscar(@RequestParam String origen, @RequestParam String destino,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return viajes.buscar(origen, destino, fecha);
    }

    @PostMapping("/reservas")
    public ResponseEntity<ReservaResponse> reservar(@Valid @RequestBody ReservaRequest solicitud, Principal principal) {
        ReservaResponse reserva = viajes.reservar(solicitud, principal == null ? null : principal.getName());
        return ResponseEntity.created(URI.create("/api/reservas/" + reserva.codigo()))
                .cacheControl(CacheControl.noStore()).body(reserva);
    }

    @GetMapping("/reservas/mias")
    public ResponseEntity<List<ReservaResponse>> historial(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(viajes.historial(principal.getName()));
    }

    @GetMapping("/reservas/{codigo}")
    public ResponseEntity<ReservaResponse> consultar(@PathVariable String codigo) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(viajes.consultar(codigo));
    }
}
