package belkin.dev.books.purchase;


import belkin.dev.books.BookService;
import belkin.dev.users.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;

@Service
public class PurchaseService {
    private final BookService bookService;

    private final PurchaseRepository purchaseRepository;

    private static final Logger log = LoggerFactory.getLogger(PurchaseService.class);


    public PurchaseService(BookService bookService, PurchaseRepository purchaseRepository) {
        this.bookService = bookService;
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional
    public void bookPerformPurchase(
            User user,
            Long bookId
    ) {
        var book = bookService.findById(bookId);

        if (purchaseRepository.existsByUserIdAndBookId(user.id(), bookId)) {
            throw new IllegalArgumentException("the user has already bought this book");
        }
        var purchase = new BookPurchaseEntity(
                null,
                bookId,
                user.id(),
                Timestamp.from(Instant.now()),
                book.cost()
        );
        purchaseRepository.save(purchase);
        log.info("user has successfully purchased the book: userId={}, bookId={}",
                user.id(),
                bookId
        );

    }
}
