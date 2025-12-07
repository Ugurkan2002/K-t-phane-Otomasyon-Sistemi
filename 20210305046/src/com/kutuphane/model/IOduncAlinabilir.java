package com.kutuphane.model;

/**
 * IOduncAlinabilir - Interface for borrowable items
 * Implements the Interface requirement from the project specifications
 */
public interface IOduncAlinabilir {
    /**
     * Checks if the item can be borrowed
     * @return true if the item is available for borrowing, false otherwise
     */
    boolean oduncAlinabilirMi();
}
