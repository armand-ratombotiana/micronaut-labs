package example.micronaut.lesson08.controller;

import example.micronaut.lesson08.model.Product;
import example.micronaut.lesson08.service.ProductService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for product operations.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/products")
@RequiredArgsConstructor
public class ProductController {

  private final ProductService productService;

  @Get
  public List<Product> listProducts() {
    return productService.findAll();
  }

  @Get("/{id}")
  public HttpResponse<Product> getProduct(@PathVariable Long id) {
    return productService
        .findById(id)
        .map(HttpResponse::ok)
        .orElse(HttpResponse.notFound());
  }

  @Post
  public HttpResponse<Product> createProduct(@Body Product product) {
    Product created = productService.createProduct(product);
    return HttpResponse.created(created);
  }

  @Put("/{id}")
  public HttpResponse<Product> updateProduct(@PathVariable Long id, @Body Product product) {
    return productService
        .updateProduct(id, product)
        .map(HttpResponse::ok)
        .orElse(HttpResponse.notFound());
  }

  @Delete("/{id}")
  public HttpResponse<Void> deleteProduct(@PathVariable Long id) {
    return productService.deleteProduct(id)
        ? HttpResponse.noContent()
        : HttpResponse.notFound();
  }
}
