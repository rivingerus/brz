package at.example.employment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Eigener Spring-Kontext und eigener HTTP-Server.
@SpringBootApplication
public class JobOfferApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobOfferApplication.class, args);
    }
}
