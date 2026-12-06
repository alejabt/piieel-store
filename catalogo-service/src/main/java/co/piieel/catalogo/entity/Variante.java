package co.piieel.catalogo.entity;

import co.piieel.catalogo.service.Precios;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;

/**
 * Tabla C de la rúbrica (FK a producto y a talla): la prenda concreta que se vende.
 * Precio, costo y origen van aquí porque cambian dentro de un mismo modelo.
 */
@Entity
@DynamicUpdate // al editar solo escribe lo que cambió, para no pisar el stock
@Table(name = "variante")
public class Variante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    /** Vacía solo cuando la pieza es un PANTALON suelto. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talla_blusa_id")
    private Talla tallaBlusa;

    /** Vacía solo cuando la pieza es una BLUSA suelta. En tallas combinadas difiere de la blusa. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talla_pantalon_id")
    private Talla tallaPantalon;

    @Column(nullable = false, length = 60)
    private String color;

    @Column(length = 200)
    private String descripcion;

    // columnDefinition evita el tipo ENUM de MySQL, que obliga a alterar la tabla al agregar un valor
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private Pieza pieza = Pieza.CONJUNTO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private Tela tela = Tela.ESTANDAR;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private Genero genero = Genero.MUJER;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    /** Algunas prendas de un modelo rebajado se venden a precio pleno, como las compradas para revender. */
    @Column(name = "aplica_descuento", nullable = false)
    @ColumnDefault("1")
    private boolean aplicaDescuento = true;

    /** Puede no conocerse todavía. */
    @Column(precision = 12, scale = 2)
    private BigDecimal costo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private Origen origen = Origen.PROPIO;

    @Column(nullable = false)
    private int stock;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo = 1;

    /** Porcentaje que se le descuenta a esta prenda. */
    public int descuentoPct() {
        return aplicaDescuento ? producto.getDescuentoPct() : 0;
    }

    public BigDecimal precioFinal() {
        return Precios.conDescuento(precio, descuentoPct());
    }

    /** Talla para mostrar: "S" en un conjunto normal, "S-M" en tallas combinadas (blusa-pantalón). */
    public String tallaTexto() {
        if (tallaBlusa == null) {
            return tallaPantalon == null ? "" : tallaPantalon.getNombre();
        }
        if (tallaPantalon == null || tallaPantalon.getId().equals(tallaBlusa.getId())) {
            return tallaBlusa.getNombre();
        }
        return tallaBlusa.getNombre() + "-" + tallaPantalon.getNombre();
    }

    public Long getId() {
        return id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Talla getTallaBlusa() {
        return tallaBlusa;
    }

    public void setTallaBlusa(Talla tallaBlusa) {
        this.tallaBlusa = tallaBlusa;
    }

    public Talla getTallaPantalon() {
        return tallaPantalon;
    }

    public void setTallaPantalon(Talla tallaPantalon) {
        this.tallaPantalon = tallaPantalon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public Tela getTela() {
        return tela;
    }

    public void setTela(Tela tela) {
        this.tela = tela;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public boolean isAplicaDescuento() {
        return aplicaDescuento;
    }

    public void setAplicaDescuento(boolean aplicaDescuento) {
        this.aplicaDescuento = aplicaDescuento;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public Origen getOrigen() {
        return origen;
    }

    public void setOrigen(Origen origen) {
        this.origen = origen;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
}
