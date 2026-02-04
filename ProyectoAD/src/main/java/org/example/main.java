package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.model.Producto;
import org.example.model.Proveedor; // Necesario para el Ejercicio 4
import org.example.service.TiendaService; // Necesario para Ejercicios 3 y 4
import org.example.util.JPAUtil;


    /**
     * Ejercicio 1 – Ciclo de vida de una entidad
     * En este main se prueban en orden: persist, find, managed, detach, merge, remove.
     */
    public static void main(String[] args) {

        System.out.println("=== COMIENZO EJERCICIO 1: CICLO DE VIDA ===");

        Long productoId;

        // 1. persist(): transient -> managed -> commit
        // Crea el producto y lo guarda. Devuelve su ID.
        productoId = crearProducto();

        // 2. find() + modificación MANAGED (sin usar merge)
        // Recupera por ID y modifica precio. Al hacer commit se actualiza solo.
        modificarProductoManaged(productoId);

        // 3. detach(): Modificar una entidad DETACHED NO debe persistir
        // 4. merge(): Volver a asociar una entidad DETACHED para guardar cambios
        probarDetach(productoId);

        // 5. remove(): Eliminar la entidad
        eliminarProducto(productoId);

        System.out.println("=== FIN EJERCICIO 1 ===\n");


        // -------------------------------------------------------------
        // EJERCICIOS 3 y 4: ARQUITECTURA SERVICE / REPOSITORY
        // -------------------------------------------------------------
        System.out.println("=== COMIENZO EJERCICIOS 3 y 4: SERVICE Y REPOSITORY ===");

        // Instanciamos el servicio
        TiendaService servicio = new TiendaService();

        // Ejercicio 3: Crear Categoría y Productos (1-N)
        servicio.crearDatosIniciales();

        // Preparación Ejercicio 4: Crear un proveedor extra para probar
        Long idProveedor = crearProveedorDePrueba();

        // Ejercicio 4: Asignar Proveedor a Producto (N-M)
        // Asumimos que crearDatosIniciales generó productos con ID 1 o 2 (si la BBDD estaba vacía)
        // Si no, habría que buscar un ID válido. Usamos 1L como ejemplo.
        servicio.addProveedorAProducto(idProveedor, 1L);

        // Cierre final de la fábrica
        JPAUtil.shutdown();
    }

    // ==========================================
    // MÉTODOS DEL EJERCICIO 1 (Ciclo de Vida)
    // ==========================================

    /**
     * Paso 1: Crear un producto y persistirlo (TRANSIENT -> MANAGED)
     */
    private static Long crearProducto() {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Producto p = new Producto("Baliza v16", 44.99);
            System.out.println("1. [Persist] Producto creado (TRANSIENT): " + p);

            em.persist(p); // Pasa a MANAGED
            tx.commit();   // Se ejecuta el INSERT

            System.out.println("   [Persist] Producto guardado (MANAGED) con ID: " + p.getId());
            return p.getId();

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close(); // La entidad pasa a DETACHED
        }
    }

    /**
     * Paso 2: find() + modificar estando MANAGED
     */
    private static void modificarProductoManaged(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Producto p = em.find(Producto.class, id); // Pasa a MANAGED
            System.out.println("2. [Managed] Precio original: " + p.getPrecio());

            p.setPrecio(19.99); // Modificación en memoria (Dirty Checking)
            System.out.println("   [Managed] Precio modificado en memoria a: 19.99");

            tx.commit(); // Hibernate detecta el cambio y hace UPDATE automático
            System.out.println("   [Managed] Commit realizado (Update automático).");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Paso 3 y 4: detach() y merge()
     */
    private static void probarDetach(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // Recuperar el producto con find()
            Producto p = em.find(Producto.class, id);

            // Llamar a detach() -> Pasa a DETACHED
            em.detach(p);

            // Modificar el precio estando DETACHED
            p.setPrecio(999.99);
            System.out.println("3. [Detach] Precio cambiado a 999.99 en objeto DETACHED.");

            tx.commit(); // NO debe haber UPDATE en base de datos
            System.out.println("   [Detach] Commit realizado. (No debería haber cambios en BBDD).");

            // --- Nueva transacción para el Merge ---
            tx.begin();

            // Llamar a merge() -> Devuelve una copia MANAGED y actualiza BBDD
            // El objeto 'p' sigue detached, 'pManaged' es el conectado
            Producto pManaged = em.merge(p);
            System.out.println("4. [Merge] Merge ejecutado. Entidad re-asociada.");

            tx.commit(); // Ahora SÍ se hace el UPDATE
            System.out.println("   [Merge] Commit realizado. El precio 999.99 se ha guardado.");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Paso 5: remove()
     */
    private static void eliminarProducto(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Recuperar el producto con find()
            Producto p = em.find(Producto.class, id);

            if (p != null) {
                // Llamar a remove() -> Pasa a REMOVED
                em.remove(p);
                System.out.println("5. [Remove] Producto marcado para eliminar.");
            }

            tx.commit(); // Se ejecuta el DELETE
            System.out.println("   [Remove] Commit realizado. Producto eliminado de BBDD.");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ==========================================
    // EXTRA: Helper para Ejercicio 4
    // ==========================================
    private static Long crearProveedorDePrueba() {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        Long id = null;
        try {
            tx.begin();
            Proveedor p = new Proveedor("Tech Solutions S.L.");
            em.persist(p);
            tx.commit();
            id = p.getId();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
        } finally {
            em.close();
        }
        return id;
    }
