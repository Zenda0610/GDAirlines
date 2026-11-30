package cp.campus.gdairlines.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ReservaRequest(@NotNull @Positive Long vueloId,
                             @NotBlank @Size(max = 120) String nombre,
                             @NotBlank @Email @Size(max = 254) String correo) {
}
