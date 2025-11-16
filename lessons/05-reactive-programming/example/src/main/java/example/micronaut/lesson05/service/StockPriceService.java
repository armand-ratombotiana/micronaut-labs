package example.micronaut.lesson05.service;

import example.micronaut.lesson05.model.StockPrice;
import jakarta.inject.Singleton;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service for generating and streaming stock prices.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Creating Flux streams with Flux.interval</li>
 *   <li>Returning Mono for single values</li>
 *   <li>Reactive stream operators (map, filter, etc.)</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
public class StockPriceService {

  private final Random random = new Random();
  private BigDecimal currentPrice = new BigDecimal("150.00");

  /**
   * Stream stock prices at 1-second intervals.
   *
   * <p>This is a cold stream - each subscriber gets their own independent stream.
   *
   * @param symbol stock symbol (e.g., AAPL)
   * @return Flux of stock prices
   */
  public Flux<StockPrice> streamPrices(String symbol) {
    log.info("Starting price stream for symbol: {}", symbol);

    return Flux.interval(Duration.ofSeconds(1))
        .map(tick -> generateStockPrice(symbol))
        .doOnCancel(() -> log.info("Price stream cancelled for {}", symbol))
        .doOnComplete(() -> log.info("Price stream completed for {}", symbol));
  }

  /**
   * Stream stock prices with a custom interval.
   *
   * @param symbol stock symbol
   * @param interval emission interval
   * @return Flux of stock prices
   */
  public Flux<StockPrice> streamPrices(String symbol, Duration interval) {
    return Flux.interval(interval).map(tick -> generateStockPrice(symbol));
  }

  /**
   * Get a single current price (returns Mono).
   *
   * @param symbol stock symbol
   * @return Mono with current stock price
   */
  public Mono<StockPrice> getCurrentPrice(String symbol) {
    return Mono.just(generateStockPrice(symbol));
  }

  /**
   * Generate random stock price with realistic fluctuation.
   *
   * @param symbol stock symbol
   * @return generated stock price
   */
  private StockPrice generateStockPrice(String symbol) {
    // Random fluctuation between -2% and +2%
    double changePercent = (random.nextDouble() * 4.0) - 2.0;
    BigDecimal change = currentPrice.multiply(BigDecimal.valueOf(changePercent / 100.0));

    currentPrice = currentPrice.add(change).setScale(2, RoundingMode.HALF_UP);

    // Keep price in reasonable range
    if (currentPrice.compareTo(new BigDecimal("100.00")) < 0) {
      currentPrice = new BigDecimal("100.00");
    }
    if (currentPrice.compareTo(new BigDecimal("200.00")) > 0) {
      currentPrice = new BigDecimal("200.00");
    }

    String changeStr = String.format("%+.2f%%", changePercent);

    return new StockPrice(symbol, currentPrice, Instant.now(), changeStr);
  }
}
