package example.micronaut.lesson05;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson05.model.StockPrice;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/**
 * Tests for StockPriceController.
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
class StockPriceControllerTest {

  @Inject
  @Client("/")
  HttpClient client;

  @Test
  void testGetCurrentPrice() {
    // When
    StockPrice price =
        client.toBlocking().retrieve(HttpRequest.GET("/api/stocks/current?symbol=AAPL"), StockPrice.class);

    // Then
    assertThat(price).isNotNull();
    assertThat(price.getSymbol()).isEqualTo("AAPL");
    assertThat(price.getPrice()).isNotNull();
  }

  @Test
  void testStreamPrices() {
    // When
    Flux<StockPrice> priceStream =
        Flux.from(client.retrieve(HttpRequest.GET("/api/stocks/stream?symbol=GOOGL"), StockPrice.class))
            .take(3);

    // Then
    StepVerifier.create(priceStream)
        .expectNextCount(3)
        .verifyComplete();
  }

  @Test
  void testStreamLimited() {
    // When
    Flux<StockPrice> priceStream =
        Flux.from(
            client.retrieve(
                HttpRequest.GET("/api/stocks/stream/limited?symbol=TSLA&count=5"), StockPrice.class));

    // Then
    StepVerifier.create(priceStream)
        .expectNextCount(5)
        .verifyComplete();
  }

  @Test
  void testStreamIncreasing() {
    // When
    Flux<StockPrice> increasingStream =
        Flux.from(
                client.retrieve(
                    HttpRequest.GET("/api/stocks/stream/increasing?symbol=AAPL"), StockPrice.class))
            .take(2);

    // Then
    StepVerifier.create(increasingStream)
        .assertNext(price -> assertThat(price.getChange()).startsWith("+"))
        .assertNext(price -> assertThat(price.getChange()).startsWith("+"))
        .verifyComplete();
  }
}
