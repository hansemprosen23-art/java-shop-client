package com.javashop.client.ui;

import com.javashop.client.net.SocketClient;
import com.javashop.common.enums.ProductStatus;
import com.javashop.common.enums.RequestType;
import com.javashop.common.model.Order;
import com.javashop.common.model.Product;
import com.javashop.common.model.User;
import com.javashop.common.net.Request;
import com.javashop.common.net.Response;
import com.javashop.client.util.TranslationUtil;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ShopOwnerMenu {
    private Scanner scanner;
    private User user;
    private SocketClient client;

    public ShopOwnerMenu(Scanner scanner, User user, SocketClient client) {
        this.scanner = scanner;
        this.user = user;
        this.client = client;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== 店主菜单 (" + user.getUsername() + ") ===");
            System.out.println("1. 添加商品");
            System.out.println("2. 管理商品（更新/上下架）");
            System.out.println("3. 查看销售报表");
            System.out.println("0. 注销");
            System.out.print("请选择: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addProduct();
                    break;
                case "2":
                    manageProducts();
                    break;
                case "3":
                    viewSales();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择。");
            }
        }
    }

    private void addProduct() {
        System.out.println("\n--- 添加商品 ---");
        System.out.print("名称: ");
        String name = scanner.nextLine();
        System.out.print("数量: ");
        int qty = Integer.parseInt(scanner.nextLine());
        System.out.print("销售价: ");
        BigDecimal price = new BigDecimal(scanner.nextLine());
        System.out.print("成本价: ");
        BigDecimal cost = new BigDecimal(scanner.nextLine());
        System.out.print("初始状态 (1.上架 2.下架): ");
        String statusChoice = scanner.nextLine();
        ProductStatus status = "1".equals(statusChoice) ? ProductStatus.ON_SHELF : ProductStatus.OFF_SHELF;

        Product p = new Product(null, name, qty, price, cost, user.getId(), status);
        Request req = new Request(RequestType.ADD_PRODUCT);
        req.addParam("product", p);

        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            System.out.println("商品添加成功。");
        } else {
            System.out.println("失败: " + resp.getMessage());
        }
    }

    private void manageProducts() {
        Request req = new Request(RequestType.LIST_MY_PRODUCTS);
        req.addParam("shopId", user.getId());
        Response resp = client.sendRequest(req);
        
        if (!resp.isSuccess()) {
            System.out.println("加载商品失败。");
            return;
        }

        List<Product> list = (List<Product>) resp.getData();
        System.out.println("\n--- 我的商品 ---");
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            System.out.printf("%d. %s [数量: %d, 价格: %.2f, 状态: %s]\n", 
                i + 1, p.getName(), p.getQuantity(), p.getPrice(), TranslationUtil.format(p.getStatus()));
        }
        
        System.out.print("选择要更新的商品 (0 取消): ");
        String choice = scanner.nextLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < list.size()) {
                updateProduct(list.get(idx));
            }
        } catch (NumberFormatException e) {
            // ignore
        }
    }

    private void updateProduct(Product p) {
        System.out.println("\n更新商品: " + p.getName());
        System.out.println("当前状态: " + TranslationUtil.format(p.getStatus()));
        System.out.println("注意: 只有当下架商品或设置为下架时，才能更新价格/数量。");
        
        System.out.print("新数量 (回车保持 " + p.getQuantity() + "): ");
        String qtyStr = scanner.nextLine();
        if (!qtyStr.isEmpty()) p.setQuantity(Integer.parseInt(qtyStr));

        System.out.print("新价格 (回车保持 " + p.getPrice() + "): ");
        String priceStr = scanner.nextLine();
        if (!priceStr.isEmpty()) p.setPrice(new BigDecimal(priceStr));

        System.out.print("新状态 (1.上架 2.下架, 回车保持 " + TranslationUtil.format(p.getStatus()) + "): ");
        String statusStr = scanner.nextLine();
        if ("1".equals(statusStr)) p.setStatus(ProductStatus.ON_SHELF);
        if ("2".equals(statusStr)) p.setStatus(ProductStatus.OFF_SHELF);

        Request req = new Request(RequestType.UPDATE_PRODUCT);
        req.addParam("product", p);
        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            System.out.println("更新成功。");
        } else {
            System.out.println("更新失败: " + resp.getMessage());
        }
    }

    private void viewSales() {
        Request req = new Request(RequestType.GET_MY_SALES);
        req.addParam("shopId", user.getId());
        Response resp = client.sendRequest(req);
        
        if (!resp.isSuccess()) return;

        List<Order> orders = (List<Order>) resp.getData();
        
        System.out.println("\n--- 销售报表 ---");
        System.out.println("总订单数: " + orders.size());
        BigDecimal totalSales = orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("总收入: " + totalSales);
        
        System.out.println("\n订单详情:");
        orders.stream()
              .sorted(Comparator.comparing(Order::getPurchaseTime).reversed())
              .forEach(o -> System.out.printf("[%s] %s x%d - %.2f (状态: %s)\n", 
                  o.getPurchaseTime(), o.getProductName(), o.getQuantity(), o.getTotalAmount(), TranslationUtil.format(o.getStatus())));
    }
}
