package service;

import model.Applicant;
import service.ApplicantService;

public class Main {

    public static void main(String[] args) {

        ApplicantService service =
            new ApplicantService();

        service.create(
            "Anna Müller",
            "anna@example.com"
        );

        service.create(
            "Thomas Berger",
            "thomas@example.com"
        );

        service.create(
            "Alex Wagner",
            "alex@example.com"
        );

        for (Applicant applicant : service.findAll()) {
            System.out.println(applicant.getName());
        }

        service.search("ann")
            .forEach(a ->
                System.out.println(a.getEmail())
            );

        service.findById(1)
            .ifPresent(a ->
                System.out.println(a.getName())
            );
    }
}