package belkin.dev.books;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    @Query("""
            SELECT b from BookEntity b
            WHERE (:authorName IS NULL OR b.authorId = :authorName )
            AND (:cost IS NULL OR b.cost < :cost )
            
            """)
    List<BookEntity> searchBooks(
            Long authorName,
            @Param("cost") Integer maxCost,
            Pageable pageable
    );

    @Query(value = """
            SELECT * from books b
            WHERE (:authorName IS NULL OR b.authorId = :authorName )
            AND (:cost IS NULL OR b.cost < :cost )
            
            """, nativeQuery = true)
    List<BookEntity> searchBooksNative(
            String authorName,
            @Param("cost") Integer maxCost
    );

    @Transactional
    @Modifying //надо помечать все запросы на обновление
    @Query("""
            UPDATE BookEntity b
            SET b.name = :name,
            b.authorId = :authorId,
            b.publicationYear = :publicationYear,
            b.pageNumber = :pageNumber,
            b.cost = :cost
            where b.id=:id
            """)
    void updateBook(
            @Param("id") Long id,
            @Param("name") String name,
            @Param("authorId") Long authorId,
            @Param("publicationYear") Integer publicationYear,
            @Param("pageNumber") Integer pageNumber,
            @Param("cost") Integer cost
    );
}
