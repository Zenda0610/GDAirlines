package cp.campus.gdairlines.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vuelos", indexes = @Index(columnList = "origen,destino,salida"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vuelo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 24)
    private String numero;

    @Column(nullable = false, length = 3)
    private String origen;

    @Column(nullable = false, length = 3)
    private String destino;

    @Column(nullable = false)
    private LocalDateTime salida;

    @Column(nullable = false)
    private LocalDateTime llegada;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private int cupos;

    public Vuelo(String numero, String origen, String destino, LocalDateTime salida,
                 LocalDateTime llegada, BigDecimal precio, int cupos) {
        this.numero = numero;
        this.origen = origen;
        this.destino = destino;
        this.salida = salida;
        this.llegada = llegada;
        this.precio = precio;
        this.cupos = cupos;
    }

    public void actualizarDesde(Vuelo datos) {
        this.numero = datos.numero;
        this.origen = datos.origen;
        this.destino = datos.destino;
        this.salida = datos.salida;
        this.llegada = datos.llegada;
        this.precio = datos.precio;
        this.cupos = datos.cupos;
    }

    public void ocuparCupo() {
        if (cupos <= 0) {
            throw new IllegalStateException("El vuelo no tiene cupos disponibles.");
        }
        cupos--;
    }
}
