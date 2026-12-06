# Pizzaria PDV

Projeto de um PDV para pizzaria, feito em Java com Spring Boot. A ideia era fazer o back-end de um sistema de caixa onde dá pra montar a pizza do jeito que o cliente quiser (meio a meio ou escolhendo os ingredientes). Ainda estou fazendo, o próximo passo é o front em JavaFX.

## O que usei

- Java 21
- Spring Boot 4.2
- PostgreSQL 16 (rodando no Docker)
- Flyway para as migrations
- JUnit 5 e Mockito nos testes

## Como rodar

Precisa de Java 21 e Docker.

```bash
docker compose up -d
./mvnw spring-boot:run
```

A API fica em `http://localhost:8081`. O banco usa a porta 5433 porque a 5432 já estava ocupada aqui.

Os testes:

```bash
./mvnw test
```

## O que já funciona

- Catálogo de tamanhos, bordas, ingredientes e sabores
- Cálculo de preço: pizza meio a meio cobra o sabor mais caro, e a montagem própria soma o preço base com os ingredientes extras. A borda entra nos dois casos
- Pedidos de balcão, mesa e entrega. O preço dos itens fica salvo no momento do pedido, então mudar o cardápio depois não mexe em pedido antigo
- Status do pedido com regras (ex.: só pedido de entrega pode "sair para entrega", e só dá pra cancelar antes de ficar pronto)
- Pagamento em dinheiro, Pix e cartão, com troco e pagamento dividido em mais de uma forma
- Caixa: abertura, sangria, suprimento e fechamento com a conferência do dinheiro

## Regras do caixa

- Só pode ter um caixa aberto por vez. Isso é garantido no banco, com um índice único parcial
- Só dá pra receber pagamento com o caixa aberto
- A sangria não pode ser maior que o dinheiro que tem no caixa
- No fechamento, o valor esperado em dinheiro é: valor inicial + dinheiro recebido + suprimentos - sangrias. A diferença é o valor contado menos o esperado (negativa quer dizer que faltou dinheiro)
- Pix e cartão aparecem no total do caixa, mas não entram na conferência da gaveta

## Rotas

Catálogo:
- `GET /tamanhos`, `/bordas`, `/ingredientes`, `/sabores`, `/precos`

Preço:
- `POST /pizzas/calcular`
- `POST /pizzas/calcular-montagem`

Pedidos:
- `POST /pedidos`
- `GET /pedidos/{id}`
- `GET /pedidos?status=PRONTO`
- `PATCH /pedidos/{id}/status`

Pagamentos:
- `POST /pedidos/{id}/pagamentos`
- `GET /pedidos/{id}/pagamentos`

Caixa:
- `POST /caixa/abrir`
- `GET /caixa/atual`
- `POST /caixa/movimentacoes`
- `POST /caixa/fechar`
- `GET /caixa/{id}`

## Exemplo

Criando um pedido com uma pizza grande meio a meio de Frango e Mussarela com borda de catupiry:

```bash
curl -X POST http://localhost:8081/pedidos \
  -H 'Content-Type: application/json' \
  -d '{"tipo": "BALCAO", "itens": [{"modo": "PRONTA", "tamanhoId": 3, "bordaId": 2, "saborIds": [4, 1], "quantidade": 1}]}'
```

## Próximos passos

- Front em JavaFX
- Cadastro de sabores, bordas e ingredientes pela API
