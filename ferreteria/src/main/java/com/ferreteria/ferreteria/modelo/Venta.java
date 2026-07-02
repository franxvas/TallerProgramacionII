package com.ferreteria.ferreteria.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PostLoad;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.openxava.annotations.DefaultValueCalculator;
import org.openxava.annotations.DescriptionsList;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.Money;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.Required;
import org.openxava.annotations.Stereotype;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;
import org.openxava.calculators.CurrentDateCalculator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members =
    "Cabecera { numero; fecha; cliente; vendedor; observaciones } " +
    "detalles; " +
    "Totales { total }")
@Tab(properties = "numero, fecha, cliente.documento, cliente.nombres, vendedor.usuario, total")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @Required
    @NotBlank
    @Column(length = 30, nullable = false, unique = true)
    String numero;

    @Required
    @Temporal(TemporalType.DATE)
    @DefaultValueCalculator(CurrentDateCalculator.class)
    @Column(nullable = false)
    Date fecha;

    @Required
    @NotNull
    @ManyToOne(optional = false)
    @DescriptionsList(descriptionProperties = "documento, nombres, apellidos")
    Cliente cliente;

    @Required
    @NotNull
    @ManyToOne(optional = false)
    @DescriptionsList(descriptionProperties = "usuario, nombres, apellidos")
    Empleado vendedor;

    @Stereotype("MEMO")
    @Column(length = 600)
    String observaciones;

    @Valid
    @ElementCollection
    @ListProperties("producto.codigo, producto.nombre, cantidad, precioVenta, descuento, subtotal")
    Collection<DetalleVenta> detalles = new ArrayList<>();

    @ReadOnly
    @Money
    @DecimalMin(value = "0.00")
    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal total = BigDecimal.ZERO;

    @Transient
    Map<Long, Integer> cantidadesOriginales = new HashMap<>();

    @Transient
    Map<Long, Producto> productosOriginales = new HashMap<>();

    @PostLoad
    void recordarCantidadesOriginales() {
        cantidadesOriginales = cantidadesPorProducto();
        productosOriginales = productosPorId();
    }

    @PrePersist
    void antesDeCrear() {
        prepararDocumento();
        aplicarMovimientoStock(new HashMap<Long, Integer>());
        recordarCantidadesOriginales();
    }

    @PreUpdate
    void antesDeActualizar() {
        prepararDocumento();
        aplicarMovimientoStock(cantidadesOriginales == null ? new HashMap<Long, Integer>() : cantidadesOriginales);
        recordarCantidadesOriginales();
    }

    void prepararDocumento() {
        if (cliente == null) throw new IllegalStateException("La venta debe tener cliente");
        if (vendedor == null) throw new IllegalStateException("La venta debe tener vendedor");
        if (detalles == null || detalles.isEmpty()) throw new IllegalStateException("La venta debe tener al menos un detalle");

        BigDecimal acumulado = BigDecimal.ZERO;
        for (DetalleVenta detalle : detalles) {
            detalle.preparar();
            acumulado = acumulado.add(detalle.getSubtotal());
        }
        total = acumulado;
    }

    void aplicarMovimientoStock(Map<Long, Integer> cantidadesAnteriores) {
        Map<Long, Integer> cantidadesActuales = cantidadesPorProducto();
        Map<Long, Producto> productos = productosPorId();
        if (productosOriginales != null) productos.putAll(productosOriginales);

        Set<Long> productosAjustables = new HashSet<>();
        productosAjustables.addAll(cantidadesActuales.keySet());
        productosAjustables.addAll(cantidadesAnteriores.keySet());

        for (Long productoId : productosAjustables) {
            Producto producto = productos.get(productoId);
            int actual = cantidadesActuales.getOrDefault(productoId, 0);
            int anterior = cantidadesAnteriores.getOrDefault(productoId, 0);
            int diferencia = actual - anterior;
            if (diferencia > 0) producto.disminuirStock(diferencia);
            if (diferencia < 0) producto.aumentarStock(Math.abs(diferencia));
        }
    }

    Map<Long, Integer> cantidadesPorProducto() {
        Map<Long, Integer> resultado = new HashMap<>();
        if (detalles == null) return resultado;
        for (DetalleVenta detalle : detalles) {
            if (detalle == null || detalle.getProducto() == null) continue;
            Long productoId = detalle.getProducto().getId();
            if (productoId == null) continue;
            resultado.put(productoId, resultado.getOrDefault(productoId, 0) + detalle.getCantidad());
        }
        return resultado;
    }

    Map<Long, Producto> productosPorId() {
        Map<Long, Producto> resultado = new HashMap<>();
        if (detalles == null) return resultado;
        for (DetalleVenta detalle : detalles) {
            if (detalle == null || detalle.getProducto() == null || detalle.getProducto().getId() == null) continue;
            resultado.put(detalle.getProducto().getId(), detalle.getProducto());
        }
        return resultado;
    }
}
