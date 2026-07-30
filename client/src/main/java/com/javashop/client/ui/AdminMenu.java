package com.javashop.client.ui;

import com.javashop.client.net.SocketClient;
import com.javashop.common.enums.RequestType;
import com.javashop.common.model.Order;
import com.javashop.common.model.User;
import com.javashop.common.net.Request;
import com.javashop.common.net.Response;
import com.javashop.client.util.TranslationUtil;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private Scanner scanner;
    private User user;
    private SocketClient client;

    public AdminMenu(Scanner scanner, User user, SocketClient client) {
        this.scanner = scanner;
        this.user = user;
        this.client = client;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== 管理员菜单 ===");
            System.out.println("1. 查看所有销售");
            System.out.println("2. 查看所有用户");
            System.out.println("3. 导出商店销售报表 (Excel)");
            System.out.println("0. 注销");
            System.out.print("请选择: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewAllSales();
                    break;
                case "2":
                    viewAllUsers();
                    break;
                case "3":
                    exportSales();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择。");
            }
        }
    }
    
    private void exportSales() {
        // List shops first
        Request req = new Request(RequestType.LIST_ALL_SHOPS);
        Response resp = client.sendRequest(req);
        if (!resp.isSuccess()) {
            System.out.println("加载商店失败。");
            return;
        }

        List<User> shops = (List<User>) resp.getData();
        System.out.println("\n--- 选择要导出的商店 ---");
        for (int i = 0; i < shops.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, shops.get(i).getUsername());
        }
        
        System.out.print("选择商店 (0 取消): ");
        String choice = scanner.nextLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < shops.size()) {
                Request exportReq = new Request(RequestType.EXPORT_SALES_REPORT);
                exportReq.addParam("shopId", shops.get(idx).getId());
                Response exportResp = client.sendRequest(exportReq);
                if (exportResp.isSuccess()) {
                    System.out.println(exportResp.getMessage());
                } else {
                    System.out.println("导出失败: " + exportResp.getMessage());
                }
            }
        } catch (NumberFormatException e) {}
    }

    private void viewAllSales() {
        Request req = new Request(RequestType.GET_ALL_SALES);
        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            List<Order> list = (List<Order>) resp.getData();
            System.out.println("\n--- 所有销售 ---");
            list.forEach(o -> System.out.printf("[%s] 商店: %s, 商品: %s, 数量: %d, 总价: %.2f\n",
                    o.getPurchaseTime(), o.getShopName(), o.getProductName(), o.getQuantity(), o.getTotalAmount()));
        }
    }

    private void viewAllUsers() {
        Request req = new Request(RequestType.GET_ALL_USERS);
        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            List<User> list = (List<User>) resp.getData();
            System.out.println("\n--- 所有用户 ---");
            list.forEach(u -> System.out.printf("%s (%s)\n", u.getUsername(), TranslationUtil.format(u.getRole())));
        }
    }
}
