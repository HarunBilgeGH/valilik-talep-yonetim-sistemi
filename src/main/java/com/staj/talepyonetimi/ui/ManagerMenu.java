package com.staj.talepyonetimi.ui;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

import com.staj.talepyonetimi.service.AuthenticationService.Session;
import com.staj.talepyonetimi.model.WorkRequest;
import com.staj.talepyonetimi.service.RequestService;

@Component
public class ManagerMenu {

    private final RequestService requestService;
    private final RequestPrinter requestPrinter;
    private final Scanner scanner;

    public ManagerMenu(
            RequestService requestService,
            RequestPrinter requestPrinter,
            Scanner scanner
    ) {
        this.requestService = requestService;
        this.requestPrinter = requestPrinter;
        this.scanner = scanner;
    }

    public void show(Session currentUser) {
        if (currentUser == null) {
            return;
        }

        while (true) {
            System.out.println();
            System.out.println("=== YÖNETİCİ MENÜSÜ ===");
            System.out.println("1- Talepleri listele");
            System.out.println("2- Teknisyenleri listele");
            System.out.println("3- Talebi teknisyene ata");
            System.out.println("0- Çıkış yap");
            System.out.print("Seçiminiz: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> listRequests(currentUser);
                case "2" -> listTechnicians(currentUser);
                case "3" -> assignRequest(currentUser);
                case "0" -> {
                    System.out.println("Yönetici menüsünden çıkılıyor.");
                    return;
                }
                default -> System.out.println("Geçersiz seçim.");
            }
        }
    }

    private boolean listRequests(Session session) {
        List<WorkRequest> requests = requestService.visibleRequests(session);
        requestPrinter.printAll(requests);
        return !requests.isEmpty();
    }

    private boolean listTechnicians(Session session) {
        var technicians = requestService.technicians(session);
        System.out.println("=== AKTİF TEKNİSYENLER ===");
        if (technicians.isEmpty()) {
            System.out.println("Aktif teknisyen bulunamadı.");
            return false;
        }
        technicians.forEach(t -> System.out.println(t.id() + " - " + t.name() + " - " + t.department()));
        return true;
    }

    private void assignRequest(Session currentUser) {
        if (!listRequests(currentUser)) {
            return;
        }

        System.out.print("Talep numarası: ");
        String requestNumber = scanner.nextLine().trim();
        if (!listTechnicians(currentUser)) {
            return;
        }
        System.out.print("Teknisyen ID: ");
        String technicianId = scanner.nextLine().trim();
        WorkRequest assignedRequest = requestService.assignRequest(requestNumber, technicianId, currentUser);

        if (assignedRequest == null) {
            System.out.println("Talep teknisyene atanamadı.");
            return;
        }

        System.out.println("Talep başarıyla teknisyene atandı.");
        requestPrinter.print(assignedRequest);
    }
}
