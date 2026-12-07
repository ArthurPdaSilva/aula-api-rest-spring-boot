# Aula: API REST com Spring Boot

Projeto de apoio à aula **"Desenvolvimento de API REST com Spring Boot: arquitetura em camadas (model, repository, service e controller) e mapeamento objeto-relacional"**.

Exemplo: catálogo do acervo da biblioteca do campus (cadastrar e listar livros).

## Camadas

| Camada | Classe | Responsabilidade |
|---|---|---|
| Model | `model/Livro` | Entidade mapeada para a tabela `livros` (JPA/Hibernate) |
| Repository | `repository/LivroRepository` | Acesso a dados com Spring Data JPA |
| Service | `service/LivroService` | Regra de negócio: ISBN não pode repetir |
| Controller | `controller/LivroController` | Endpoints HTTP em `/livros` |

Fluxo: Cliente → Controller → Service → Repository → Banco (PostgreSQL).
As dependências entre as camadas são injetadas pelo construtor.

## Como rodar

Requisitos: Java 21, Maven e Docker.

```bash
docker compose up -d      # sobe o PostgreSQL e o pgAdmin
mvn spring-boot:run       # sobe a API
```

- API: http://localhost:8080/livros
- pgAdmin: http://localhost:5050 (servidor "Biblioteca (aula)" já cadastrado; senha do banco: `biblioteca`)
- Requisições de exemplo: `requisicoes.http`

A tabela é recriada a cada execução (`ddl-auto=create-drop`) e o `data.sql` carrega 2 livros.
O SQL gerado pelo Hibernate aparece no console (`spring.jpa.show-sql=true`).

Para parar: `docker compose down` (use `-v` para apagar também os dados).

## Testes

```bash
mvn test
```

Os testes usam H2 em memória, então rodam sem o Docker.
O código das camadas é o mesmo nos dois bancos: só muda a configuração.

## Endpoints

| Método | URI | Resposta |
|---|---|---|
| GET | `/livros` | 200 com a lista de livros |
| POST | `/livros` | 201 com o livro criado e header `Location` |
| POST | `/livros` (ISBN repetido) | 400 com `{"erro": "..."}` |
