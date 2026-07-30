package com.javashop.client;

import com.javashop.client.ui.AuthMenu;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("欢迎使用 JavaShop 系统");
        
        new AuthMenu(scanner).show();
        
        System.out.println("再见！");
    }
}
