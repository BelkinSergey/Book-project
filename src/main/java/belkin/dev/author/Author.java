package belkin.dev.author;

import java.util.List;

public record Author(
        Long id,

        String name,

        Integer birthYear,

        List<belkin.dev.books.Book> books

) {


}
