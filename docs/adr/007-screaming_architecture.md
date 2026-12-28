# [007]: [Screaming Architecture com camadas simples]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

A fase 4 adotou arquitetura limpa purista (ADR 011 da Workorder API), com core sem framework, use cases, mappers e
entidades duplicadas. Para este projeto queremos pacotes que revelem o domínio, com menos cerimônia.

## 2. Decisão

Um pacote por domínio, com a seguinte organização:

```
<dominio>/
├── adapter/in/api/          controller e dto
├── adapter/out/repository/  Spring Data JPA
├── app/                     services
├── domain/model/            entidade, que também é a entidade JPA
└── domain/repository/       interface [Dominio]DomainRepository
```

- O service injeta a interface do domínio, nunca o `JpaRepository`.
- `[Dominio]Repository extends JpaRepository<T, UUID>, [Dominio]DomainRepository`, sem implementação nem mapper.
- Buscas que falham quando não há registro ficam como `default` na interface do domínio (`findByIdOrThrow`).
- O domínio pode usar anotações JPA; os services podem usar os DTOs da API.
- O que é comum a todos fica em `shared/`.

## 3. Consequências

### Positivas

- Menos arquivos e mapeamentos por funcionalidade.
- O domínio do sistema aparece na estrutura de pacotes.

### Negativas / Custos

- O domínio fica acoplado ao JPA, e os services, aos DTOs da API.

## 4. Relação com Outras Decisões

Substitui, neste projeto, a ADR 011 da Workorder API (arquitetura limpa purista).
