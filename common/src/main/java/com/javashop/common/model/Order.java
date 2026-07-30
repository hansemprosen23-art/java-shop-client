package com.javashop.common.model;

import com.javashop.common.enums.OrderStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String productId;
    private String customerId;
    private String shopOwnerId;
    private int quantity;
    private BigDecimal purchasePrice;
    private Date purchaseTime;
    private OrderStatus status;
    
    // Additional fields for display purposes (joined from other tables)
    private String productName;
    private String shopName; // shopOwner username

    public Order() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getShopOwnerId() { return shopOwnerId; }
    public void setShopOwnerId(String shopOwnerId) { this.shopOwnerId = shopOwnerId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public Date getPurchaseTime() { return purchaseTime; }
    public void setPurchaseTime(Date purchaseTime) { this.purchaseTime = purchaseTime; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public BigDecimal getTotalAmount() {
        if (purchasePrice == null) return BigDecimal.ZERO;
        return purchasePrice.multiply(new BigDecimal(quantity));
    }
}
