package cl.levelup.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Datos de despacho; se guardan dentro de la tabla de pedidos (columnas entrega_*). */
@Embeddable
public class DatosEntrega {

    @Column(name = "entrega_nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "entrega_email", nullable = false, length = 150)
    private String email;

    @Column(name = "entrega_telefono", nullable = false, length = 30)
    private String telefono;

    @Column(name = "entrega_region", nullable = false, length = 100)
    private String region;

    @Column(name = "entrega_comuna", nullable = false, length = 100)
    private String comuna;

    @Column(name = "entrega_calle", nullable = false, length = 150)
    private String calle;

    @Column(name = "entrega_numero", nullable = false, length = 20)
    private String numero;

    @Column(name = "entrega_departamento", length = 50)
    private String departamento;

    @Column(name = "entrega_referencias", length = 500)
    private String referencias;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = comuna;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getReferencias() {
        return referencias;
    }

    public void setReferencias(String referencias) {
        this.referencias = referencias;
    }
}
