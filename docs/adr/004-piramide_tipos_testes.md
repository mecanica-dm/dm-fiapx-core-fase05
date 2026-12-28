# [004]: [Pirâmide e Tipos de Testes]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Para garantir a qualidade do software de forma eficiente, é necessário definir quais tipos de testes devem ser
priorizados e como estruturá-los.

## 2. Decisão

Adotamos a Pirâmide de Testes, focando em testes de unidade e integração.

- **Unidade** (sufixo `Test`): entidades de domínio e services sem IO. Sem contexto do Spring. JUnit 5 e Mockito.
- **Integração** (sufixo `IT`): fluxo API -> service -> banco, com `@SpringBootTest`.
- **Priorização**: a maior parte da cobertura vem de testes de unidade; integração cobre os fluxos principais e os erros
  críticos.

Cada classe de teste representa uma classe, no mesmo pacote dela, com o nome da classe e o sufixo
(`UserTest`, `UserServiceTest`, `TokenServiceTest`, `UserControllerIT`, `UserRepositoryIT`).
