# [006]: [Nomenclatura e Documentação de Testes]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Testes com nomes genéricos dificultam a identificação de falhas e não servem como documentação viva do sistema.

## 2. Decisão

- **Nome do método**: `should[ExpectedBehavior]When[Scenario]` (ex.: `shouldReturn401WhenNotAuthenticated`).
- **`@DisplayName`**: em todos os testes, em português, descrevendo o que é validado.

### Exemplo

```java
@Test
@DisplayName("Deve retornar 401 ao buscar o próprio perfil sem autenticação")
void shouldReturn401WhenNotAuthenticated() throws Exception {
    mvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
}
```
