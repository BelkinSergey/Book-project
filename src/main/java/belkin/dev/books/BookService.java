package belkin.dev.books;

import belkin.dev.author.AuthorService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    public final BookRepository bookRepository;
    private final BookEntityConverter entityConverter;
    private final AuthorService authorService;


    public BookService(BookRepository bookRepository, BookEntityConverter bookEntityConverter, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.entityConverter = bookEntityConverter;
        this.authorService = authorService;

    }

    public List<Book> searchAllBooks(BookSearchFilter bookSearchFilter) {

        int pageSize = bookSearchFilter.pageSize() != null
                ? bookSearchFilter.pageSize() : 3;

        int pageNumber = bookSearchFilter.pageNumber() != null
                ? bookSearchFilter.pageNumber() : 0;
        Pageable pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        return bookRepository.searchBooks(
                        bookSearchFilter.authorId(),
                        bookSearchFilter.maxCost(),
                        pageable

                )

                .stream()
                .map(entityConverter::toDomain)
                .toList();
    }

    public Book createBook(Book bookToCreate) {

        checkAuthorExistence(bookToCreate.authorId());

        var bookToSave = entityConverter.toEntity(bookToCreate);
        var savedEntity = bookRepository.save(bookToSave);

        return entityConverter.toDomain(savedEntity);
    }

    public Book findById(Long id) {
        var foundBook = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "no find book by id=%s".formatted(id)
                ));

        return entityConverter.toDomain(foundBook);

    }

    public void deleteBook(Long id) {

        if (!bookRepository.existsById(id)) {
            throw new EntityNotFoundException("no find book by id=%s".formatted(id));
        }
        bookRepository.deleteById(id);
    }

    public Book updateBook(Long id, Book bookToUpdate) {

        if (!bookRepository.existsById(id)) {
            throw new EntityNotFoundException("no find book by id=%s".formatted(id));
        }
        checkAuthorExistence(bookToUpdate.id());
        bookRepository.updateBook(
                id,
                bookToUpdate.name(),
                bookToUpdate.authorId(),
                bookToUpdate.publicationYear(),
                bookToUpdate.pageNumber(),
                bookToUpdate.cost()
        );
        return entityConverter.toDomain(
                bookRepository.findById(id).orElseThrow()
        );
    }


    private void checkAuthorExistence(Long authorId) {
        if (!authorService.isAuthorExistsById(authorId)) {
            throw new IllegalArgumentException("Author not exist by id%s"
                    .formatted(authorId));
        }
    }


}
