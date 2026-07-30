package com.javashop.common.model;

import com.javashop.common.enums.ProductStatus;
import java.io.Serializable;
import java.math.BigDecimal;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int quantity;
    private BigDecimal price; // Sales Price
    private BigDecimal cost;  // Cost Price
    private String shopOwnerId;
    private ProductStatus status;

    public Product() {}

    public Product(String id, String name, int quantity, BigDecimal price, BigDecimal cost, String shopOwnerId, ProductStatus status) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.cost = cost;
        this.shopOwnerId = shopOwnerId;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public String getShopOwnerId() { return shopOwnerId; }
    public void setShopOwnerId(String shopOwnerId) { this.shopOwnerId = shopOwnerId; }

    public ProductStatus getStatus() { return status; }
    public void setStatus(ProductStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Product{name='%s', price=%.2f, qty=%d, status=%s}", name, price, quantity, status);
    }
}
