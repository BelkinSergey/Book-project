package belkin.dev;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc; //помогает отправлять http запросы прямо из джава когда во время тестов к нашим контроллерам

    @Autowired
    private BookService bookService;

    private final ObjectMapper objectMapper = new ObjectMapper();// для перевода джава объектов в json и обратно

    @Test
    void shouldSuccessCreateBook() throws Exception {
        var book = new Book(null,
                null,
                "Andrew",
                2024,
                100,
                5000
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

        Book bookResponse=objectMapper.readValue(createdBookJson, Book.class);

        Assertions.assertNotNull(bookResponse.id());
        Assertions.assertEquals(book.name(), bookResponse.name());
    }

    @Test
    void shouldNotCreateBookWhenRequestNotValid() throws Exception {
        var book = new Book(null,
                null,
                "Andrew",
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
        var book = new Book(null,
                "Kolobok",
                "Andrew",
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

        Book foundBook = objectMapper.readValue(foundBookJson, Book.class);

        org.assertj.core.api.Assertions.assertThat(book)
                .usingRecursiveComparison()
                .isEqualTo(foundBook);
    }
}