package com.ferreteria.ferreteria.modelo;

import java.util.Collection;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.openxava.annotations.DefaultValueCalculator;
import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.Required;
import org.openxava.annotations.SearchKey;
import org.openxava.annotations.Stereotype;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;
import org.openxava.calculators.CurrentDateCalculator;

import com.ferreteria.ferreteria.validaciones.DocumentoIdentidad;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members =
    "Datos personales { documento; nombres, apellidos; telefono, correo; direccion } " +
    "Registro { fechaRegistro, estado } " +
    "ventas")
@Tab(properties = "documento, nombres, apellidos, telefono, correo, fechaRegistro, estado")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @SearchKey
    @Required
    @DocumentoIdentidad
    @Column(length = 11, nullable = false, unique = true)
    String documento;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false)
    String nombres;

    @Required
    @NotBlank
    @Column(length = 80, nullable = false)
    String apellidos;

    @Column(length = 30)
    String telefono;

    @Email
    @Column(length = 120)
    String correo;

    @Stereotype("MEMO")
    @Column(length = 300)
    String direccion;

    @ReadOnly
    @Temporal(TemporalType.DATE)
    @DefaultValueCalculator(CurrentDateCalculator.class)
    @Column(nullable = false)
    Date fechaRegistro;

    @Required
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    EstadoRegistro estado = EstadoRegistro.ACTIVO;

    @OneToMany(mappedBy = "cliente")
    @ListProperties("numero, fecha, vendedor.nombres, total")
    Collection<Venta> ventas;
}
