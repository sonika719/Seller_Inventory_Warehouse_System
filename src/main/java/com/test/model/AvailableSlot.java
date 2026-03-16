package com.test.model;

import java.time.LocalDate;

public class AvailableSlot {
    private final String warehouseId;
    private final LocalDate date;
    private final int availableCapacity;

    public AvailableSlot(String warehouseId, LocalDate date, int availableCapacity) {
        this.warehouseId = warehouseId;
        this.date = date;
        this.availableCapacity = availableCapacity;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getAvailableCapacity() {
        return availableCapacity;
    }

    @Override
    public String toString() {
        return "AvailableSlot{" +
                "warehouseId='" + warehouseId + '\'' +
                ", date=" + date +
                ", availableCapacity=" + availableCapacity +
                '}';
    }
}
