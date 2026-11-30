package cp.campus.gdairlines.dto;

import cp.campus.gdairlines.entity.Reserva;

public record ReservaAdminResponse(ReservaResponse itinerario, String nombre, String correo) {
    public static ReservaAdminResponse desde(Reserva reserva) {
        return new ReservaAdminResponse(ReservaResponse.desde(reserva), reserva.getNombre(), reserva.getCorreo());
    }
}
