package com.staj.talepyonetimi;

import java.util.Scanner;

import com.staj.talepyonetimi.ui.ConsoleMenu;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args).close();
    }

    @Bean
    Scanner consoleInput() {
        return new Scanner(System.in);
    }

    @Bean
    CommandLineRunner console(ConsoleMenu menu) {
        return args -> menu.start();
    }
}
