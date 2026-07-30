package com.javashop.client.ui;

import com.javashop.client.net.SocketClient;
import com.javashop.common.enums.RequestType;
import com.javashop.common.model.Order;
import com.javashop.common.model.Product;
import com.javashop.common.model.User;
import com.javashop.common.net.Request;
import com.javashop.common.net.Response;
import com.javashop.client.util.TranslationUtil;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class CustomerMenu {
    private Scanner scanner;
    private User user;
    private SocketClient client;

    public CustomerMenu(Scanner scanner, User user, SocketClient client) {
        this.scanner = scanner;
        this.user = user;
        this.client = client;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== 客户菜单 (" + user.getUsername() + ") ===");
            System.out.println("1. 浏览商店");
            System.out.println("2. 我的订单 / 退货");
            System.out.println("0. 注销");
            System.out.print("请选择: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    browseShops();
                    break;
                case "2":
                    myOrders();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择。");
            }
        }
    }

    private void browseShops() {
        Request req = new Request(RequestType.LIST_ALL_SHOPS);
        Response resp = client.sendRequest(req);
        if (!resp.isSuccess()) {
            System.out.println("加载商店失败。");
            return;
        }

        List<User> shops = (List<User>) resp.getData();
        System.out.println("\n--- 商店列表 ---");
        for (int i = 0; i < shops.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, shops.get(i).getUsername());
        }

        System.out.print("选择商店查看商品 (0 返回): ");
        String choice = scanner.nextLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < shops.size()) {
                viewShopProducts(shops.get(idx));
            }
        } catch (NumberFormatException e) {}
    }

    private void viewShopProducts(User shop) {
        Request req = new Request(RequestType.LIST_SHOP_PRODUCTS);
        req.addParam("shopId", shop.getId());
        Response resp = client.sendRequest(req);
        
        if (!resp.isSuccess()) return;

        List<Product> products = (List<Product>) resp.getData();
        System.out.println("\n--- 商品列表: " + shop.getUsername() + " ---");
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.printf("%d. %s [价格: %.2f, 库存: %d]\n", i + 1, p.getName(), p.getPrice(), p.getQuantity());
        }

        System.out.print("选择商品购买 (0 返回): ");
        String choice = scanner.nextLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < products.size()) {
                buyProduct(products.get(idx));
            }
        } catch (NumberFormatException e) {}
    }

    private void buyProduct(Product p) {
        System.out.print("输入购买数量: ");
        int qty = Integer.parseInt(scanner.nextLine());

        Order order = new Order();
        order.setProductId(p.getId());
        order.setCustomerId(user.getId());
        order.setQuantity(qty);

        Request req = new Request(RequestType.BUY_PRODUCT);
        req.addParam("order", order);

        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            System.out.println("购买成功！");
        } else {
            System.out.println("购买失败: " + resp.getMessage());
        }
    }

    private void myOrders() {
        Request req = new Request(RequestType.GET_MY_ORDERS);
        req.addParam("customerId", user.getId());
        Response resp = client.sendRequest(req);
        
        if (!resp.isSuccess()) return;

        List<Order> orders = (List<Order>) resp.getData();
        System.out.println("\n--- 我的订单 ---");
        
        System.out.println("1. 查看全部");
        System.out.println("2. 按店名筛选");
        System.out.println("3. 按商品名筛选");
        System.out.print("选择视图: ");
        String filterType = scanner.nextLine();
        
        List<Order> displayList = orders;
        if ("2".equals(filterType)) {
            System.out.print("输入店名: ");
            String shopName = scanner.nextLine();
            displayList = orders.stream().filter(o -> o.getShopName().contains(shopName)).collect(Collectors.toList());
        } else if ("3".equals(filterType)) {
            System.out.print("输入商品名: ");
            String pName = scanner.nextLine();
            displayList = orders.stream().filter(o -> o.getProductName().contains(pName)).collect(Collectors.toList());
        }

        for (int i = 0; i < displayList.size(); i++) {
            Order o = displayList.get(i);
            System.out.printf("%d. [%s] %s @ %s (数量: %d, 总价: %.2f, 状态: %s)\n", 
                i + 1, o.getPurchaseTime(), o.getProductName(), o.getShopName(), o.getQuantity(), o.getTotalAmount(), TranslationUtil.format(o.getStatus()));
        }
        
        System.out.print("选择订单退货 (0 返回): ");
        String choice = scanner.nextLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < displayList.size()) {
                returnProduct(displayList.get(idx));
            }
        } catch (NumberFormatException e) {}
    }

    private void returnProduct(Order o) {
        System.out.print("确认退货? (y/n): ");
        if (!"y".equalsIgnoreCase(scanner.nextLine())) return;

        Request req = new Request(RequestType.RETURN_PRODUCT);
        req.addParam("orderId", o.getId());
        req.addParam("customerId", user.getId());

        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            System.out.println("退货成功。");
        } else {
            System.out.println("退货失败: " + resp.getMessage());
        }
    }
}
