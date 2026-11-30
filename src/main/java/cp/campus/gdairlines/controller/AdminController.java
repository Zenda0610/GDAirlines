package cp.campus.gdairlines.controller;

import cp.campus.gdairlines.dto.*;
import cp.campus.gdairlines.service.AdministracionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdministracionService admin;

    @GetMapping("/vuelos")
    public List<VueloResponse> vuelos() {
        return admin.vuelos();
    }

    @GetMapping("/reservas")
    public ResponseEntity<List<ReservaAdminResponse>> reservas() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(admin.reservas());
    }

    @PostMapping("/vuelos")
    @ResponseStatus(HttpStatus.CREATED)
    public VueloResponse crear(@RequestBody @Valid VueloRequest entrada) {
        return admin.crear(entrada);
    }

    @PutMapping("/vuelos/{id}")
    public VueloResponse actualizar(@PathVariable long id, @RequestBody @Valid VueloRequest entrada) {
        return admin.actualizar(id, entrada);
    }

    @DeleteMapping("/vuelos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id) {
        admin.eliminar(id);
    }
}
