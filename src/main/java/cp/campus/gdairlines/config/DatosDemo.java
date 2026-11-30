package cp.campus.gdairlines.config;

import cp.campus.gdairlines.entity.Vuelo;
import cp.campus.gdairlines.repository.VueloRepository;
import cp.campus.gdairlines.service.ViajesService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("demo")
public class DatosDemo {
    @Bean
    ApplicationRunner crearVuelos(VueloRepository vuelos) {
        return args -> {
            if (vuelos.count() > 0) {
                return;
            }

            LocalDate primerDia = LocalDate.now(ViajesService.ZONA).plusDays(1);
            List<Vuelo> catalogo = new ArrayList<>();
            for (int dia = 0; dia < 14; dia++) {
                LocalDate fecha = primerDia.plusDays(dia);
                catalogo.add(vuelo("GD101", "BOG", "MDE", fecha.atTime(8, 10), 159900, 8));
                catalogo.add(vuelo("GD103", "BOG", "MDE", fecha.atTime(15, 35), 189900, 5));
                catalogo.add(vuelo("GD102", "MDE", "BOG", fecha.atTime(11, 20), 169900, 8));
                catalogo.add(vuelo("GD201", "BOG", "CTG", fecha.atTime(9, 15), 249900, 6));
                catalogo.add(vuelo("GD202", "CTG", "BOG", fecha.atTime(13, 45), 229900, 6));
            }
            vuelos.saveAll(catalogo);
        };
    }

    private Vuelo vuelo(String numero, String origen, String destino, LocalDateTime salida, long precio, int cupos) {
        String numeroUnico = numero + "-" + salida.toLocalDate();
        int minutos = origen.equals("CTG") || destino.equals("CTG") ? 90 : 60;
        return new Vuelo(numeroUnico, origen, destino, salida, salida.plusMinutes(minutos),
                BigDecimal.valueOf(precio), cupos);
    }
}
