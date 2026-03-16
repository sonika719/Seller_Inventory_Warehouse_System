package com.test.model;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Warehouse {
    private final String warehouseId;
    private final Map<LocalDate,Integer> dailyCapacity;


    public Warehouse(String warehouseId, Map<LocalDate, Integer> dailyCapacity) {
        this.warehouseId = warehouseId;
        this.dailyCapacity = new ConcurrentHashMap<>(dailyCapacity);
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public Map<LocalDate, Integer> getDailyCapacity() {
        return dailyCapacity;
    }
    public void addCapacity(LocalDate date, int capacity){
        dailyCapacity.put(date,capacity);
    }
    public int getCapacity(LocalDate date){
        return dailyCapacity.getOrDefault(date,0);
    }

}
