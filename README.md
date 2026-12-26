# Aula: API REST com Spring Boot

Projeto de apoio à aula **"Desenvolvimento de API REST com Spring Boot: arquitetura em camadas (model, repository, service e controller) e mapeamento objeto-relacional"**.

Exemplo: uma **vidraçaria** (glass shop) que controla o **estoque** de vidros (`Product`) e gera **orçamentos** (`Quote`) de peças sob medida.
O código está todo em inglês; os comentários estão em português.

## Domínio

- **Product** (estoque): `name`, `pricePerSquareMeter` e `stockSquareMeters`.
- **Quote** (orçamento): `customer`, `product`, `width`, `height` (em metros), `totalPrice` e `issueDate`.
- Relacionamento: muitos orçamentos para um produto (`@ManyToOne`, chave estrangeira `product_id`).

Regras de negócio no `QuoteService`, usadas no create e no update:

1. área = largura × altura;
2. não orça se a área for maior que o estoque do produto;
3. valor total = área × preço do m².

## Estrutura

| Pacote | Classes | Responsabilidade |
|---|---|---|
| `model` | `Product`, `Quote` | Entidades mapeadas para as tabelas `products` e `quotes` (JPA/Hibernate) |
| `repository` | `ProductRepository`, `QuoteRepository` | Acesso a dados com Spring Data JPA (sem implementação escrita: o Spring gera) |
| `service` | `ProductService`, `QuoteService` | Regras de negócio |
| `controller` | `ProductController`, `QuoteController` | Endpoints HTTP |
| `dto` | `QuoteRequest` | Dados enviados pelo cliente para criar/alterar um orçamento |
| `exception` | `GlobalExceptionHandler`, `ResourceNotFoundException`, `BusinessRuleException` | Converte as exceções do service em respostas 404 e 400 |

Fluxo: Cliente → Controller → Service → Repository → Banco (PostgreSQL).
As dependências entre as camadas são injetadas pelo construtor.

## Como rodar

Requisitos: Java 21, Maven e Docker.

```bash
docker compose up -d      # sobe o PostgreSQL e o pgAdmin
mvn spring-boot:run       # sobe a API
```

- API: http://localhost:8080
- pgAdmin: http://localhost:5050 (servidor "Glass Shop (aula)" já cadastrado; senha do banco: `glass_shop`)
- Requisições da aula: coleção do [Bruno](https://www.usebruno.com/) na pasta `bruno/` (abrir a pasta no Bruno e escolher o ambiente `local`)

As tabelas são recriadas a cada execução (`ddl-auto=create-drop`) e o `data.sql` carrega 3 produtos no estoque.
O SQL gerado pelo Hibernate aparece no console (`spring.jpa.show-sql=true`).

Para parar: `docker compose down` (use `-v` para apagar também os dados).

## Testes

```bash
mvn test
```

Os testes usam H2 em memória, então rodam sem o Docker.
O código das camadas é o mesmo nos dois bancos: só muda a configuração.

## Endpoints

CRUD completo de orçamentos:

| Operação | Método | URI | Resposta |
|---|---|---|---|
| Create | POST | `/quotes` | 201 com o orçamento calculado e header `Location` |
| Read (lista) | GET | `/quotes?customer=` | 200 (filtro opcional por cliente) |
| Read (um) | GET | `/quotes/{id}` | 200, ou 404 se não existir |
| Update | PUT | `/quotes/{id}` | 200 com o valor recalculado, ou 404 |
| Delete | DELETE | `/quotes/{id}` | 204, ou 404 |

Estoque:

| Método | URI | Resposta |
|---|---|---|
| GET | `/products` | 200 com o estoque |

Erros: estoque insuficiente → 400; produto ou orçamento inexistente → 404, os dois com `{"error": "..."}`.
Campo vazio, nulo ou medida que não seja positiva → 400, pela validação do `QuoteRequest` (Bean Validation).
