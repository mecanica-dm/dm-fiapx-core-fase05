# FIAP X - Core

API core do sistema de processamento de vídeos (hackathon, fase 5).
Java 21, Spring Boot 3.4, PostgreSQL.

## Rodar localmente

```bash
docker compose up --build
```

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/api/swagger-ui.html

Pela IDE ou Maven, suba só as dependências e use o perfil `local`:

```bash
docker compose up -d db
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

## Autenticação

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/auth/register` | público |
| POST | `/api/auth/login` | público |
| GET | `/api/users/me` | Bearer token |

Senha com BCrypt; JWT HS256 (2h) validado pelo Spring Security (resource server).
O `sub` do token é o id do usuário, que identifica o dono de cada recurso.

## Estrutura

Pacotes por domínio (screaming architecture):

```
com.fiapx.core
├── auth/
│   ├── adapter/in/api/          controller e dto
│   └── app/                     serviços
├── user/
│   ├── adapter/in/api/          controller e dto
│   ├── adapter/out/repository/  Spring Data JPA
│   ├── app/                     serviços
│   ├── domain/model/            entidade JPA
│   └── domain/repository/       interface usada pelo serviço
└── shared/                      segurança, configuração, erros e model base
```

O serviço depende da interface do domínio (`UserDomainRepository`); o
`UserRepository` estende `JpaRepository` e essa interface, sem classe
intermediária nem mapeamento. Um método novo de consulta é declarado na
interface do domínio.

O `id` é gerado pelo domínio, na factory da entidade (`User.create`), sem
`@GeneratedValue`; as regras da entidade ficam nela.

Entidades estendem `shared/model/AuditableModel` (`createdAt` e `updatedAt`).
Data e hora são sempre `ZonedDateTime`, e as entidades não usam `@Column`
(o Spring converte `createdAt` em `created_at`).

Comparações com nulo usam `isNull`/`nonNull` de `java.util.Objects`, com import
estático, em vez de `== null` e `!= null`.

## Decisões

As decisões de arquitetura estão em [`docs/adr`](docs/adr).

## Testes

```bash
./mvnw verify   # precisa do Docker (Testcontainers)
```
