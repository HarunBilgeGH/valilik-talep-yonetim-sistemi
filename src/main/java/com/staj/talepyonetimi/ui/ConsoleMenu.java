package com.staj.talepyonetimi.ui;

import org.springframework.stereotype.Component;

import com.staj.talepyonetimi.service.AuthenticationService.Session;

@Component
public class ConsoleMenu {

    private final LoginMenu loginMenu;
    private final PersonnelMenu personnelMenu;
    private final ManagerMenu managerMenu;
    private final TechnicianMenu technicianMenu;

    public ConsoleMenu(
            LoginMenu loginMenu,
            PersonnelMenu personnelMenu,
            ManagerMenu managerMenu,
            TechnicianMenu technicianMenu
    ) {
        this.loginMenu = loginMenu;
        this.personnelMenu = personnelMenu;
        this.managerMenu = managerMenu;
        this.technicianMenu = technicianMenu;
    }

    public void start() {
        while (true) {
            Session user = loginMenu.show();

            if (user == null) {
                System.out.println("Uygulamadan çıkılıyor.");
                return;
            }

            try (user) {
                System.out.println(
                    "Hoş geldiniz, " + user.fullName() + "."
                );

                switch (user.role()) {
                    case PERSONNEL -> personnelMenu.show(user);
                    case TECHNICIAN -> technicianMenu.show(user);
                    case UNIT_MANAGER, ADMIN -> managerMenu.show(user);
                }
            }
        }
    }
}
