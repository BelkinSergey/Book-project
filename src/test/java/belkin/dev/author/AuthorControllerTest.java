package belkin.dev.author;

import belkin.dev.AbstractTest;
import belkin.dev.books.Book;
import belkin.dev.books.BookService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.stream.IntStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


class AuthorControllerTest extends AbstractTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private BookService bookService;

    @Test
    void shouldSuccessCreateAuthor() throws Exception {
        var author = new AuthorDto(
                null,
                "author-name" + getRandomInt(),
                1900,
                List.of()
        );
        String authorJson = objectMapper.writeValueAsString(author);

        String createdAuthorJson = mockMvc.perform(post("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authorJson)
                )
                .andExpect(status().is(201))
                .andReturn()
                .getResponse()
                .getContentAsString();

        var authorDtoResponse = objectMapper.readValue(createdAuthorJson, Author.class);

        Assertions.assertNotNull(authorDtoResponse.id());
        Assertions.assertEquals(authorDtoResponse.name(), author.name());
        Assertions.assertTrue(authorRepository.existsById(authorDtoResponse.id()));
    }

    @Test
    @WithMockUser(username = "admin", authorities = "ADMIN")
    void shouldSuccessDeleteAuthor() throws Exception {

        var author = authorService.createAuthor(new Author(
                null,
                "author-name" + getRandomInt(),
                1990,
                List.of()
        ));
        List<Book> authorBooks = IntStream.range(0, 10)
                .mapToObj(i -> createBookToAuthor(author.id()))
                .toList();

        mockMvc.perform(
                        delete("/authors/{id}", author.id())
                )
                .andExpect(status().is(HttpStatus.NO_CONTENT.value()));

        Assertions.assertFalse(authorRepository.existsById(author.id()));
        authorBooks.forEach(book -> {
            var updatedBook = bookService.findById(book.id());
            Assertions.assertNull(updatedBook.authorId());
        });
    }

    private Book createBookToAuthor(Long authorId) {
        return bookService.createBook(new Book(
                null,
                "some-book",
                authorId,
                2000,
                100,
                6000
        ));
    }
}