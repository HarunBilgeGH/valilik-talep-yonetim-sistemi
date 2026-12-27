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
        SpringApplication.run(Main.class, args).close();
    }

    @Bean(destroyMethod = "")
    Scanner consoleInput() {
        return new Scanner(System.in);
    }

    @Bean
    @ConditionalOnProperty(name = "talep.console.enabled", matchIfMissing = true)
    CommandLineRunner console(ConsoleMenu menu, DataSeeder demoData) {
        return args -> {
            demoData.seed();
            menu.start();
        };
    }
}
