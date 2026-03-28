package com.diplom.documentflow.adapter;

import com.diplom.documentflow.model.Document;
import org.springframework.stereotype.Component;

@Component
public class NopaperAdapter {

    public String sendToNopaper(Document document) {
        System.out.println("Отправляем документ " + document.getId() + " в Nopaper...");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "nopaper-sign-id-" + System.currentTimeMillis();
    }

    public String getStatus(String nopaperId) {
        return "SIGNED";
    }
}