package com.ferreteria.ferreteria.modelo;

import java.math.BigDecimal;
import java.util.Collection;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.Money;
import org.openxava.annotations.Required;
import org.openxava.annotations.SearchKey;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members =
    "Datos personales { nombres, apellidos; cargo, usuario; correo, telefono } " +
    "Laboral { salario, estado } " +
    "ventas")
@Tab(properties = "nombres, apellidos, cargo, usuario, correo, telefono, salario, estado")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false)
    String nombres;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false)
    String apellidos;

    @Required
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    CargoEmpleado cargo = CargoEmpleado.VENDEDOR;

    @SearchKey
    @Required
    @NotBlank
    @Column(length = 50, nullable = false, unique = true)
    String usuario;

    @Email
    @Column(length = 120)
    String correo;

    @Column(length = 30)
    String telefono;

    @Money
    @DecimalMin(value = "0.00")
    @Column(precision = 15, scale = 2)
    BigDecimal salario = BigDecimal.ZERO;

    @Required
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    EstadoRegistro estado = EstadoRegistro.ACTIVO;

    @OneToMany(mappedBy = "vendedor")
    @ListProperties("numero, fecha, cliente.documento, cliente.nombres, total")
    Collection<Venta> ventas;
}
