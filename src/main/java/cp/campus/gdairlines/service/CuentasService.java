package cp.campus.gdairlines.service;

import cp.campus.gdairlines.entity.Usuario;
import cp.campus.gdairlines.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CuentasService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final EntityManager entities;

    @Override
    public UserDetails loadUserByUsername(String correo) {
        Usuario usuario = obtener(normalizar(correo));
        return User.withUsername(usuario.getCorreo()).password(usuario.getClaveHash())
                .roles(usuario.getRol().name()).build();
    }

    public Usuario obtener(String correo) {
        return usuarios.findById(correo).orElseThrow(() ->
                new UsernameNotFoundException("Cuenta inexistente."));
    }

    @Transactional
    public Cuenta registrar(Registro entrada, Usuario.Rol rol) {
        String correo = normalizar(entrada.correo());
        if (usuarios.existsById(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        }
        if (entrada.clave().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera 72 bytes.");
        }
        Usuario usuario = new Usuario(correo, entrada.nombre().strip(), encoder.encode(entrada.clave()), rol);
        entities.persist(usuario);
        return Cuenta.desde(usuario);
    }

    public boolean existe(String correo) {
        return usuarios.existsById(normalizar(correo));
    }

    private String normalizar(String correo) {
        return correo.strip().toLowerCase(Locale.ROOT);
    }

    public record Registro(@NotBlank @Size(max = 120) String nombre,
                           @NotBlank @Email @Size(max = 254) String correo,
                           @NotBlank @Size(min = 8, max = 72) String clave) {}

    public record Cuenta(String nombre, String correo, Usuario.Rol rol) {
        public static Cuenta desde(Usuario usuario) {
            return new Cuenta(usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
        }
    }
}
