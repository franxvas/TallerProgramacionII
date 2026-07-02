package com.ferreteria.ferreteria.modelo;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.openxava.annotations.DescriptionsList;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.Money;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.Required;
import org.openxava.annotations.SearchKey;
import org.openxava.annotations.Stereotype;
import org.openxava.annotations.Tab;
import org.openxava.annotations.Tabs;
import org.openxava.annotations.View;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members =
    "Datos generales { codigo, codigoBarras; nombre; descripcion; categoria, marca; unidadMedida, estado } " +
    "Precios { precioCompra, precioVenta } " +
    "Inventario { stockActual, stockMinimo }")
@Tabs({
    @Tab(properties = "codigo, nombre, categoria.nombre, marca.nombre, unidadMedida, precioVenta, stockActual, stockMinimo, agotado, bajoStock, estado"),
    @Tab(name = "Inventario", properties = "codigo, nombre, categoria.nombre, marca.nombre, stockActual, stockMinimo, agotado, bajoStock",
        defaultOrder = "${stockActual} asc")
})
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @SearchKey
    @Required
    @NotBlank
    @Column(length = 30, nullable = false, unique = true)
    String codigo;

    @Required
    @NotBlank
    @Column(length = 120, nullable = false)
    String nombre;

    @Stereotype("MEMO")
    @Column(length = 800)
    String descripcion;

    @Required
    @NotNull
    @ManyToOne(optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Categoria categoria;

    @Required
    @NotNull
    @ManyToOne(optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Marca marca;

    @Required
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    UnidadMedida unidadMedida = UnidadMedida.UNIDAD;

    @Money
    @Required
    @NotNull
    @DecimalMin(value = "0.00")
    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal precioCompra = BigDecimal.ZERO;

    @Money
    @Required
    @NotNull
    @DecimalMin(value = "0.00")
    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal precioVenta = BigDecimal.ZERO;

    @Required
    @Min(0)
    @Column(nullable = false)
    Integer stockActual = 0;

    @Required
    @Min(0)
    @Column(nullable = false)
    Integer stockMinimo = 0;

    @Required
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    EstadoRegistro estado = EstadoRegistro.ACTIVO;

    @Column(length = 60, unique = true)
    String codigoBarras;

    @ReadOnly
    public boolean isAgotado() {
        return stockActual != null && stockActual <= 0;
    }

    @ReadOnly
    public boolean isBajoStock() {
        return stockActual != null && stockMinimo != null && stockActual > 0 && stockActual < stockMinimo;
    }

    void aumentarStock(int cantidad) {
        stockActual = stockActual == null ? cantidad : stockActual + cantidad;
    }

    void disminuirStock(int cantidad) {
        int actual = stockActual == null ? 0 : stockActual;
        int nuevoStock = actual - cantidad;
        if (nuevoStock < 0) {
            throw new IllegalStateException("Stock insuficiente para el producto " + codigo + " - " + nombre);
        }
        stockActual = nuevoStock;
    }
}
