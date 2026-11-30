package cp.campus.gdairlines.dto;

import cp.campus.gdairlines.entity.Vuelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloResponse(long id, String numero, String origen, String destino,
                            LocalDateTime salida, LocalDateTime llegada, BigDecimal precio, int cupos) {
    public static VueloResponse desde(Vuelo vuelo) {
        return new VueloResponse(vuelo.getId(), vuelo.getNumero(), vuelo.getOrigen(),
                vuelo.getDestino(), vuelo.getSalida(), vuelo.getLlegada(), vuelo.getPrecio(), vuelo.getCupos());
    }
}
