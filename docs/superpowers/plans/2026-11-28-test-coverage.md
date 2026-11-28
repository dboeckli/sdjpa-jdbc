# Testabdeckung erhöhen — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Die in SonarCloud offenen 41 Zeilen abdecken (DAO-Fehlerpfade, H2-Randfälle, Domain-`equals`).

**Architecture:** Reine Test-Ergänzung, keine Produktionsänderung. Mockito-Unit-Tests für unerreichbare Fehlerpfade, H2-Tests für erreichbare Randfälle, Domain-Tests für `equals`/`hashCode`-Zweige.

**Tech Stack:** Java 25, Spring Boot 4, JUnit 5, Mockito (via `spring-boot-starter-test`), AssertJ.

**Spec:** `docs/superpowers/specs/2026-11-28-test-coverage-design.md`

## Global Constraints

- Keine Änderung an `src/main/java` — nur Tests.
- Namenskonvention: `*Test` = Unit (surefire), keine Docker-Abhängigkeit.
- Formatierung: `./mvnw spring-javaformat:apply`.
- Bestehende Testmethoden nicht löschen/umbenennen.
- Coverage-Tests sollen bestehendes Verhalten pinnen; sie sind beim ersten Lauf grün (kein klassisches Red-Green).

## Review Focus

- `createAuthor`/`saveNewBook` mit `executeUpdate() == 0` → `null`, kein Leak.
- `getGeneratedKeys()` liefert kein Resultset-Next → `null`.
- `Connection.close()`/`ResultSet.close()` wirft `SQLException` → Log, keine Exception nach außen.
- Buch speichern/aktualisieren **mit** Autor → `setLong(4, …)` statt `setNull`.
- `equals` mit sich selbst / `null` / Fremdtyp.

---

### Task 1: `AuthorDaoImpl` Fehlerpfade (Mockito)

**Files:**
- Create: `src/test/java/ch/dboeckli/guru/jpa/jdbc/dao/mock/AuthorDaoImplMockTest.java`

**Interfaces:**
- Consumes: `AuthorDaoImpl(DataSource)`, `AuthorDao`, `Author`.
- Produces: —

- [ ] **Step 1: Testklasse schreiben** mit `@ExtendWith(MockitoExtension.class)`, Feldern `DataSource dataSource`, `Connection connection`, `PreparedStatement statement`, `ResultSet resultSet` (`@Mock`), `@InjectMocks AuthorDaoImpl authorDao`.

Testmethoden (nur bei Bedarf stubbing, `Mockito.lenient()` nicht nötig):
- `getByIdReturnsNullOnSQLException`: `when(dataSource.getConnection()).thenThrow(new SQLException("x"))`; `assertThat(authorDao.getById(1L)).isNull()`.
- `findAuthorByNameReturnsNullOnSQLException`: analog.
- `createAuthorReturnsNullWhenNoRowsAffected`: `connection.prepareStatement(anyString(), anyInt())` → `statement`; `when(statement.executeUpdate()).thenReturn(0)`; `assertThat(authorDao.createAuthor(new Author())).isNull()`.
- `createAuthorReturnsNullWhenNoGeneratedKey`: `executeUpdate()` → `1`, `getGeneratedKeys()` → `resultSet`, `resultSet.next()` → `false`; Ergebnis `null`.
- `createAuthorReturnsNullOnSQLException` / `updateAuthorReturnsNullOnSQLException` / `deleteAuthorThrowsNothingOnSQLException`: Pfad über `dataSource.getConnection()`-Throw; update/delete liefern `null` bzw. werfen nicht.
- `updateAuthorReturnsUpdatedAuthor`: `getConnection`→`connection`, `prepareStatement`→`statement`, danach `getById` über zweite Interaktion; vereinfachend nur `assertThat(...).isNull()` im Fehlerfall testen, Happy-Path ist durch H2 abgedeckt.

- [ ] **Step 2: Ausführen**

Run: `./mvnw test -Dtest=AuthorDaoImplMockTest`
Expected: BUILD SUCCESS, alle Tests grün.

### Task 2: `BookDaoImpl` Fehlerpfade (Mockito)

**Files:**
- Create: `src/test/java/ch/dboeckli/guru/jpa/jdbc/dao/mock/BookDaoImplMockTest.java`

**Interfaces:**
- Consumes: `BookDaoImpl(DataSource, AuthorDao)`, `BookDao`, `Book`, `AuthorDao`.
- Produces: —

- [ ] **Step 1: Testklasse schreiben** analog Task 1 mit `@Mock DataSource`, `@Mock AuthorDao authorDao`, `@InjectMocks BookDaoImpl bookDao`.

Testmethoden:
- `getByIdReturnsNullOnSQLException`
- `findBookByTitleReturnsNullOnSQLException`
- `findBookByTitleReturnsNullWhenNotFound`: `resultSet.next()` → `false`; Ergebnis `null` (Zeile 68).
- `saveNewBookReturnsNullWhenNoRowsAffected`: `executeUpdate()` → `0`.
- `saveNewBookReturnsNullWhenNoGeneratedKey`: `executeUpdate()` → `1`, `getGeneratedKeys()` → `resultSet`, `next()` → `false`.
- `saveNewBookReturnsNullOnSQLException`
- `updateBookReturnsNullOnSQLException`
- `deleteBookThrowsNothingOnSQLException`

- [ ] **Step 2: Ausführen**

Run: `./mvnw test -Dtest=BookDaoImplMockTest`
Expected: BUILD SUCCESS.

### Task 3: `ConnectionHandler` Fehlerpfad

**Files:**
- Create: `src/test/java/ch/dboeckli/guru/jpa/jdbc/dao/ConnectionHandlerTest.java`

**Interfaces:**
- Consumes: `ConnectionHandler.closeConnection(ResultSet, PreparedStatement, Connection)`.
- Produces: —

- [ ] **Step 1: Test schreiben**
  - `closesAllResources`: Mocks, `verify` je `close()`.
  - `doesNotThrowWhenResultSetCloseFails`: `doThrow(new SQLException("boom")).when(resultSet).close()`; `assertThatCode(() -> ConnectionHandler.closeConnection(resultSet, statement, connection)).doesNotThrowAnyException()`; `verify(statement).close(); verify(connection).close();`
  - `handlesNullArguments`: `assertThatCode(() -> ConnectionHandler.closeConnection(null, null, null)).doesNotThrowAnyException()`.
- [ ] **Step 2: Ausführen**

Run: `./mvnw test -Dtest=ConnectionHandlerTest`
Expected: BUILD SUCCESS.

### Task 4: H2-Randfälle (Book mit Autor, nicht gefunden)

**Files:**
- Modify: `src/test/java/ch/dboeckli/guru/jpa/jdbc/dao/h2/BookDaoImplTest.java`
- Modify: `src/test/java/ch/dboeckli/guru/jpa/jdbc/dao/h2/AuthorDaoImplTest.java`

**Interfaces:**
- Consumes: `BookDao`, `AuthorDao`, `Book`, `Author`.

- [ ] **Step 1: `BookDaoImplTest` ergänzen**
  - `saveNewBookWithAuthorSetsAuthorId`: Autor via `AuthorDao` anlegen (`@Autowired` ergänzen), `book.setAuthorId(author)`, speichern, `getById` → `getAuthorId().getId()` gleich Autor-ID (Zeile 86).
  - `updateBookWithAuthor`: Buch mit Autor speichern, Titel ändern, `updateBook`, erneut laden, Autor-ID prüfen (Zeile 130).
  - `getByIdUnknownReturnsNull`: `bookDao.getById(-1L)` → `null`.
  - `findBookByTitleUnknownReturnsNull`: → `null`.
- [ ] **Step 2: `AuthorDaoImplTest` ergänzen**
  - `findAuthorByNameUnknownReturnsNull`: → `null` (Zeile 70).
- [ ] **Step 3: Ausführen**

Run: `./mvnw test -Dtest=BookDaoImplTest,AuthorDaoImplTest`
Expected: BUILD SUCCESS.

### Task 5: Domain `equals`/`hashCode`-Zweige

**Files:**
- Modify: `src/test/java/ch/dboeckli/guru/jpa/jdbc/domain/AuthorTest.java`
- Modify: `src/test/java/ch/dboeckli/guru/jpa/jdbc/domain/BookTest.java`

**Interfaces:**
- Consumes: `Author`, `Book`.

- [ ] **Step 1: `AuthorTest` ergänzen**
  - `testAuthorEqualsSameInstance`: `assertEquals(author, author)` (Zeile 28).
  - `testAuthorNotEqualsNullAndOtherType`: `assertNotEquals(author, null)`, `assertNotEquals(author, "x")` (Zeile 30).
  - `testAuthorHashCodeWithNullId`: `assertEquals(0, new Author().hashCode())`.
- [ ] **Step 2: `BookTest` ergänzen** (analog, Zeilen 38/40 + Null-`hashCode`).
- [ ] **Step 3: Ausführen**

Run: `./mvnw test -Dtest=AuthorTest,BookTest`
Expected: BUILD SUCCESS.

### Task 6: Gesamtverifikation

- [ ] **Step 1: Format anwenden**

Run: `./mvnw spring-javaformat:apply`
Expected: BUILD SUCCESS.

- [ ] **Step 2: Unit-Tests**

Run: `./mvnw test`
Expected: BUILD SUCCESS, keine Fehler.

- [ ] **Step 3: Diff-Review erzeugen**

Run: `mkdir -p target/review && git diff master > target/review/changes.patch`
Expected: Patch enthält nur die Test- und Doku-Dateien.
