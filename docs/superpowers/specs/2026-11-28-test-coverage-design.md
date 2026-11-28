# Testabdeckung erhöhen (Weg 3) — Design

## Warum

SonarCloud meldet für `dboeckli_sdjpa-jdbc` 77.8 % Coverage (Line 81.0 %, Branch 64.8 %,
41 uncoverage Zeilen). Die offenen Zeilen sind fast ausschließlich Fehlerpfade und
`equals`-Zweige. Ziel ist Transparenz über das Verhalten bei SQL-Fehlern und
Randfällen, nicht eine Zahl um jeden Preis.

## Ziele

- Die identifizierten 41 uncoverage Zeilen abdecken, primär in
  `AuthorDaoImpl`, `BookDaoImpl`, `ConnectionHandler`, `Author`, `Book`.
- Bestehende H2-/MySQL-Tests unverändert lassen.
- Fehlerpfade (`catch (SQLException)`, `throw …no rows/no ID`) deterministisch und
  ohne echte DB testen.

## Nicht-Ziele

- Kein Umbau der Produktions-Clients (DAO-Signaturen, Logging) nur für Tests.
- Kein Docker-Zwang; Mockito-Tests laufen in der normalen `test`-Phase.
- Keine Coverage-Schwellenwert-Änderung in Sonar/CI.

## Constraints

- Java 25, Spring Boot 4, Mockito kommt über `spring-boot-starter-test`.
- Namenskonvention: `*Test` = Unit (surefire).
- Formatierung ist erzwungen (`spring-javaformat`).

## Gewählter Ansatz (Weg 3)

1. **Mockito-Unit-Tests** für die DAO-Fehlerpfade: `DataSource`/`Connection`/
   `PreparedStatement`/`ResultSet` mocken, `SQLException` werfen lassen und die
   `catch`- und `throw`-Zweige prüfen. Neue Klassen `BookDaoImplMockTest`,
   `AuthorDaoImplMockTest`, `ConnectionHandlerTest`.
2. **H2-Edge-Cases** ergänzen: `getById`/`findBookByTitle` bei unbekannter ID/Titel
   → `null`; `saveNewBook`/`updateBook` mit `authorId == null` → `setNull`-Zweig.
3. **Domain-`equals`**: `this == o`, `o == null`, Fremdtyp und `hashCode`-Fall
   `id == null` in `AuthorTest`/`BookTest` ergänzen.

## Dem Builder überlassen

- Genaue Mock-Verdrahtung und Testnamen.
- Ob `ConnectionHandlerTest` eigenständig oder in bestehende Tests integriert wird.
- Reihenfolge der Umsetzung (empfohlen: Mockito-DAOs zuerst).

