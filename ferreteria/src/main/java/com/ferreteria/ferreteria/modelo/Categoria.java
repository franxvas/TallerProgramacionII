package com.ferreteria.ferreteria.modelo;

import java.util.Collection;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.validation.constraints.NotBlank;

import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.Required;
import org.openxava.annotations.Stereotype;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members = "nombre; descripcion; productos")
@Tab(properties = "nombre, descripcion")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false, unique = true)
    String nombre;

    @Stereotype("MEMO")
    @Column(length = 500)
    String descripcion;

    @OneToMany(mappedBy = "categoria")
    @ListProperties("codigo, nombre, marca.nombre, unidadMedida, precioVenta, stockActual, estado")
    Collection<Producto> productos;
}
