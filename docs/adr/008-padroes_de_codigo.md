# [008]: [Padrões de código]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Para o código ficar uniforme entre os domínios.

## 2. Decisão

- **Sem Lombok**: construtores e getters escritos à mão; `record` para DTOs.
- **Nulos**: `isNull` / `nonNull` de `java.util.Objects`, com `import static`, em vez de `== null` / `!= null`.
- **Data e hora**: `ZonedDateTime` (`TIMESTAMPTZ` no banco). Exceção: APIs de terceiros que exigem outro tipo, como o
  `Instant` das datas do JWT.
- **Entidades**: sem `@Column`; vale a convenção do Spring (`createdAt` -> `created_at`).
- **Auditoria**: entidades estendem `shared/model/AuditableModel` (`createdAt`, `updatedAt`). Diferente da fase 4, os
  timestamps vêm de `@CreationTimestamp` e `@UpdateTimestamp`, e não há soft delete.
- **Banco**: toda mudança de esquema é uma migration Flyway; o Hibernate apenas valida.
