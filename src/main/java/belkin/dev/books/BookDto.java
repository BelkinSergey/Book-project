package belkin.dev.books;

import jakarta.validation.constraints.*;

public record BookDto(

        @Null
        Long id,

        @Size(max = 30)
        @NotBlank
        String name,

        @NotNull
        Long authorId,

        @Min(0)
        @NotNull
        Integer publicationYear,

        @Min(1)
        @Max(10000)
        @NotNull
        Integer pageNumber,

        @NotNull
        @Max(100000)
        @Min(0)
        Integer cost
) {

}
