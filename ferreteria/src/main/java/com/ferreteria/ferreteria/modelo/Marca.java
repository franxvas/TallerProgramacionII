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
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members = "nombre, paisOrigen; productos")
@Tab(properties = "nombre, paisOrigen")
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false, unique = true)
    String nombre;

    @Column(length = 60)
    String paisOrigen;

    @OneToMany(mappedBy = "marca")
    @ListProperties("codigo, nombre, categoria.nombre, unidadMedida, precioVenta, stockActual, estado")
    Collection<Producto> productos;
}
