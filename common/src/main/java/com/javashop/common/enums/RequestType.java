package com.javashop.common.enums;

public enum RequestType {
    LOGIN,
    REGISTER,
    
    // Shop Owner
    ADD_PRODUCT,
    UPDATE_PRODUCT, // includes price/qty/status changes
    LIST_MY_PRODUCTS,
    GET_MY_SALES,
    
    // Customer
    LIST_ALL_SHOPS,
    LIST_SHOP_PRODUCTS,
    BUY_PRODUCT,
    RETURN_PRODUCT, // optional or implied by refund logic
    GET_MY_ORDERS,
    
    // Admin
    GET_ALL_SALES,
    GET_ALL_USERS,
    EXPORT_SALES_REPORT
}
