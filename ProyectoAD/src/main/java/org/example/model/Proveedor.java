package org.example.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String empresa;

    // Lado inverso de la relación N-M
    @ManyToMany(mappedBy = "proveedores")
    private Set<Producto> productos = new HashSet<>();

    //Constructor vacío
    public Proveedor() {

    }
    //Constructor que necesitemos
    public Proveedor(String empresa) {
        this.empresa = empresa;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getEmpresa() {
        return empresa;
    }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
    public Set<Producto> getProductos() {
        return productos;
    }
    public void setProductos(Set<Producto> productos) {
        this.productos = productos;
    }
}