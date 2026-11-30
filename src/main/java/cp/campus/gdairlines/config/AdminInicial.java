package cp.campus.gdairlines.config;

import cp.campus.gdairlines.entity.Usuario;
import cp.campus.gdairlines.service.CuentasService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminInicial {
    @Bean
    ApplicationRunner crearAdministrador(CuentasService cuentas, Validator validator,
            @Value("${GD_ADMIN_CORREO:}") String correo, @Value("${GD_ADMIN_CLAVE:}") String clave) {
        return args -> {
            if (correo.isBlank() && clave.isBlank()) {
                return;
            }
            var registro = new CuentasService.Registro("Administración GDAirlines", correo, clave);
            if (!validator.validate(registro).isEmpty()) {
                throw new IllegalStateException("Configura un correo y contraseña válidos para el administrador.");
            }
            if (!cuentas.existe(correo)) {
                cuentas.registrar(registro, Usuario.Rol.ADMIN);
            } else if (cuentas.loadUserByUsername(correo).getAuthorities().stream()
                    .noneMatch(autoridad -> autoridad.getAuthority().equals("ROLE_ADMIN"))) {
                throw new IllegalStateException("El correo de administración ya está registrado como pasajero.");
            }
        };
    }
}
