package ch.dboeckli.guru.jpa.jdbc.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthorTest {

    @Test
    void testAuthorSettersAndGetters() {
        Author author = new Author();

        author.setId(1L);
        author.setFirstName("John");
        author.setLastName("Doe");

        assertEquals(1L, author.getId());
        assertEquals("John", author.getFirstName());
        assertEquals("Doe", author.getLastName());
    }

    @Test
    void testAuthorEquality() {
        Author author1 = new Author();
        Author author2 = new Author();
        Author author3 = new Author();

        author1.setId(1L);
        author2.setId(1L);
        author3.setId(2L);

        assertEquals(author1, author2);
        assertNotEquals(author1, author3);
    }

    @Test
    void testAuthorHashCode() {
        Author author1 = new Author();
        Author author2 = new Author();

        author1.setId(1L);
        author2.setId(1L);

        assertEquals(author1.hashCode(), author2.hashCode());
    }

    @Test
    void testAuthorEqualityWithNullId() {
        Author author1 = new Author();
        Author author2 = new Author();

        assertEquals(author1, author2);

        author1.setId(1L);
        assertNotEquals(author1, author2);
    }

    @Test
    void testAuthorEqualsSameInstance() {
        Author author = new Author();

        assertEquals(author, author);
    }

    @Test
    void testAuthorNotEqualsNullAndOtherType() {
        Author author = new Author();
        author.setId(1L);

        assertNotEquals(author, null);
        assertNotEquals(author, "not an author");
    }

    @Test
    void testAuthorHashCodeWithNullId() {
        assertEquals(0, new Author().hashCode());
    }

    @Test
    void testAuthorWithNullIdNotEqualToAuthorWithId() {
        Author authorWithoutId = new Author();
        Author authorWithId = new Author();
        authorWithId.setId(1L);

        assertNotEquals(authorWithoutId, authorWithId);
    }

}