package belkin.dev;

import jakarta.validation.constraints.*;

public record Book(

        @Null
        Long id,

        @Size(max = 30)
        @NotBlank
        String name,

        @Size(max = 30)
        @NotBlank
        String authorName,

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
