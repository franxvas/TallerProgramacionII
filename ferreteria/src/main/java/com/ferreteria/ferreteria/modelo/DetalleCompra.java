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
public class DetalleCompra {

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
    BigDecimal precioCompra;

    @Transient
    @ReadOnly
    @Money
    @Depends("cantidad, precioCompra")
    public BigDecimal getSubtotal() {
        if (cantidad == null || precioCompra == null) return BigDecimal.ZERO;
        return precioCompra.multiply(BigDecimal.valueOf(cantidad));
    }

    void preparar() {
        if (producto == null) throw new IllegalStateException("Cada detalle de compra debe tener producto");
        if (cantidad == null || cantidad <= 0) throw new IllegalStateException("La cantidad de compra debe ser mayor que cero");
        if (precioCompra == null) precioCompra = producto.getPrecioCompra();
        if (precioCompra == null || precioCompra.signum() < 0) {
            throw new IllegalStateException("El precio de compra no puede ser negativo");
        }
    }
}
