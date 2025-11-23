package com.mtbs.dao;

import com.mtbs.exception.MTBSException;
import com.mtbs.model.Persistable;
import java.util.List;

public interface GenericDAO<T extends Persistable> {
    void create(T entity) throws MTBSException;

    T read(String id) throws MTBSException;

    void update(T entity) throws MTBSException;

    void delete(String id) throws MTBSException;

    List<T> findAll() throws MTBSException;
}
