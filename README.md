# Pizzaria PDV

Projeto de estudo de um ponto de venda para pizzaria. O sistema monta pizzas por sabor do cardápio ou por ingredientes, aceita meio a meio, registra pedidos de balcão, mesa e delivery, recebe pagamentos parciais com troco e controla o caixa. No Pix, mostra um QR code estático. Também permite abrir um link de WhatsApp para avisar o cliente e preencher o endereço pelo CEP, usando ViaCEP e BrasilAPI como reserva.

## Stack

- Java 21
- Spring Boot 4.2
- PostgreSQL 16 e Docker Compose
- Flyway para o banco
- JavaFX 21 para o aplicativo de frente de caixa
- JUnit 5 e Mockito

## Como rodar

Instale Java 21 e Docker. Na raiz do repositório:

```bash
docker compose up -d
./mvnw spring-boot:run
```

A API fica em `http://localhost:8081`. O PostgreSQL usa a porta 5433. Para abrir o back-end e o front juntos, use:

```bash
./iniciar.sh
```

O script também pode ser chamado por um alias do shell, por exemplo `alias pdv='./iniciar.sh'`.

A chave Pix é opcional para iniciar o sistema, mas necessária para gerar o QR. Copie `.env.example` para `.env` e preencha `PIX_CHAVE`. Também é possível informar `PIX_NOME` e `PIX_CIDADE`; os valores padrão são `Pizzaria PDV` e `Sao Paulo`. O script carrega essas variáveis do `.env` local. Para executar o front diretamente, exporte as variáveis no terminal antes de abri-lo:

```bash
export PIX_CHAVE='sua-chave-pix'
export PIX_NOME='Pizzaria PDV'
export PIX_CIDADE='Sao Paulo'
```

## Testes e compilação do front

Na raiz, rode os testes do back-end:

```bash
./mvnw test
```

Para compilar o front JavaFX:

```bash
cd front
./mvnw -q compile
```

## Endpoints principais

- Catálogo: `GET /tamanhos`, `/bordas`, `/ingredientes`, `/sabores` e `/precos`
- Cálculo de pizza do cardápio: `POST /pizzas/calcular`
- Cálculo de montagem por ingredientes: `POST /pizzas/calcular-montagem`
- Pedidos: `POST /pedidos`, `GET /pedidos`, `GET /pedidos/{id}` e `PATCH /pedidos/{id}/status`
- Pagamentos: `POST /pedidos/{id}/pagamentos` e `GET /pedidos/{id}/pagamentos`
- Caixa: `POST /caixa/abrir`, `GET /caixa/atual`, `POST /caixa/movimentacoes`, `POST /caixa/fechar` e `GET /caixa/{id}`

## Telas

Os nomes previstos para as capturas de tela são `docs/venda.png`, `docs/pedidos.png`, `docs/pix.png`, `docs/entrega.png` e `docs/caixa.png`.

## Limitações

- O Pix usa QR code estático e não tem confirmação automática. É preciso conferir o pagamento no banco e registrar o recebimento no PDV.
- O WhatsApp abre um link com a mensagem preparada; o envio é manual.
