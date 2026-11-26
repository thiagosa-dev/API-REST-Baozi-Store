# Baozi Store API

API REST para controle de clientes, produtos e pedidos da Baozi Store, desenvolvida com Java 17, Spring Boot 3, Spring Data JPA e banco H2.

## Executando

```bash
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8081`.
Console do H2: `http://localhost:8081/h2-console` (JDBC URL `jdbc:h2:file:./data/baozidb`, usuário `sa`, senha vazia).

## Estrutura

```
src/main/java/com/baozistore
├── BaoziStoreApplication.java
├── model         Cliente, Produto, Pedido
├── repository    ClienteRepository, ProdutoRepository, PedidoRepository
├── controller    ClienteController, ProdutoController, PedidoController
├── dto           PedidoRequest, PedidoResponse
└── exception     tratamento de erros da API
```

## Endpoints

Para cada recurso (`/clientes`, `/produtos`, `/pedidos`):

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| POST | `/{recurso}` | Criar | 201 |
| GET | `/{recurso}` | Listar todos | 200 |
| GET | `/{recurso}/{id}` | Consultar por ID | 200 / 404 |
| PUT | `/{recurso}/{id}` | Atualizar | 200 / 404 |
| DELETE | `/{recurso}/{id}` | Apagar | 204 / 404 |

## Exemplos de requisição

Cliente (`clienteDesde` é opcional e assume a data atual):

```json
{ "nome": "Maria Silva", "clienteDesde": "2026-11-01" }
```

Produto:

```json
{ "nome": "Baozi de carne", "preco": 8.50, "estoque": true }
```

Pedido:

```json
{ "clienteId": 1, "produtoId": 1, "quantidade": 3 }
```

Resposta do pedido:

```json
{
  "id": 1,
  "clienteId": 1,
  "clienteNome": "Maria Silva",
  "produtoId": 1,
  "produtoNome": "Baozi de carne",
  "quantidade": 3,
  "total": 25.50
}
```

## Regras e códigos de erro

- Dados inválidos (nome vazio, preço menor ou igual a zero, quantidade menor que 1): 400
- Cliente, produto ou pedido inexistente: 404
- Pedido de produto sem estoque: 409
- Exclusão de cliente ou produto que possui pedidos: 409

## Postman

A coleção em `postman/BaoziStore.postman_collection.json` contém todas as requisições. A variável `baseUrl` aponta para `http://localhost:8081`.
