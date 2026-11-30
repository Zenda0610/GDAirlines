package cp.campus.gdairlines.dto;

import cp.campus.gdairlines.entity.Reserva;
import cp.campus.gdairlines.entity.Vuelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record ReservaResponse(String codigo, String numeroVuelo, String origen, String destino,
                              LocalDateTime salida, LocalDateTime llegada,
                              BigDecimal precioConfirmado, OffsetDateTime creadaEn) {
    public static ReservaResponse desde(Reserva reserva) {
        Vuelo vuelo = reserva.getVuelo();
        return new ReservaResponse(reserva.getCodigo(), vuelo.getNumero(), vuelo.getOrigen(),
                vuelo.getDestino(), vuelo.getSalida(), vuelo.getLlegada(),
                reserva.getPrecioConfirmado(), reserva.getCreadaEn());
    }
}
