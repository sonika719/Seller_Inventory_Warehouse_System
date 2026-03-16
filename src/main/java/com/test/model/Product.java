package com.test.model;

public class Product {
    private final String productId;
    private final String productName;
    private final String sellerid;

    public Product(String productId, String productName, String sellerid) {
        this.productId = productId;
        this.productName = productName;
        this.sellerid = sellerid;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSellerid() {
        return sellerid;
    }
}
