package com.staj.talepyonetimi;

import java.util.Scanner;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

import com.staj.talepyonetimi.ui.ConsoleMenu;
import com.staj.talepyonetimi.seed.DataSeeder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.web.server.context.WebServerApplicationContext;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        var app = SpringApplication.run(Main.class, args);
        if (!(app instanceof org.springframework.web.context.WebApplicationContext)) {
            app.close();
        }
    }

    @Bean(destroyMethod = "")
    Scanner consoleInput() {
        return new Scanner(System.in);
    }

    @Bean
    @ConditionalOnProperty(name = "talep.console.enabled", matchIfMissing = true)
    CommandLineRunner console(ConsoleMenu menu, DataSeeder demoData,
            org.springframework.context.ApplicationContext context) {
        return args -> {
            demoData.seed();
            if (context instanceof WebServerApplicationContext web) {
                if (context.getEnvironment().getProperty("talep.open-browser", Boolean.class, false)) {
                    openBrowser(web.getWebServer().getPort());
                }
                return;
            }
            menu.start();
        };
    }

    private static void openBrowser(int port) {
        URI address = URI.create("http://127.0.0.1:" + port + "/");
        System.out.println("Tarayıcı adresi: " + address);
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(address);
            }
        } catch (IOException e) {
            System.err.println("Tarayıcı açılamadı. Yukarıdaki adresi tarayıcınıza girin.");
        }
    }
}
