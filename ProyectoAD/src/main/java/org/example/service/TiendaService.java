package org.example.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.model.*;
import org.example.repository.BaseRepository;
import org.example.util.JPAUtil;
import java.util.List;

public class TiendaService {

    // Repositorios tipados
    private BaseRepository<Producto> productoRepo = new BaseRepository<>(Producto.class);
    private BaseRepository<Categoria> categoriaRepo = new BaseRepository<>(Categoria.class);
    private BaseRepository<Proveedor> proveedorRepo = new BaseRepository<>(Proveedor.class);

    /**
     * Ejercicio 3: Crear datos iniciales (Relación 1-N Categoria-Producto)
     */
    public void crearDatosIniciales() {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // 1. Crear una Categoria
            Categoria cat = new Categoria("Electrónica");

            // 2. Crear Productos
            Producto p1 = new Producto("Smartphone X", 999.99);
            Producto p2 = new Producto("Auriculares Pro", 199.50);

            // 3. Asociar uno con otro
            cat.addProducto(p1);
            cat.addProducto(p2);

            // 4. Persistir Categoria
            categoriaRepo.persist(em, cat);

            tx.commit();
            System.out.println("Datos creados. Categoría ID: " + cat.getId());
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    /**
     * Ejercicio 4: Añadir Proveedor a Producto (Relación N-M)
     */
    public void addProveedorAProducto(Long idProveedor, Long idProducto) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Proveedor prov = proveedorRepo.findById(em, idProveedor);
            Producto prod = productoRepo.findById(em, idProducto);

            if (prov != null && prod != null) {
                // Usar helper de Producto
                prod.addProveedor(prov);
                // Guardar cambios
                productoRepo.merge(em, prod);
                System.out.println("Proveedor asignado al producto.");
            }

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}