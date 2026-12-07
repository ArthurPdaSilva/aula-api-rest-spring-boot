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

Fluxo: Cliente → Controller → Service → Repository → Banco (H2).
As dependências entre as camadas são injetadas pelo construtor.

## Como rodar

Requisitos: Java 21 e Maven.

```bash
mvn spring-boot:run
```

- API: http://localhost:8080/livros
- Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:biblioteca`, usuário `sa`, sem senha)
- Requisições de exemplo: `requisicoes.http`

O SQL gerado pelo Hibernate aparece no console (`spring.jpa.show-sql=true`).

## Testes

```bash
mvn test
```

## Endpoints

| Método | URI | Resposta |
|---|---|---|
| GET | `/livros` | 200 com a lista de livros |
| POST | `/livros` | 201 com o livro criado e header `Location` |
| POST | `/livros` (ISBN repetido) | 400 com `{"erro": "..."}` |
