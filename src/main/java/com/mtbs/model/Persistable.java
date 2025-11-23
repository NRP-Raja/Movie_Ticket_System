package com.mtbs.model;

import java.io.Serializable;

/**
 * Interface for entities that can be persisted.
 * Ensures they are Serializable and have a unique ID.
 */
public interface Persistable extends Serializable {
    String getId();
}
