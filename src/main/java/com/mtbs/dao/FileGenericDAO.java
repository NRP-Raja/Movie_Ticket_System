package com.mtbs.dao;

import com.mtbs.exception.MTBSException;
import com.mtbs.model.Persistable;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class FileGenericDAO<T extends Persistable> implements GenericDAO<T> {
    private final String fileName;
    private Map<String, T> dataMap;

    public FileGenericDAO(String fileName) {
        this.fileName = "data/" + fileName;
        this.dataMap = new HashMap<>();
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(fileName);
        if (!file.exists()) {
            // Create data directory if it doesn't exist
            File dir = file.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<T> list = (List<T>) ois.readObject();
            for (T item : list) {
                dataMap.put(item.getId(), item);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data from " + fileName + ": " + e.getMessage());
            // If file is corrupted or empty, start fresh
        }
    }

    private void saveData() throws MTBSException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(new ArrayList<>(dataMap.values()));
        } catch (IOException e) {
            throw new MTBSException("Error saving data to " + fileName, e);
        }
    }

    @Override
    public void create(T entity) throws MTBSException {
        dataMap.put(entity.getId(), entity);
        saveData();
    }

    @Override
    public T read(String id) {
        return dataMap.get(id);
    }

    @Override
    public void update(T entity) throws MTBSException {
        if (dataMap.containsKey(entity.getId())) {
            dataMap.put(entity.getId(), entity);
            saveData();
        } else {
            throw new MTBSException("Entity with ID " + entity.getId() + " not found.");
        }
    }

    @Override
    public void delete(String id) throws MTBSException {
        if (dataMap.remove(id) != null) {
            saveData();
        } else {
            throw new MTBSException("Entity with ID " + id + " not found.");
        }
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(dataMap.values());
    }
}
