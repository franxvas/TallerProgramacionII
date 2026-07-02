package com.ferreteria.ferreteria.modelo;

import java.math.BigDecimal;

import javax.persistence.Embeddable;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import org.openxava.annotations.Depends;
import org.openxava.annotations.DescriptionsList;
import org.openxava.annotations.Money;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.Required;

import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter @Setter
public class DetalleVenta {

    @Required
    @NotNull
    @ManyToOne(optional = false)
    @DescriptionsList(descriptionProperties = "codigo, nombre")
    Producto producto;

    @Required
    @Min(1)
    Integer cantidad = 1;

    @Money
    @Required
    @DecimalMin(value = "0.00")
    BigDecimal precioVenta;

    @Money
    @DecimalMin(value = "0.00")
    BigDecimal descuento = BigDecimal.ZERO;

    @Transient
    @ReadOnly
    @Money
    @Depends("cantidad, precioVenta, descuento")
    public BigDecimal getSubtotal() {
        if (cantidad == null || precioVenta == null) return BigDecimal.ZERO;
        BigDecimal bruto = precioVenta.multiply(BigDecimal.valueOf(cantidad));
        BigDecimal descuentoAplicado = descuento == null ? BigDecimal.ZERO : descuento;
        return bruto.subtract(descuentoAplicado);
    }

    void preparar() {
        if (producto == null) throw new IllegalStateException("Cada detalle de venta debe tener producto");
        if (cantidad == null || cantidad <= 0) throw new IllegalStateException("La cantidad de venta debe ser mayor que cero");
        if (precioVenta == null) precioVenta = producto.getPrecioVenta();
        if (precioVenta == null || precioVenta.signum() < 0) {
            throw new IllegalStateException("El precio de venta no puede ser negativo");
        }
        if (descuento == null) descuento = BigDecimal.ZERO;
        if (descuento.signum() < 0) throw new IllegalStateException("El descuento no puede ser negativo");
        if (getSubtotal().signum() < 0) throw new IllegalStateException("El descuento no puede superar el importe bruto");
    }
}
