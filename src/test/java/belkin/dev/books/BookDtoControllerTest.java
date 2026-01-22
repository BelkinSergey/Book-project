package belkin.dev.books;

import belkin.dev.AbstractTest;
import belkin.dev.author.Author;
import belkin.dev.author.AuthorService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


class BookDtoControllerTest extends AbstractTest {


    @Autowired
    private BookService bookService;

    @Autowired
    private AuthorService authorService;


    @Test
    void shouldSuccessCreateBook() throws Exception {

        Author author = createDummyAuthor();
        var book = new BookDto(
                null,
                "some-name",
                author.id(),
                2024,
                100,
                6000
        );
        String bookJson = objectMapper.writeValueAsString(book);

        String createdBookJson = mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson)
                )
                .andExpect(status().is(201))
                .andReturn()
                .getResponse()
                .getContentAsString();

        BookDto bookDtoResponse = objectMapper.readValue(createdBookJson, BookDto.class);

        Assertions.assertNotNull(bookDtoResponse.id());
        Assertions.assertEquals(book.name(), bookDtoResponse.name());
    }


    @Test
    void shouldNotCreateBookWhenRequestNotValid() throws Exception {
        var book = new BookDto(
                null,
                null,
                1L,
                2024,
                100,
                5000
        );
        String bookJson = objectMapper.writeValueAsString(book);

       mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson)
                )
                .andExpect(status().is(400));

    }

    @Test
    void shouldSuccessSearchBookById() throws Exception {

        var author = createDummyAuthor();
        var book = new Book(
                null,
                "Kolobok",
                author.id(),
                2024,
                100,
                5000
        );

        book = bookService.createBook(book);


        String foundBookJson= mockMvc.perform(get("/books/{id}", book.id()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        BookDto foundBookDto = objectMapper.readValue(foundBookJson, BookDto.class);

        org.assertj.core.api.Assertions.assertThat(book)
                .usingRecursiveComparison()
                .isEqualTo(foundBookDto);
    }

    private Author createDummyAuthor() {

        return authorService.createAuthor(new Author(
                null,
                "author-name" + getRandomInt(),
                1900,
                List.of()
        ));
    }
}