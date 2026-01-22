package belkin.dev.author;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    private static final Logger log = LoggerFactory.getLogger(AuthorController.class);

    private final AuthorService authorService;

    private final AuthorDtoConverter dtoConverter;

    public AuthorController(AuthorService authorService, AuthorDtoConverter dtoConverter) {
        this.authorService = authorService;
        this.dtoConverter = dtoConverter;
    }

    @PostMapping
    public ResponseEntity<AuthorDto> createAuthor(
            @RequestBody @Valid AuthorDto authorToCreate
    ) {
        log.info("get request for create author: author={}", authorToCreate);
        Author createdAuthor = authorService.createAuthor(
                dtoConverter.toDomain(authorToCreate)
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(dtoConverter.toDto(createdAuthor));
    }

    @GetMapping
    public List<AuthorDto> getAllAuthors() {
        log.info("get request for get all authors");
        return authorService.getAllAuthors().stream()
                .map(dtoConverter::toDto)
                .toList();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteAuthor(
            @PathVariable("id") Long authorId
    ) {
        log.info("get request for delete author: id={}", authorId);
        authorService.deleteAuthor(authorId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

}
