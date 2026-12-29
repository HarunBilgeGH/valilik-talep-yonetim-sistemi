package com.staj.talepyonetimi;

import java.util.Scanner;

import com.staj.talepyonetimi.ui.ConsoleMenu;
import com.staj.talepyonetimi.seed.DataSeeder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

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
            if (context instanceof org.springframework.web.context.WebApplicationContext) {
                return;
            }
            menu.start();
        };
    }
}
