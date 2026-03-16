package com.test.service;

import com.test.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WarehouseInventoryService {
    private final Map<String, Seller> sellers= new ConcurrentHashMap<>();
    private final Map<String, Product> products= new ConcurrentHashMap<>();
    private final Map<String, Warehouse> warehouses= new ConcurrentHashMap<>();
    private final Map<String, SlotReservation> reservations= new ConcurrentHashMap<>();
    private final Map<String, Map<LocalDate,Integer>> warehouseOccupancy= new ConcurrentHashMap<>();
    private int reservationCounter = 0;
    //1. Register Seller
    public String registerSeler(String sellerId){
        if(sellers.containsKey(sellerId)){
            return "Error: Seller already registered";
        }
        sellers.put(sellerId, new Seller(sellerId,1.0,null,null) );
        return String.format("Success: Seller %s registered with default rating 1.0", sellerId);
    }
    //2. Add product
    public String addProduct(String productId, String productName, String sellerId){
        if(!sellers.containsKey(sellerId)){
            return "Error: Seller not found";
        }
        if(products.containsKey(productId)){
            return "Error: Product already exists";
        }
        products.put(productId, new Product(productId,productName,sellerId));
        sellers.get(sellerId).addProduct(productId);
        return String.format("Success: Product %s added for seller %s", productId,sellerId);
    }
    //3. Add Warehouse
    public String addWarehouse(String warehouseId){
        if(warehouses.containsKey(warehouseId)){
            return "Error: Warehouse already exists";
        }
        warehouses.put(warehouseId,new Warehouse(warehouseId,new ConcurrentHashMap<>()));
        warehouseOccupancy.put(warehouseId, new ConcurrentHashMap<>());
        return String.format("Success: Warehouse %s added",warehouseId);
    }
    public Set<String> getWarehouse(String sellerId){
        return sellers.get(sellerId).getOnboardedWarehouses();
    }
    //4. Add Capacity
    public String addCapacity(String warehouseId, LocalDate date , int capacity){
        if(!warehouses.containsKey(warehouseId)){
            return "Error: Warehouse not found";
        }
        warehouses.get(warehouseId).addCapacity(date, capacity);
        return String.format("Success: Capacity %d added for warehouse %s on %s",capacity,warehouseId,date);

    }
    //5. Onboard seller to warehouse
    public String onboardWarehouse(String sellerId, String warehouseId){
        if(!sellers.containsKey(sellerId)){
            return "Error: Seller not found";
        }
        if(!warehouses.containsKey(warehouseId)){
            return "Error: Warehouse not found";
        }
        sellers.get(sellerId).onboardToWarehouse(warehouseId);
        return String.format("Success:Seller %s onboarded to warehouse %s", sellerId,warehouseId );

    }
    //6. Get available capacityfor next N days
    public String getWarehouseCapacity(String warehouseId,LocalDate startDate, int days){
        if(!warehouses.containsKey(warehouseId)){
            return "Error :warehouse not found";
        }
        Warehouse warehouse = warehouses.get(warehouseId);
        Map<LocalDate, Integer> occupancy= warehouseOccupancy.get(warehouseId);
        StringBuilder result = new StringBuilder();
        result.append(String.format("Available capacity for the warehouse %s:\n",warehouseId));
        for(int i=0; i <days;i++){
            LocalDate date= startDate.plusDays(i);
            int totalCapacity= warehouse.getCapacity(date);
            int occupied = occupancy.getOrDefault(date,0);
            int available= totalCapacity-occupied;
            result.append(String.format(" %s - Available : %d (Total: %d, Occupied: %d)\n",date,available,totalCapacity,occupied));

        }
        return result.toString();

    }
    //7. Get available slots for seller
    public List<AvailableSlot> getSlots(String sellerId, Map<String,Integer> items,LocalDate afterDate){
        if(!sellers.containsKey(sellerId)){
            return Collections.emptyList();
        }
        Seller seller = sellers.get(sellerId);
        int totalUnits = items.values().stream().mapToInt(Integer::intValue).sum();
        List<AvailableSlot> availableSlots= new ArrayList<>();
        for(String warehouseId: seller.getOnboardedWarehouses()){
            Warehouse warehouse = warehouses.get(warehouseId);
            Map<LocalDate,Integer> occupancy= warehouseOccupancy.get(warehouseId);
            Map<LocalDate,Integer> capacities= warehouse.getDailyCapacity();
            for(Map.Entry<LocalDate, Integer> entry: capacities.entrySet()){
                LocalDate date = entry.getKey();
                if(date.isAfter(afterDate)){
                    int totalCapacity= entry.getValue();
                    int occupied= occupancy.getOrDefault(date,0);
                    int available = totalCapacity-occupied;
                    if(available>=totalUnits){
                        availableSlots.add(new AvailableSlot(warehouseId,date, available));
                    }
                }
            }

        }
        availableSlots.sort(Comparator.comparing(AvailableSlot::getDate));
        return availableSlots;
    }
    //8. Reserve Slot
    public String reserveSlot(String sellerId, Map<String, Integer> items, LocalDate date, String warehouseId){
        if(!sellers.containsKey(sellerId)){
            return "Error: Seller not found";
        }
        if(!warehouses.containsKey(warehouseId)){
            return "Error: Warehouse not found";
        }
        Seller seller= sellers.get(sellerId);
        if(!seller.getOnboardedWarehouses().contains(warehouseId)){
            return String.format("Error: Seller %s is not onboeared to warehouse %s", sellerId,warehouseId);

        }
        for(String productId: items.keySet()){
            if(!products.containsKey(productId)){
                return String.format("Error: product %s is not found",productId);
            }
            if(!products.get(productId).getSellerid().equals(sellerId)){
                return String.format("Error: Product %s does not belong to seller %s",productId,sellerId);
            }
        }
        int totalUnits= items.values().stream().mapToInt(Integer::intValue).sum();
        Warehouse warehouse = warehouses.get(warehouseId);
        Map<LocalDate,Integer> occupancy = warehouseOccupancy.get(warehouseId);
        int totalCapacity = warehouse.getCapacity(date);
        int occupied= occupancy.getOrDefault(date,0);
        int available = totalCapacity-occupied;
        if(available<totalUnits){
            return "Error: Insufficient capacity";
        }
        double cost = totalUnits*10*(10-seller.getRating());
        String reservationId= "R"+(++reservationCounter);
        SlotReservation reservation = new SlotReservation(reservationId,sellerId,warehouseId,date, items,totalUnits,cost);
        reservations.put(reservationId,reservation);
        occupancy.put(date,occupied+totalUnits);
        int totalReservedUnits= reservations.values().stream()
                .filter(r-> r.getSellerId().equals(sellerId))
                .mapToInt(SlotReservation::getTotalUnits)
                .sum();
        double newRating= Math.min(10.0, 1.0+(totalReservedUnits/150));
        seller.setRating(newRating);
        return  String.format("Success: Reservation % s create . Amount = %.2f[%d*10*(10-%.1f)]",reservationId,cost,totalUnits, seller.getRating());
    }
}
