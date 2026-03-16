package com.test.model;

import java.util.HashSet;
import java.util.Set;

public class Seller {
    private final String sellerId;
    private double rating;
    private final Set<String> productIds;
    private final Set<String> onboardedWarehouses;

    public Seller(String sellerId, double rating,Set<String> productIds, Set<String> onboardedWarehouses) {
        this.sellerId = sellerId;
        this.rating=rating;
        this.productIds = new HashSet<>();
        this.onboardedWarehouses = new HashSet<>();
    }

    public String getSellerId() {
        return sellerId;
    }

    public double getRating() {
        return rating;
    }

    public Set<String> getProductIds() {
        return productIds;
    }

    public Set<String> getOnboardedWarehouses() {
        return onboardedWarehouses;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
    public void addProduct(String productId){
        productIds.add(productId);
    }
    public void onboardToWarehouse(String warehouseId){
        onboardedWarehouses.add(warehouseId);
    }
}
