# Aula: API REST com Spring Boot

Projeto de apoio à aula **"Desenvolvimento de API REST com Spring Boot: arquitetura em camadas (model, repository, service e controller) e mapeamento objeto-relacional"**.

Exemplo: uma **vidraçaria** que controla o **estoque** de vidros e gera **orçamentos** de peças sob medida.

## Domínio

- **Produto** (estoque): nome, preço do m² e quantidade em estoque (m²).
- **Orçamento**: cliente, produto, largura e altura da peça (m), valor total e data.
- Relacionamento: muitos orçamentos para um produto (`@ManyToOne`, chave estrangeira `produto_id`).

Regras de negócio (no `OrcamentoService`):

Usadas no create e no update:

1. área = largura × altura;
2. não orça se a área for maior que o estoque do produto;
3. valor total = área × preço do m².

## Camadas

| Camada | Classes | Responsabilidade |
|---|---|---|
| Model | `Produto`, `Orcamento` | Entidades mapeadas para as tabelas `produtos` e `orcamentos` (JPA/Hibernate) |
| Repository | `ProdutoRepository`, `OrcamentoRepository` | Acesso a dados com Spring Data JPA |
| Service | `ProdutoService`, `OrcamentoService` | Regras de negócio |
| Controller | `ProdutoController`, `OrcamentoController` | Endpoints HTTP |

Fluxo: Cliente → Controller → Service → Repository → Banco (PostgreSQL).
As dependências entre as camadas são injetadas pelo construtor.
`TratadorDeErros` converte as exceções do service em respostas HTTP (400 e 404).

## Como rodar

Requisitos: Java 21, Maven e Docker.

```bash
docker compose up -d      # sobe o PostgreSQL e o pgAdmin
mvn spring-boot:run       # sobe a API
```

- API: http://localhost:8080
- pgAdmin: http://localhost:5050 (servidor "Vidraçaria (aula)" já cadastrado; senha do banco: `vidracaria`)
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
| Create | POST | `/orcamentos` | 201 com o orçamento calculado e header `Location` |
| Read (lista) | GET | `/orcamentos?cliente=` | 200 (filtro opcional por cliente) |
| Read (um) | GET | `/orcamentos/{id}` | 200, ou 404 se não existir |
| Update | PUT | `/orcamentos/{id}` | 200 com o valor recalculado, ou 404 |
| Delete | DELETE | `/orcamentos/{id}` | 204, ou 404 |

Estoque:

| Método | URI | Resposta |
|---|---|---|
| GET | `/produtos` | 200 com o estoque |

Erros de regra de negócio (estoque insuficiente) retornam 400; produto ou orçamento inexistente retorna 404, sempre com `{"erro": "..."}`.
