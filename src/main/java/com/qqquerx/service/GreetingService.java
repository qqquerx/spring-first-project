package com.qqquerx.service;

import net.datafaker.Faker;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    public String greet(String name) {
        StringBuilder sb = new StringBuilder();

        if (name == null || name.isBlank()) {
            return "Yeah homie";
        } else if ("Vlad".equals(name)) {
            sb.append("Здравствуйте, босс");
        } else if (name.length() > 10) {
            sb.append("Что за имя такое?");
        }
        sb.append("<br>").append("Ну как оно, " + name);

        return sb.toString();
    }

    Faker fake = new Faker();

    public String randomFact() {
        return "Ваш случайный игрок на сегодня " + fake.football().players();
    }
}
