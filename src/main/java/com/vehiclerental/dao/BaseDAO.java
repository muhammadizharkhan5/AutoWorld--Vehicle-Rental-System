package com.vehiclerental.dao;

import java.util.List;
import java.util.Optional;

public interface BaseDAO<T> {
    T save(T entity);
    boolean update(T entity);
    boolean delete(int id);
    Optional<T> findById(int id);
    List<T> findAll();
}