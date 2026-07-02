package com.ferreteria.ferreteria.cuadrosmando;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collection;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import org.openxava.annotations.LargeDisplay;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.Money;
import org.openxava.annotations.SimpleList;
import org.openxava.annotations.View;
import org.openxava.jpa.XPersistence;

import com.ferreteria.ferreteria.modelo.Producto;

@View(members =
    "cantidadProductos, cantidadClientes, cantidadProveedores; " +
    "ventasDelDia, comprasDelDia; " +
    "productosSinStock, productosBajoStock; " +
    "alertasInventario")
public class CuadroMando {

    @LargeDisplay(icon = "package-variant-closed")
    public String getCantidadProductos() {
        return contar("select count(p) from Producto p");
    }

    @LargeDisplay(icon = "account-multiple")
    public String getCantidadClientes() {
        return contar("select count(c) from Cliente c");
    }

    @LargeDisplay(icon = "truck-delivery")
    public String getCantidadProveedores() {
        return contar("select count(p) from Proveedor p");
    }

    @Money
    @LargeDisplay(icon = "cash-register")
    public BigDecimal getVentasDelDia() {
        return sumarDelDia("select sum(v.total) from Venta v where v.fecha = :hoy");
    }

    @Money
    @LargeDisplay(icon = "cart-arrow-down")
    public BigDecimal getComprasDelDia() {
        return sumarDelDia("select sum(c.total) from Compra c where c.fecha = :hoy");
    }

    @LargeDisplay(icon = "alert-circle")
    public String getProductosSinStock() {
        return contar("select count(p) from Producto p where p.stockActual <= 0");
    }

    @LargeDisplay(icon = "alert")
    public String getProductosBajoStock() {
        return contar("select count(p) from Producto p where p.stockActual > 0 and p.stockActual < p.stockMinimo");
    }

    @SimpleList
    @ListProperties("codigo, nombre, categoria.nombre, marca.nombre, stockActual, stockMinimo")
    public Collection<Producto> getAlertasInventario() {
        TypedQuery<Producto> query = manager().createQuery(
            "select p from Producto p where p.stockActual <= 0 or p.stockActual < p.stockMinimo order by p.stockActual asc",
            Producto.class);
        query.setMaxResults(15);
        return query.getResultList();
    }

    String contar(String jpql) {
        return manager().createQuery(jpql).getSingleResult().toString();
    }

    BigDecimal sumarDelDia(String jpql) {
        BigDecimal total = (BigDecimal) manager()
            .createQuery(jpql)
            .setParameter("hoy", Date.valueOf(LocalDate.now()))
            .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }

    EntityManager manager() {
        return XPersistence.getManager();
    }
}
