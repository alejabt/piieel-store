package co.piieel.catalogo.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla A de la rúbrica: modelo de uniforme (Coral Vital, Renova, Azur...).
 * El precio exacto, el costo y el stock están en cada {@link Variante}.
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    /** Precio "desde" que se muestra en el catálogo; se recalcula al cambiar las variantes. */
    @Column(name = "precio_desde", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioDesde = BigDecimal.ZERO;

    @Column(name = "descuento_pct", nullable = false)
    private int descuentoPct;

    @Column(nullable = false)
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "linea_id", nullable = false)
    private Linea linea;

    @OneToMany(mappedBy = "producto")
    @OrderBy("id")
    private List<Variante> variantes = new ArrayList<>();

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden, id")
    private List<ImagenProducto> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "producto", cascade = CascadeType.REMOVE)
    private List<EnlaceCampana> enlaces = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioDesde() {
        return precioDesde;
    }

    public void setPrecioDesde(BigDecimal precioDesde) {
        this.precioDesde = precioDesde;
    }

    public int getDescuentoPct() {
        return descuentoPct;
    }

    public void setDescuentoPct(int descuentoPct) {
        this.descuentoPct = descuentoPct;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Linea getLinea() {
        return linea;
    }

    public void setLinea(Linea linea) {
        this.linea = linea;
    }

    public List<Variante> getVariantes() {
        return variantes;
    }

    public List<ImagenProducto> getImagenes() {
        return imagenes;
    }

    public List<EnlaceCampana> getEnlaces() {
        return enlaces;
    }
}
