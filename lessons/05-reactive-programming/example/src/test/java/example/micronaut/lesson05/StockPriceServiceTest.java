package example.micronaut.lesson05;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson05.model.StockPrice;
import example.micronaut.lesson05.service.StockPriceService;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/**
 * Tests for StockPriceService using StepVerifier.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Testing reactive streams with StepVerifier</li>
 *   <li>Verifying Mono emissions</li>
 *   <li>Verifying Flux emissions</li>
 *   <li>Testing operators</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
class StockPriceServiceTest {

  @Inject StockPriceService stockPriceService;

  @Test
  void testGetCurrentPrice() {
    // When
    Mono<StockPrice> priceMono = stockPriceService.getCurrentPrice("AAPL");

    // Then
    StepVerifier.create(priceMono)
        .assertNext(
            price -> {
              assertThat(price.getSymbol()).isEqualTo("AAPL");
              assertThat(price.getPrice()).isNotNull();
              assertThat(price.getTimestamp()).isNotNull();
              assertThat(price.getChange()).isNotNull();
            })
        .verifyComplete();
  }

  @Test
  void testStreamPrices() {
    // Given
    Flux<StockPrice> priceStream = stockPriceService.streamPrices("GOOGL").take(3);

    // Then
    StepVerifier.create(priceStream)
        .expectNextCount(3)
        .verifyComplete();
  }

  @Test
  void testStreamPricesValues() {
    // Given
    Flux<StockPrice> priceStream = stockPriceService.streamPrices("TSLA").take(2);

    // Then
    StepVerifier.create(priceStream)
        .assertNext(price -> assertThat(price.getSymbol()).isEqualTo("TSLA"))
        .assertNext(price -> assertThat(price.getSymbol()).isEqualTo("TSLA"))
        .verifyComplete();
  }

  @Test
  void testStreamPricesWithInterval() {
    // Given
    Flux<StockPrice> priceStream =
        stockPriceService.streamPrices("MSFT", Duration.ofMillis(100)).take(5);

    // Then
    StepVerifier.create(priceStream)
        .expectNextCount(5)
        .verifyComplete();
  }

  @Test
  void testFilterIncreasingPrices() {
    // Given - stream prices and filter for increasing ones
    Flux<StockPrice> increasingPrices =
        stockPriceService
            .streamPrices("AAPL")
            .filter(price -> price.getChange().startsWith("+"))
            .take(2);

    // Then
    StepVerifier.create(increasingPrices)
        .assertNext(price -> assertThat(price.getChange()).startsWith("+"))
        .assertNext(price -> assertThat(price.getChange()).startsWith("+"))
        .verifyComplete();
  }

  @Test
  void testMapOperator() {
    // Given - transform prices to strings
    Flux<String> priceStrings =
        stockPriceService
            .streamPrices("AAPL")
            .take(2)
            .map(price -> price.getSymbol() + ": $" + price.getPrice());

    // Then
    StepVerifier.create(priceStrings)
        .assertNext(str -> assertThat(str).contains("AAPL: $"))
        .assertNext(str -> assertThat(str).contains("AAPL: $"))
        .verifyComplete();
  }
}
