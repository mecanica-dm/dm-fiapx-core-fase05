# [001]: [Nomenclatura das consultas]

* **Status**: Aceito
* **Data**: 28/12/2026

## 1. Contexto e Problema

Para evitar diferenças nas nomenclaturas de consultas e seguirmos um padrão único de nomenclatura. Definimos um padrão
na nomeação das consultas que serão criadas neste projeto.

## 2. Decisão

O acordo ficou da seguinte maneira:

- `getDOMINIOById` para consultas de getById
- `getAllDOMINIO` para consultas de listagem

No repository, a busca que falha quando o registro não existe se chama `findByIdOrThrow`.

### Exemplo

- A consulta de listagem de vídeos: `getAllVideo`
- A consulta de usuário por id: `getUserById`
