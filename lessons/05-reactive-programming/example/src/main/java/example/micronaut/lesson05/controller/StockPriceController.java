package example.micronaut.lesson05.controller;

import example.micronaut.lesson05.model.StockPrice;
import example.micronaut.lesson05.service.StockPriceService;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * REST controller for streaming stock prices.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Returning Mono for single values</li>
 *   <li>Returning Flux for streaming with Server-Sent Events</li>
 *   <li>Backpressure handling strategies</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/stocks")
@RequiredArgsConstructor
public class StockPriceController {

  private final StockPriceService stockPriceService;

  /**
   * Get current stock price (single value).
   *
   * <p>GET /api/stocks/current?symbol=AAPL
   *
   * @param symbol stock symbol
   * @return Mono with current stock price
   */
  @Get("/current")
  public Mono<StockPrice> getCurrentPrice(@QueryValue(defaultValue = "AAPL") String symbol) {
    log.info("Fetching current price for {}", symbol);
    return stockPriceService.getCurrentPrice(symbol);
  }

  /**
   * Stream stock prices using Server-Sent Events (SSE).
   *
   * <p>GET /api/stocks/stream?symbol=AAPL
   *
   * <p>Client receives continuous stream of price updates.
   *
   * @param symbol stock symbol
   * @return Flux of stock prices
   */
  @Get(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<StockPrice> streamPrices(@QueryValue(defaultValue = "AAPL") String symbol) {
    log.info("Starting SSE stream for {}", symbol);
    return stockPriceService.streamPrices(symbol);
  }

  /**
   * Stream with backpressure handling - buffer strategy. Buffers up to 100 items if consumer is
   * slow.
   *
   * @param symbol stock symbol
   * @return Flux of stock prices with buffering
   */
  @Get(value = "/stream/buffered", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<StockPrice> streamBuffered(@QueryValue(defaultValue = "AAPL") String symbol) {
    return stockPriceService
        .streamPrices(symbol, Duration.ofMillis(100))
        .onBackpressureBuffer(100)
        .doOnNext(price -> log.debug("Emitting buffered price: {}", price));
  }

  /**
   * Stream with backpressure handling - drop strategy. Drops items if consumer can't keep up.
   *
   * @param symbol stock symbol
   * @return Flux of stock prices with drop strategy
   */
  @Get(value = "/stream/drop", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<StockPrice> streamDrop(@QueryValue(defaultValue = "AAPL") String symbol) {
    return stockPriceService
        .streamPrices(symbol, Duration.ofMillis(100))
        .onBackpressureDrop(dropped -> log.warn("Dropped price update: {}", dropped))
        .doOnNext(price -> log.debug("Emitting price: {}", price));
  }

  /**
   * Stream limited number of updates. Automatically completes after sending N items.
   *
   * @param symbol stock symbol
   * @param count number of items to emit
   * @return Flux of stock prices limited to count items
   */
  @Get(value = "/stream/limited", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<StockPrice> streamLimited(
      @QueryValue(defaultValue = "AAPL") String symbol,
      @QueryValue(defaultValue = "10") int count) {
    log.info("Streaming {} prices for {}", count, symbol);
    return stockPriceService.streamPrices(symbol).take(count);
  }

  /**
   * Stream filtered prices - only increasing prices.
   *
   * @param symbol stock symbol
   * @return Flux of stock prices that are increasing
   */
  @Get(value = "/stream/increasing", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<StockPrice> streamIncreasing(@QueryValue(defaultValue = "AAPL") String symbol) {
    return stockPriceService
        .streamPrices(symbol)
        .filter(price -> price.getChange().startsWith("+"));
  }
}
