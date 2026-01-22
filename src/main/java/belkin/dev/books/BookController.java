package belkin.dev.books;

import belkin.dev.books.purchase.PurchaseService;
import belkin.dev.security.jwt.AuthenticationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookController {

    private final BookService bookService;

    private final BookDtoConverter dtoConverter;

    private final AuthenticationService authenticationService;

    private final PurchaseService purchaseService;


    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    public BookController(BookService bookService,
                          BookDtoConverter dtoConverter,
                          AuthenticationService authenticationService, PurchaseService purchaseService) {
        this.bookService = bookService;
        this.dtoConverter = dtoConverter;
        this.authenticationService = authenticationService;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/books")
    public List<BookDto> getAllBooks(
            @Valid BookSearchFilter bookSearchFilter
    ) {
        log.info("Get request for getAllBooks");
        return bookService.searchAllBooks(bookSearchFilter).stream()
                .map(dtoConverter::toDto)
                .toList();
    }

    @PostMapping("/books")
    public ResponseEntity<BookDto> createBook(@RequestBody @Valid BookDto bookDtoToCreate) {//берем из тела запроса
        log.info("Get request for create book: book = {}", bookDtoToCreate);

        var createdBook = bookService.createBook(
                dtoConverter.toDomain(bookDtoToCreate)
        );
        return ResponseEntity.status(HttpStatus.CREATED).
                body(dtoConverter.toDto(createdBook));
    }

    @GetMapping("/books/{id}")
    public BookDto findById(@PathVariable("id") Long id) {
        log.info("получить запрос на поиск  id: id{}", id);

        var foundBook = bookService.findById(id);
        return dtoConverter.toDto(foundBook);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteById(@Valid @PathVariable Long id) {
        log.info("Удаляем книгу по id {}", id);
        bookService.deleteBook(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/books/{id}")
    public BookDto updateBook(@Valid @PathVariable Long id, @Valid @RequestBody BookDto bookDtoToUpdate) {
        log.info("Обновляем книгу по id {}, данные {}", id, bookDtoToUpdate);
        var updatedBook = bookService.updateBook(
                id,
                dtoConverter.toDomain(bookDtoToUpdate)
        );

        return dtoConverter.toDto(updatedBook);
    }

    @PostMapping("/books/{id}/purchase")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<Void> purchaseBook(
            @PathVariable("id") Long bookId
    ) {
        log.info("get request for book purchase: bookId={}", bookId);
        var currenUser = authenticationService.getCurrentAuthenticatedUserOrThrow();
        purchaseService.bookPerformPurchase(currenUser, bookId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .build();

    }
}
