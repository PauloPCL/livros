# API de Livros

API REST de biblioteca construída com Quarkus e PostgreSQL.

## Executar

Requisitos: JDK 25, Docker e Docker Compose.

Em um terminal, suba o banco:

```bash
docker compose up -d postgres
```

Em outro terminal, inicie a aplicação:

```bash
./mvnw quarkus:dev
```

A API fica disponível em `http://localhost:8080`. A configuração de desenvolvimento usa o PostgreSQL do Compose (`bibliotecadb`, usuário e senha `postgres`); `DB_URL`, `DB_USER` e `DB_PASSWORD` podem sobrescrever esses valores.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/livros` | Cadastrar livro |
| `GET` | `/livros` | Listar livros; aceita `pagina` (padrão `0`), `tamanho` (padrão `10`) e `autor` |
| `GET` | `/livros/disponiveis` | Listar livros disponíveis |
| `GET` | `/livros/{id}` | Buscar livro |
| `PUT` | `/livros/{id}` | Atualizar livro |
| `PATCH` | `/livros/{id}/emprestar` | Emprestar livro |
| `PATCH` | `/livros/{id}/devolver` | Devolver livro |
| `DELETE` | `/livros/{id}` | Remover livro |

## Exemplos

Cadastrar um livro:

```bash
curl -i -X POST http://localhost:8080/livros \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"O Hobbit","autor":"J. R. R. Tolkien","isbn":"9780547928227","anoPublicacao":1937}'
```

Emprestar e devolver o livro (substitua `1` pelo `id` retornado no cadastro):

```bash
curl -i -X PATCH http://localhost:8080/livros/1/emprestar
curl -i -X PATCH http://localhost:8080/livros/1/devolver
```

`target/` contém apenas artefatos gerados e está excluído pelo `.gitignore`; não é necessário para entregar ou reconstruir o projeto.
