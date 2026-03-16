package com.test.model;

import java.time.LocalDate;
import java.util.Map;

public class SlotReservation {
    private final String reservationId;
    private final String sellerId;
    private final String warehouseId;
    private LocalDate date;
    private final Map<String,Integer> productQuantities;
    private final int totalUnits;
    private final double cost;

    public SlotReservation(String reservationId, String sellerId, String warehouseId, LocalDate date, Map<String, Integer> productQuantities, int totalUnits, double cost) {
        this.reservationId = reservationId;
        this.sellerId = sellerId;
        this.warehouseId = warehouseId;
        this.productQuantities = productQuantities;
        this.totalUnits = totalUnits;
        this.cost = cost;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public LocalDate getDate() {
        return date;
    }

    public Map<String, Integer> getProductQuantities() {
        return productQuantities;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public double getCost() {
        return cost;
    }
}
