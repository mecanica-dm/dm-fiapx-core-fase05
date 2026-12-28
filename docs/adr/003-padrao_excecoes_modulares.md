# [003]: [Padrão de Exceções Modulares]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Para manter as exceções organizadas e fáceis de localizar, evitando uma proliferação de arquivos e garantindo que as
mensagens de erro sejam centralizadas por módulo.

## 2. Decisão

Cada módulo tem uma classe centralizadora no pacote `exception`, chamada `[Dominio]Exceptions`, com classes estáticas
internas para cada erro. Elas estendem uma exceção base de `shared/exception`.

- Regra de negócio violada estende `DomainException`, que não conhece HTTP.
- O `GlobalExceptionHandler` traduz as exceções para `ProblemDetail` (RFC 9457).
- Diferente da fase 4, as mensagens ficam em português no código: não há i18n neste projeto.

### Exemplo

```java
public class UserExceptions {

    public static class EmailAlreadyInUse extends ConflictException {
        public EmailAlreadyInUse() {
            super("E-mail já cadastrado");
        }
    }
}
```
