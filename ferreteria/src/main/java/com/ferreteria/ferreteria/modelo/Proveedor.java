package com.ferreteria.ferreteria.modelo;

import java.util.Collection;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import org.openxava.annotations.Hidden;
import org.openxava.annotations.ListProperties;
import org.openxava.annotations.Required;
import org.openxava.annotations.SearchKey;
import org.openxava.annotations.Stereotype;
import org.openxava.annotations.Tab;
import org.openxava.annotations.View;

import com.ferreteria.ferreteria.validaciones.Ruc;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
@View(members = "ruc; razonSocial; representante; telefono, correo; direccion; compras")
@Tab(properties = "ruc, razonSocial, representante, telefono, correo")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;

    @SearchKey
    @Required
    @Ruc
    @Column(length = 11, nullable = false, unique = true)
    String ruc;

    @Required
    @NotBlank
    @Column(length = 140, nullable = false)
    String razonSocial;

    @Column(length = 100)
    String representante;

    @Column(length = 30)
    String telefono;

    @Email
    @Column(length = 120)
    String correo;

    @Stereotype("MEMO")
    @Column(length = 300)
    String direccion;

    @OneToMany(mappedBy = "proveedor")
    @ListProperties("numero, fecha, total")
    Collection<Compra> compras;
}
