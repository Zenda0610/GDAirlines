package cp.campus.gdairlines.service;

import cp.campus.gdairlines.dto.*;
import cp.campus.gdairlines.entity.Vuelo;
import cp.campus.gdairlines.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdministracionService {
    private final VueloRepository vuelos;
    private final ReservaRepository reservas;

    @Transactional(readOnly = true)
    public List<VueloResponse> vuelos() {
        return vuelos.findAllByOrderBySalidaAscIdAsc().stream().map(VueloResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaAdminResponse> reservas() {
        return reservas.findAllByOrderByCreadaEnDesc().stream().map(ReservaAdminResponse::desde).toList();
    }

    @Transactional
    public VueloResponse crear(VueloRequest entrada) {
        validar(entrada);
        return VueloResponse.desde(vuelos.save(entrada.crear()));
    }

    @Transactional
    public VueloResponse actualizar(long id, VueloRequest entrada) {
        validar(entrada);
        Vuelo vuelo = editable(id);
        vuelo.actualizarDesde(entrada.crear());
        return VueloResponse.desde(vuelo);
    }

    @Transactional
    public void eliminar(long id) {
        vuelos.delete(editable(id));
    }

    private Vuelo editable(long id) {
        Vuelo vuelo = vuelos.bloquear(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El vuelo no existe."));
        if (reservas.existsByVuelo_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El vuelo tiene reservas y su itinerario debe conservarse.");
        }
        return vuelo;
    }

    private void validar(VueloRequest entrada) {
        if (entrada.origen().equals(entrada.destino()) || !entrada.llegada().isAfter(entrada.salida())
                || !entrada.salida().isAfter(LocalDateTime.now(ViajesService.ZONA))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Elige una ruta distinta y una llegada posterior a la salida futura.");
        }
    }
}
