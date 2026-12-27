package com.staj.talepyonetimi.ui;

import org.springframework.stereotype.Component;

import java.util.Scanner;

import com.staj.talepyonetimi.service.AuthenticationService.Session;
import com.staj.talepyonetimi.service.AuthenticationService;

@Component
public class LoginMenu {

    private final AuthenticationService authenticationService;
    private final Scanner scanner;

    public LoginMenu(
            AuthenticationService authenticationService,
            Scanner scanner
    ) {
        this.authenticationService = authenticationService;
        this.scanner = scanner;
    }

    public Session show() {
        while (true) {
            System.out.println();
            System.out.println("=== GİRİŞ ===");
            System.out.println("Çıkış yapmak için 0 yazın.");
            System.out.print("Kullanıcı adı: ");

            String userName = scanner.nextLine().trim();

            if ("0".equals(userName)) {
                return null;
            }

            if (userName.isBlank()) {
                System.out.println("Kullanıcı adı boş olamaz.");
                continue;
            }

            System.out.print("Şifre: ");
            String password = scanner.nextLine();

            Session loggedInUser = authenticationService.login(
                userName,
                password
            );

            if (loggedInUser != null) {
                return loggedInUser;
            }

            System.out.println("Kullanıcı adı veya şifre hatalı.");
        }
    }
}
