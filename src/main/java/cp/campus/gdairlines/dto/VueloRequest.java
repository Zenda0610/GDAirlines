package cp.campus.gdairlines.dto;

import cp.campus.gdairlines.entity.Vuelo;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VueloRequest(@NotBlank @Size(max = 24) String numero,
                           @NotBlank @Pattern(regexp = "[A-Z]{3}") String origen,
                           @NotBlank @Pattern(regexp = "[A-Z]{3}") String destino,
                           @NotNull LocalDateTime salida,
                           @NotNull LocalDateTime llegada,
                           @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal precio,
                           @NotNull @PositiveOrZero Integer cupos) {
    public Vuelo crear() {
        return new Vuelo(numero.strip(), origen, destino, salida, llegada, precio, cupos);
    }
}
