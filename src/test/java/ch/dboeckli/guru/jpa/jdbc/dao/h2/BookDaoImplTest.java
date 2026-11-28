package ch.dboeckli.guru.jpa.jdbc.dao.h2;

import ch.dboeckli.guru.jpa.jdbc.dao.AuthorDao;
import ch.dboeckli.guru.jpa.jdbc.dao.AuthorDaoImpl;
import ch.dboeckli.guru.jpa.jdbc.dao.BookDao;
import ch.dboeckli.guru.jpa.jdbc.dao.BookDaoImpl;
import ch.dboeckli.guru.jpa.jdbc.domain.Author;
import ch.dboeckli.guru.jpa.jdbc.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@Import({ BookDaoImpl.class, AuthorDaoImpl.class })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
class BookDaoImplTest {

    @Autowired
    BookDao bookDao;

    @Autowired
    AuthorDao authorDao;

    private Author createAuthor() {
        Author author = new Author();
        author.setFirstName("John");
        author.setLastName("Doe");
        return authorDao.createAuthor(author);
    }

    @Test
    void getById() {
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("Guguseli Name");
        Book saved = bookDao.saveNewBook(book);

        Book retrievedBook = bookDao.getById(saved.getId());
        assertThat(retrievedBook.getId()).isNotNull();
    }

    @Test
    void findBookByTitle() {
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("Giguseli Name");
        bookDao.saveNewBook(book);

        Book retrievedBook = bookDao.findBookByTitle("Giguseli Name");
        assertThat(retrievedBook).isNotNull();
    }

    @Test
    void saveNewBook() {
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("my book");
        Book saved = bookDao.saveNewBook(book);

        assertThat(saved).isNotNull();
    }

    @Test
    void updateBook() {
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("my book");
        Book saved = bookDao.saveNewBook(book);

        saved.setTitle("New Book");
        bookDao.updateBook(saved);

        Book fetched = bookDao.getById(saved.getId());

        assertThat(fetched.getTitle()).isEqualTo("New Book");
    }

    @Test
    void deleteBookById() {
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("my book");
        Book saved = bookDao.saveNewBook(book);

        bookDao.deleteBookById(saved.getId());

        Book deleted = bookDao.getById(saved.getId());

        assertThat(deleted).isNull();
    }

    @Test
    void saveNewBookWithAuthorSetsAuthorId() {
        Author author = createAuthor();
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("Book with author");
        book.setAuthorId(author);

        Book saved = bookDao.saveNewBook(book);
        Book fetched = bookDao.getById(saved.getId());

        assertThat(fetched.getAuthorId()).isNotNull();
        assertThat(fetched.getAuthorId().getId()).isEqualTo(author.getId());
    }

    @Test
    void updateBookWithAuthorKeepsAuthorId() {
        Author author = createAuthor();
        Book book = new Book();
        book.setIsbn("1234");
        book.setPublisher("Self");
        book.setTitle("Original");
        book.setAuthorId(author);
        Book saved = bookDao.saveNewBook(book);

        saved.setTitle("Updated");
        bookDao.updateBook(saved);

        Book fetched = bookDao.getById(saved.getId());
        assertThat(fetched.getTitle()).isEqualTo("Updated");
        assertThat(fetched.getAuthorId().getId()).isEqualTo(author.getId());
    }

    @Test
    void getByIdUnknownReturnsNull() {
        assertThat(bookDao.getById(-1L)).isNull();
    }

    @Test
    void findBookByTitleUnknownReturnsNull() {
        assertThat(bookDao.findBookByTitle("does-not-exist")).isNull();
    }

}