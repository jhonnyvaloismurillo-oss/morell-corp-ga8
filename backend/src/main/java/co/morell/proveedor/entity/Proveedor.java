package co.morell.proveedor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;
/** Mapeo explícito de la tabla existente en EV01. */
@Entity
@Table(name = "proveedor")
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long idProveedor;
    public Long getIdProveedor() {
        return idProveedor;
    }
    @NotBlank
    @Size(max = 20)
    @Column(name = "nit", length = 20, nullable = false, unique = true)
    private String nit;
    @NotBlank
    @Size(max = 120)
    @Column(name = "razon_social", length = 120, nullable = false)
    private String razonSocial;
    @Size(max = 100)
    @Column(name = "contacto", length = 100)
    private String contacto;
    @Size(max = 20)
    @jakarta.validation.constraints.Pattern(regexp = "^(?:|[+]?[0-9 ()-]*[0-9][0-9 ()-]*)$", message = "Telefono invalido")
    @Column(name = "telefono", length = 20)
    private String telefono;
    @Size(max = 120)
    @Email
    @Column(name = "correo", length = 120)
    private String correo;
    @Size(max = 180)
    @Column(name = "direccion", length = 180)
    private String direccion;
    @NotNull
    @Column(name = "estado", nullable = false)
    private Boolean estado = true;
    public String getNit() {
        return nit;
    }
    public void setNit(String nit) {
        this.nit = nit;
    }
    public String getRazonSocial() {
        return razonSocial;
    }
    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }
    public String getContacto() {
        return contacto;
    }
    public void setContacto(String contacto) {
        this.contacto = contacto;
    }
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public Boolean getEstado() {
        return estado;
    }
    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
