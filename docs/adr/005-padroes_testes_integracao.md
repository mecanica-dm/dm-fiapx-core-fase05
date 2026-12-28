# [005]: [Padrões de Testes de Integração]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Testes de integração podem se tornar lentos e instáveis sem um padrão para contexto do Spring, banco e autenticação.

## 2. Decisão

- **Base**: estender `support/IntegrationTest` (`@SpringBootTest`, `@AutoConfigureMockMvc`, `@ActiveProfiles("test")`).
- **Banco**: PostgreSQL via Testcontainers, um único container para a suíte.
- **Asserções**: `MockMvc` (na fase 4 era `RestAssuredMockMvc`).
- **Isolamento**: limpar os dados no `@BeforeEach`.
- **Massa de dados**: `@Sql` para cenários complexos.
- **Autenticação**: obter o token pelo fluxo real de cadastro e login.
