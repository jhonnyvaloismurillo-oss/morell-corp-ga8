package co.morell.proveedor.auth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import co.morell.proveedor.cliente.entity.Persona;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_persona",
                nullable = false, unique = true)
    private Persona persona;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column(name = "nombre_usuario",
            nullable = false, unique = true, length = 60)
    private String nombreUsuario;

    @JsonIgnore
    @Column(name = "clave_hash",
            nullable = false, length = 255)
    private String claveHash;

    @Column(nullable = false)
    private Boolean estado = true;

    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Long getIdUsuario() { return idUsuario; }

    public Persona getPersona() { return persona; }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public Rol getRol() { return rol; }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    @JsonIgnore
    public String getClaveHash() { return claveHash; }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public Boolean getEstado() { return estado; }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
