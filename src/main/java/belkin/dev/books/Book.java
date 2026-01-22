package belkin.dev.books;

public record Book(

        Long id,

        String name,

        Long authorId,

        Integer publicationYear,

        Integer pageNumber,

        Integer cost
) {
}
