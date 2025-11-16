package example.micronaut.lesson09.controller;

import example.micronaut.lesson09.model.Book;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for book operations with comprehensive OpenAPI documentation.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/books")
@Tag(name = "Books", description = "Operations related to book management")
public class BookController {

  private final Map<Long, Book> books = new ConcurrentHashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  public BookController() {
    // Initialize with sample books
    createBook(
        new Book(
            null,
            "Clean Code",
            "Robert C. Martin",
            "978-0132350884",
            464,
            "Software Engineering"));
    createBook(
        new Book(
            null,
            "Effective Java",
            "Joshua Bloch",
            "978-0134685991",
            416,
            "Programming"));
  }

  @Get
  @Operation(summary = "Get all books", description = "Retrieves a list of all books in the library")
  @ApiResponse(
      responseCode = "200",
      description = "Successfully retrieved list",
      content = @Content(schema = @Schema(implementation = Book.class)))
  public List<Book> listBooks() {
    log.debug("Listing all books");
    return new ArrayList<>(books.values());
  }

  @Get("/{id}")
  @Operation(summary = "Get book by ID", description = "Retrieves a specific book by its ID")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Book found",
            content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "404", description = "Book not found")
      })
  public HttpResponse<Book> getBook(
      @Parameter(description = "ID of the book to retrieve", required = true) @PathVariable Long id) {
    log.debug("Getting book with ID: {}", id);
    return books.containsKey(id)
        ? HttpResponse.ok(books.get(id))
        : HttpResponse.notFound();
  }

  @Post
  @Status(HttpStatus.CREATED)
  @Operation(summary = "Create a new book", description = "Adds a new book to the library")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Book created successfully",
            content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input")
      })
  public Book createBook(
      @Parameter(description = "Book object to create", required = true) @Valid @Body Book book) {
    Long id = idGenerator.getAndIncrement();
    book.setId(id);
    books.put(id, book);
    log.info("Created book: {} (ID: {})", book.getTitle(), id);
    return book;
  }

  @Put("/{id}")
  @Operation(summary = "Update a book", description = "Updates an existing book")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Book updated successfully",
            content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "404", description = "Book not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
      })
  public HttpResponse<Book> updateBook(
      @Parameter(description = "ID of the book to update", required = true) @PathVariable Long id,
      @Parameter(description = "Updated book object", required = true) @Valid @Body Book book) {
    if (!books.containsKey(id)) {
      return HttpResponse.notFound();
    }
    book.setId(id);
    books.put(id, book);
    log.info("Updated book with ID: {}", id);
    return HttpResponse.ok(book);
  }

  @Delete("/{id}")
  @Status(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete a book", description = "Removes a book from the library")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Book not found")
      })
  public HttpResponse<Void> deleteBook(
      @Parameter(description = "ID of the book to delete", required = true) @PathVariable Long id) {
    if (!books.containsKey(id)) {
      return HttpResponse.notFound();
    }
    books.remove(id);
    log.info("Deleted book with ID: {}", id);
    return HttpResponse.noContent();
  }

  @Get("/search")
  @Operation(
      summary = "Search books",
      description = "Search books by author or genre")
  @ApiResponse(
      responseCode = "200",
      description = "Search results",
      content = @Content(schema = @Schema(implementation = Book.class)))
  public List<Book> searchBooks(
      @Parameter(description = "Author name to search for") @QueryValue(required = false)
          String author,
      @Parameter(description = "Genre to filter by") @QueryValue(required = false) String genre) {
    log.debug("Searching books - author: {}, genre: {}", author, genre);

    return books.values().stream()
        .filter(book -> author == null || book.getAuthor().toLowerCase().contains(author.toLowerCase()))
        .filter(book -> genre == null || book.getGenre() != null && book.getGenre().equalsIgnoreCase(genre))
        .toList();
  }
}
