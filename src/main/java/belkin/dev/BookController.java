package belkin.dev;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookController {

    private final BookService bookService;
    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public List<Book> getAllBooks(@RequestParam(value = "authorName", required = false) String authorName,
                                  @RequestParam(name = "maxCost", required = false) Integer maxCost) {
        log.info("Get request for getAllBooks");
        return bookService.searchAllBooks(authorName, maxCost);
    }

    @PostMapping("/books")
    public ResponseEntity<Book> createBook(@RequestBody @Valid Book bookToCreate) {//берем из тела запроса
        log.info("Get request for create book: book = {}", bookToCreate);

        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(bookToCreate));
    }

    @GetMapping("/books/{id}")
    public Book findById(@PathVariable("id") Long id) {
        log.info("получить запрос на поиск  id: id{}", id);
        return bookService.findById(id);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteById(@Valid @PathVariable Long id) {
        log.info("Удаляем книгу по id {}", id);
        bookService.deleteBook(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<Book> updateBook(@Valid @PathVariable Long id, @Valid @RequestBody Book book) {
        log.info("Обновляем книгу по id {}, данные {}", id, book);
        return ResponseEntity.status(HttpStatus.OK)
                .body(bookService.updateBook(id, book));
    }
}
