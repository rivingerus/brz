package at.example.employment.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import at.example.employment.model.Applicant;

public class ApplicantService {

    private final List<Applicant> applicants =
        new ArrayList<>();

    private long nextId = 1;

    public Applicant create(String name, String email) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Name must not be empty"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "Email must not be empty"
            );
        }

        Applicant applicant = new Applicant(
            nextId++,
            name,
            email
        );

        applicants.add(applicant);

        return applicant;
    }

    public Optional<Applicant> findById(long id) {

        return applicants.stream()
            .filter(a -> a.getId() == id)
            .findFirst();
    }

    public List<Applicant> findAll() {

        return List.copyOf(applicants);
    }

    public List<Applicant> search(String searchText) {

        String normalized =
            searchText.toLowerCase(Locale.ROOT);

        return applicants.stream()
            .filter(a -> a.getName()
                .toLowerCase(Locale.ROOT)
                .contains(normalized))
            .sorted(
                Comparator.comparing(Applicant::getName)
            )
            .toList();
    }

    public boolean delete(long id) {

        return applicants.removeIf(
            a -> a.getId() == id
        );
    }
}