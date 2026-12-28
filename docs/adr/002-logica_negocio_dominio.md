# [002]: [Lógica de Negócio no Domínio (Rich Domain Model)]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Para garantir que as regras de negócio e validações essenciais estejam encapsuladas e próximas aos dados que manipulam,
evitando a anêmica camada de domínio e a duplicação de lógica. Seguimos os princípios de DDD.

## 2. Decisão

A lógica de negócio e as validações residem nas entidades de domínio, ou em Domain Services quando envolvem várias
entidades.

- Entidades têm métodos que representam comportamentos e regras de negócio.
- Services orquestram: chamam a entidade e o repository, sem conter a regra.
- O **id é informado pelo domínio**: a factory estática gera o `UUID.randomUUID()`. Não usamos `@GeneratedValue`.
- O construtor com dados é privado; o sem argumentos é `protected`, apenas para o JPA.

### Exemplo

```java
public static User create(String name, String email, String password) {
    return new User(
            UUID.randomUUID(),
            required(name, "Nome é obrigatório").trim(),
            normalizeEmail(required(email, "E-mail é obrigatório")),
            required(password, "Senha é obrigatória"));
}
```

## 3. Consequências

- O objeto é válido e identificado desde a criação, sem depender do banco.
- Como o id já vem preenchido, o Spring Data faz um `SELECT` antes do `INSERT` e devolve outra instância: use sempre o
  retorno do `save`.
