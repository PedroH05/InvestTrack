# InvestTrack API

O **InvestTrack** foi criado para automatizar o controle de investimentos consumindo dados reais do mercado financeiro. A ideia é ter uma API que não apenas guarda os ativos, mas que gerencia compras, calcula a rentabilidade e monitora se **houve desvalorização ou valorização** através da atualização do valor das ações em tempo real.

---
## Stack Tecnológica & Dependências

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white) 
> **Versão utilizada:** Java 17

O projeto foi construído com as ferramentas do ecossistema  ![Spring](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
> **Versão framework:** Spring Boot 3.5.12
> 
* **Spring Data JPA:** Abstração de banco de dados e persistência.
* **PostgreSQL Driver:** Conexão robusta com o banco de dados relacional.
* **Spring Security:** Camada de proteção para os endpoints da API.
* **Lombok:** Redução de código boilerplate (Getters, Setters, Construtores automáticos).
* **SpringDoc OpenAPI (Swagger):** Documentação interativa e testes de endpoints via interface web.

---

## Integrações (Data Sources)
Para garantir que os dados de cotação sejam reais, o InvestTrack consome a API da Brapi.

> Como funciona a integração:

Ticker-based: A API utiliza o símbolo do ativo (ex: VALE3, PETR4) como chave de busca.

Real-time Update: Ao acionar o endpoint de update-price, o sistema faz uma requisição externa, captura o regularMarketPrice mais recente e atualiza o saldo da carteira.

Sincronização: Os nomes das empresas e setores são validados conforme a base de dados oficial da B3 via integração.

---

## O que a API faz (Recursos)

| Método | Endpoint | O que faz na prática? |
| :--- | :--- | :--- |
| **POST** | `/assets` | **Registrar Compra:** Adiciona um novo ativo (Ação/FII) à carteira. |
| **GET** | `/assets` | **Listar Tudo:** Retorna todos os investimentos cadastrados. |
| **GET** | `/assets/{id}` | **Detalhar:** Busca informações de um ativo específico pelo ID. |
| **GET** | `/assets/ticker/{ticker}` | **Buscar por Ticker:** Localiza um ativo pelo código (ex: `AAPL34`). |
| **PUT** | `/assets/{id}` | **Editar:** Atualiza todos os dados de um ativo já existente. |
| **PATCH** | `/assets/{id}/update-price` | **Preço Real-time:** Bate na API externa e atualiza a cotação atual. |
| **GET** | `/assets/summary` | **Resumo:** Calcula o lucro/prejuízo e o valor total da carteira. |
| **DELETE** | `/assets/{id}` | **Remover:** Exclui um ativo da base de dados. |

---

## Exemplo de Uso (JSON)

Para cadastrar um novo ativo via `POST`, envie os dados seguindo este padrão:

```json
{
  "ticker": "PETR4",
  "name": "Petrobras PN",
  "type": "STOCK",
  "sector": "Energy",
  "quantity": 50,
  "averagePrice": 32.50
}

```

## URLs de Acesso (Localhost)

Para testar localmente, utilize o endereço base: `http://localhost:8080`

### Ativos (Assets)
* **Listar tudo:** `GET` `http://localhost:8080/assets`
* **Buscar por ID:** `GET` `http://localhost:8080/assets/{id}`
* **Buscar por Ticker:** `GET` `http://localhost:8080/assets/ticker/{ticker}`
* **Criar Ativo:** `POST` `http://localhost:8080/assets`
* **Atualizar Ativo:** `PUT` `http://localhost:8080/assets/{id}`
* **Excluir Ativo:** `DELETE` `http://localhost:8080/assets/{id}`

### Inteligência e Mercado
* **Atualizar Preço Real-time:** `PATCH` `http://localhost:8080/assets/{id}/update-price`
* **Resumo da Carteira:** `GET` `http://localhost:8080/assets/summary`

---

## Estrutura do Banco de Dados (PostgreSQL)

A persistência é feita no **PostgreSQL** e gerenciada via **DBeaver**. A tabela principal segue a estrutura abaixo:

### Tabela: `tab_assets`

| Coluna | Tipo | Descrição |
| :--- | :--- | :--- |
| `id_assets` | `Serial/Long` | Chave primária (Auto-incremento) |
| `name` | `Varchar` | Nome da empresa (Ex: Vale S.A.) |
| `sector` | `Varchar` | Setor de atuação (Ex: Mineração) |
| `ticker` | `Varchar` | Código da ação na B3 (Ex: VALE3) |
| `type` | `Varchar` | Tipo do ativo (Ex: Ação Ordinária) |
| `current_price` | `Numeric` | Preço atualizado via API externa |
| `average_price` | `Numeric` | Preço médio pago pelo investidor |
| `quantity` | `Integer` | Quantidade total de cotas |

> **Nota:** Os campos `average_price` e `quantity` são fundamentais para o cálculo de rentabilidade no endpoint `/summary`.
