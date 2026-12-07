package at.example.employment.client;
import java.time.Duration;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import at.example.employment.exception.ResourceNotFoundException;

@Service
public class JobOfferClient {
    private final RestClient restClient;
    // Fachliche 404-Antworten werden nicht als Ausfall gezählt.
    private final CircuitBreaker circuitBreaker = CircuitBreaker.of("job-offer-service",
        CircuitBreakerConfig.custom().slidingWindowSize(5).minimumNumberOfCalls(3)
            .failureRateThreshold(50).waitDurationInOpenState(Duration.ofSeconds(15))
            .permittedNumberOfCallsInHalfOpenState(2)
            .ignoreExceptions(ResourceNotFoundException.class).build());

    @Autowired
    public JobOfferClient(RestClient.Builder builder,
            @Value("${job-offer-service.url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        // Begrenzt Verbindungsaufbau und Lesezeit.
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(2000);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }

    // Erlaubt einen isolierten HTTP-Vertragstest mit MockRestServiceServer.
    JobOfferClient(RestClient restClient) { this.restClient = restClient; }

    public JobOfferSnapshot findById(long id) {
        try {
            return circuitBreaker.executeSupplier(() -> requestJobOffer(id));
        } catch (CallNotPermittedException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Job offer service temporarily unavailable");
        }
    }

    private JobOfferSnapshot requestJobOffer(long id) {
        try {
            var offer = restClient.get().uri("/api/job-offers/{id}", id)
                .retrieve().body(JobOfferSnapshot.class);
            // Keine Bewerbung zulassen, wenn die externe Antwort ungültig ist.
            if (offer == null || offer.id() == null || offer.active() == null || offer.id() != id) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Invalid job offer service response");
            }
            return offer;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Job offer not found: " + id);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Job offer service unavailable", e);
        }
    }
}
