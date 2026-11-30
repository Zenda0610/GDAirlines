package cp.campus.gdairlines.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {
    public enum Rol { PASAJERO, ADMIN }

    @Id
    @Column(length = 254)
    private String correo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String claveHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Rol rol;

    public Usuario(String correo, String nombre, String claveHash, Rol rol) {
        this.correo = correo;
        this.nombre = nombre;
        this.claveHash = claveHash;
        this.rol = rol;
    }
}
