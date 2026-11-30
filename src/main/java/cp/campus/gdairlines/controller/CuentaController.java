package cp.campus.gdairlines.controller;

import cp.campus.gdairlines.entity.Usuario;
import cp.campus.gdairlines.service.CuentasService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuenta")
@RequiredArgsConstructor
public class CuentaController {
    private final CuentasService cuentas;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public CuentasService.Cuenta registrar(@Valid @RequestBody CuentasService.Registro entrada) {
        return cuentas.registrar(entrada, Usuario.Rol.PASAJERO);
    }

    @GetMapping
    public ResponseEntity<CuentasService.Cuenta> sesion(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(principal == null
                ? null : CuentasService.Cuenta.desde(cuentas.obtener(principal.getName())));
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfToken> csrf(CsrfToken token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token);
    }
}
