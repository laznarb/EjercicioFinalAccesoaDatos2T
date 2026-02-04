package org.example.repository;

import jakarta.persistence.EntityManager;
import java.util.List;

public class BaseRepository<T> {
    private Class<T> type;

    public BaseRepository(Class<T> type) {
        this.type = type;
    }

    // findById
    public T findById(EntityManager em, Long id) {
        return em.find(type, id);
    }

    // persist
    public void persist(EntityManager em, T entity) {
        em.persist(entity);
    }

    // merge
    public T merge(EntityManager em, T entity) {
        return em.merge(entity);
    }

    // remove
    public void remove(EntityManager em, T entity) {
        em.remove(entity);
    }

    // findAll
    public List<T> findAll(EntityManager em) {
        return em.createQuery("FROM " + type.getSimpleName(), type).getResultList();
    }
}