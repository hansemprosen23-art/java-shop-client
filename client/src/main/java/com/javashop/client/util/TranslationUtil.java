package com.javashop.client.util;

import com.javashop.common.enums.OrderStatus;
import com.javashop.common.enums.ProductStatus;
import com.javashop.common.enums.Role;

public class TranslationUtil {

    public static String format(Role role) {
        if (role == null) return "";
        switch (role) {
            case CUSTOMER: return "客户";
            case SHOP_OWNER: return "店主";
            case ADMIN: return "管理员";
            default: return role.name();
        }
    }

    public static String format(ProductStatus status) {
        if (status == null) return "";
        switch (status) {
            case ON_SHELF: return "上架";
            case OFF_SHELF: return "下架";
            default: return status.name();
        }
    }

    public static String format(OrderStatus status) {
        if (status == null) return "";
        switch (status) {
            case COMPLETED: return "已完成";
            case RETURNED: return "已退货";
            default: return status.name();
        }
    }
}
