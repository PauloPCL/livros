package org.minsait;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

@QuarkusTest
class LivroControllerTest {

    @Test
    void listaSomenteLivrosDisponiveis() {
        String availableIsbn = "9780000000010";
        String borrowedIsbn = "9780000000011";

        criarLivro(availableIsbn, "Disponibilidade Autor");
        Long borrowedId = criarLivro(borrowedIsbn, "Disponibilidade Autor");
        given()
                .when()
                .patch("/livros/" + borrowedId + "/emprestar")
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/livros/disponiveis")
                .then()
                .statusCode(200)
                .body("isbn", hasItem(availableIsbn))
                .body("isbn", not(hasItem(borrowedIsbn)));
    }

    @Test
    void listaLivrosPorPaginaEAutor() {
        criarLivro("9780000000020", "Autor Para Paginar");
        criarLivro("9780000000021", "Autor Para Paginar");
        criarLivro("9780000000022", "Autor Para Paginar");

        given()
                .queryParam("autor", "para paginar")
                .queryParam("pagina", 0)
                .queryParam("tamanho", 2)
                .when()
                .get("/livros")
                .then()
                .statusCode(200)
                .body("size()", equalTo(2));

        given()
                .queryParam("autor", "para paginar")
                .queryParam("pagina", 1)
                .queryParam("tamanho", 2)
                .when()
                .get("/livros")
                .then()
                .statusCode(200)
                .body("size()", equalTo(1));
    }

    @Test
    void postCadastraLivroComSucessoERejeitaDadosInvalidos() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "Livro de teste POST",
                          "autor": "Autor de teste POST",
                          "isbn": "9780000000030",
                          "anoPublicacao": 2020
                        }
                        """)
                .when()
                .post("/livros")
                .then()
                .statusCode(201)
                .body("titulo", equalTo("Livro de teste POST"));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": " ",
                          "autor": "Autor inválido",
                          "isbn": "9780000000031",
                          "anoPublicacao": 2020
                        }
                        """)
                .when()
                .post("/livros")
                .then()
                .statusCode(400);
    }

    @Test
    void emprestaEDevolveLivroComConflitosParaEstadosInvalidos() {
        Long id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "Livro para empréstimo",
                          "autor": "Autor de Teste",
                          "isbn": "9780000000002",
                          "anoPublicacao": 2020
                        }
                        """)
                .when()
                .post("/livros")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

        given()
                .when()
                .patch("/livros/" + id + "/emprestar")
                .then()
                .statusCode(200)
                .body("disponivel", equalTo(false));

        given()
                .when()
                .patch("/livros/" + id + "/emprestar")
                .then()
                .statusCode(409)
                .body(equalTo("Livro já está emprestado"));

        given()
                .when()
                .patch("/livros/" + id + "/devolver")
                .then()
                .statusCode(200)
                .body("disponivel", equalTo(true));

        given()
                .when()
                .patch("/livros/" + id + "/devolver")
                .then()
                .statusCode(409)
                .body(equalTo("Livro não está emprestado"));
    }

    @Test
    void cadastraBuscaFiltraERemoveLivro() {
        String isbn = "9780000000001";

        Long id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "O Código Limpo",
                          "autor": "Robert Martin",
                          "isbn": "9780000000001",
                          "anoPublicacao": 2008
                        }
                        """)
                .when()
                .post("/livros")
                .then()
                .statusCode(201)
                .body("titulo", equalTo("O Código Limpo"))
                .body("disponivel", equalTo(true))
                .extract()
                .jsonPath()
                .getLong("id");

        given()
                .queryParam("autor", "martin")
                .when()
                .get("/livros")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));

        given()
                .when()
                .get("/livros?autor=martin")
                .then()
                .statusCode(200)
                .body("isbn", org.hamcrest.Matchers.hasItem(isbn));

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "Outro Código",
                          "autor": "Outro Autor",
                          "isbn": "9780000000001",
                          "anoPublicacao": 2010
                        }
                        """)
                .when()
                .post("/livros")
                .then()
                .statusCode(409);

        given()
                .when()
                .get("/livros/" + id)
                .then()
                .statusCode(200);

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "O Código Limpo Atualizado",
                          "autor": "Robert C. Martin",
                          "isbn": "9780000000001",
                          "anoPublicacao": 2009
                        }
                        """)
                .when()
                .put("/livros/" + id)
                .then()
                .statusCode(200)
                .body("titulo", equalTo("O Código Limpo Atualizado"));

        given()
                .when()
                .delete("/livros/" + id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/livros/" + id)
                .then()
                .statusCode(404)
                .body(equalTo("Livro não encontrado"));
    }

    private Long criarLivro(String isbn, String autor) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "titulo": "Livro de teste",
                          "autor": "%s",
                          "isbn": "%s",
                          "anoPublicacao": 2020
                        }
                        """.formatted(autor, isbn))
                .when()
                .post("/livros")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");
    }
}
