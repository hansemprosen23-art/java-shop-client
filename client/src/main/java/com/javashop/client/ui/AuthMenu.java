package com.javashop.client.ui;

import com.javashop.client.net.SocketClient;
import com.javashop.common.enums.RequestType;
import com.javashop.common.enums.Role;
import com.javashop.common.model.User;
import com.javashop.common.net.Request;
import com.javashop.common.net.Response;

import java.util.Scanner;

public class AuthMenu {
    private Scanner scanner;
    private SocketClient client = new SocketClient();

    public AuthMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== 主菜单 ===");
            System.out.println("1. 登录");
            System.out.println("2. 注册（店主）");
            System.out.println("3. 注册（客户）");
            System.out.println("0. 退出");
            System.out.print("请选择: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    register(Role.SHOP_OWNER);
                    break;
                case "3":
                    register(Role.CUSTOMER);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择。");
            }
        }
    }

    private void login() {
        System.out.println("\n--- 登录 ---");
        System.out.print("角色 (1.客户 2.店主 3.管理员): ");
        String roleChoice = scanner.nextLine();
        Role role = null;
        if ("1".equals(roleChoice)) role = Role.CUSTOMER;
        else if ("2".equals(roleChoice)) role = Role.SHOP_OWNER;
        else if ("3".equals(roleChoice)) role = Role.ADMIN;
        else {
            System.out.println("无效的角色。");
            return;
        }

        System.out.print("账号: ");
        String username = scanner.nextLine();
        System.out.print("密码: ");
        String password = scanner.nextLine();

        Request req = new Request(RequestType.LOGIN);
        req.addParam("username", username);
        req.addParam("password", password);
        req.addParam("role", role);

        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            User user = (User) resp.getData();
            System.out.println("登录成功！欢迎 " + user.getUsername());
            dispatchUser(user);
        } else {
            System.out.println("登录失败: " + resp.getMessage());
        }
    }

    private void register(Role role) {
        System.out.println("\n--- 注册 " + role + " ---");
        System.out.print("账号" + (role == Role.SHOP_OWNER ? "（商店名称）" : "") + ": ");
        String username = scanner.nextLine();
        System.out.print("密码: ");
        String password = scanner.nextLine();

        Request req = new Request(RequestType.REGISTER);
        req.addParam("username", username);
        req.addParam("password", password);
        req.addParam("role", role);

        Response resp = client.sendRequest(req);
        if (resp.isSuccess()) {
            System.out.println("注册成功！请登录。");
        } else {
            System.out.println("注册失败: " + resp.getMessage());
        }
    }

    private void dispatchUser(User user) {
        switch (user.getRole()) {
            case CUSTOMER:
                new CustomerMenu(scanner, user, client).show();
                break;
            case SHOP_OWNER:
                new ShopOwnerMenu(scanner, user, client).show();
                break;
            case ADMIN:
                new AdminMenu(scanner, user, client).show();
                break;
        }
    }
}
