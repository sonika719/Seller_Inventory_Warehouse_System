package com.test;

import com.test.model.AvailableSlot;
import com.test.service.WarehouseInventoryService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        WarehouseInventoryService service = new WarehouseInventoryService();
        //1. Register Seller
        System.out.println(service.registerSeler("seller1"));
        System.out.println(service.registerSeler("seller2"));

        //2. Add warehouse
        System.out.println(service.addWarehouse("blr_wh"));
        System.out.println(service.addWarehouse("delhi_wh"));
//3. Add capacity
        System.out.println(service.addCapacity("blr_wh", LocalDate.of(2025,5,1),100));
        System.out.println(service.addCapacity("blr_wh", LocalDate.of(2025,5,2),170));
        System.out.println(service.addCapacity("delhi_wh", LocalDate.of(2025,5,1),0));
        System.out.println(service.addCapacity("delhi_wh", LocalDate.of(2025,5,5),300));
        System.out.println(service.addCapacity("blr_wh", LocalDate.of(2025,5,3),400));
//4. Add products
        System.out.println(service.addProduct("PID1", "Maggie", "seller1"));
        System.out.println(service.addProduct("PID2", "LG AC", "seller2"));

//5.Onboard sellers to warehouse
        System.out.println(service.onboardWarehouse("seller1","blr_wh"));
  //6. Get slot for seller1
        Map<String, Integer> sellerItems= new HashMap<>();
        sellerItems.put("PID1",50);
        sellerItems.put("PID2",110);
        List<AvailableSlot> slots= service.getSlots("seller1", sellerItems, LocalDate.of(2024,5,1));
        if(slots.isEmpty()){
            System.out.println("No Slots available");
        }
        else{
            System.out.println("Output:");
            slots.forEach(slot-> System.out.println(" "+slot));
        }
//7. View Warehouse capacity
        System.out.println(service.getWarehouseCapacity("delhi_wh",LocalDate.of(2025,5,1),10));
// 8 Reserve slot for seller1
        System.out.println(service.reserveSlot("seller1", sellerItems, LocalDate.of(2025,5,3),"delhi_wh"));

        System.out.println("Warehouses :"+service.getWarehouse("seller1"));
    }
}