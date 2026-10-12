# Finanças Lite — API (Java + Spring Boot)

Sistema de Gestão Financeira Pessoal (Squad 2 — TakeOff). API REST em Spring Boot sobre o banco `financas_lite`
(6 tabelas + 3 views, MySQL/MariaDB).

## Como rodar no IntelliJ

1. **Banco**: ligue o MySQL/MariaDB (XAMPP) e rode o script `database/financas_lite.sql` no DBeaver
   (use **Alt+X** para executar o script inteiro).
2. **Abrir o projeto**: `File > Open` e escolha a pasta `financas-lite` (onde está o `pom.xml`).
   Aguarde o IntelliJ importar o Maven. JDK 17 ou superior.
3. **Senha do banco**: em `src/main/resources/application.properties` o padrão é usuário `root` e senha vazia (XAMPP).
   Se for diferente, defina as variáveis de ambiente `DB_USER` / `DB_PASSWORD`
   (`Run > Edit Configurations > Environment variables`). Para o banco na nuvem, defina também `DB_URL`
   (ex.: `jdbc:mysql://HOST:3306/financas_lite`).
4. **Rodar**: abra `FinancasLiteApplication` e clique em Run. A API sobe em `http://localhost:8080`.
5. **Testar**: Swagger em `http://localhost:8080/swagger-ui.html` ou o arquivo `api-tests.http` (cliente HTTP do IntelliJ).

## Estrutura

```
src/main/java/com/financaslite/
  config/       CORS e BCrypt
  model/        entidades JPA (1 por tabela) + enums
  repository/   Spring Data JPA
  service/      regras de negócio (RelatorioService lê as 3 views via JdbcTemplate)
  controller/   endpoints REST
  dto/          requests (com validação) e responses
  exception/    tratamento centralizado de erros (GlobalExceptionHandler)
database/       script SQL do banco
```

## Endpoints

| Método | Endpoint | O que faz |
|---|---|---|
| POST | /api/usuarios | cria usuário (senha vira hash BCrypt) |
| GET | /api/usuarios/{id} | busca usuário |
| POST | /api/auth/login | confere e-mail/senha (ainda sem token JWT) |
| GET / POST | /api/categorias | lista / cria categoria |
| GET | /api/transacoes?usuarioId=&categoriaId=&dataInicio=&dataFim= | lista com filtros opcionais |
| GET / PUT / DELETE | /api/transacoes/{id} | busca / edita / exclui |
| POST | /api/transacoes | lança transação |
| GET | /api/orcamentos?usuarioId=&ano=&mes= | lista orçamentos |
| GET | /api/orcamentos/utilizacao?usuarioId=&ano=&mes= | gasto x limite (view `vw_orcamento_utilizado`) |
| POST / GET / PUT / DELETE | /api/orcamentos[/{id}] | CRUD de orçamento |
| GET | /api/metas?usuarioId= | lista metas |
| POST / GET / PUT / DELETE | /api/metas[/{id}] | CRUD de meta (PUT também registra progresso) |
| GET | /api/alertas?usuarioId=&lido= | lista alertas |
| POST | /api/alertas | cria alerta manual |
| PUT | /api/alertas/{id}/lido | marca como lido |
| GET | /api/relatorios/mensal?usuarioId=&ano=&mes= | view `vw_relatorio_mensal` |
| GET | /api/saude-financeira?usuarioId=&ano=&mes= | view `vw_saude_financeira` |

## Regras e tratamento de erros

- Valor da transação deve ser > 0 (o banco não tem CHECK; a validação é feita na API).
- Orçamento só para categorias de DESPESA; um por (usuário, categoria, ano, mês).
- Alerta automático (regra fixa, sem IA): ao lançar uma despesa, se o orçamento da categoria chegar a 80% ou passar de 100%,
  cria um alerta `ORCAMENTO` (uma vez por limiar).
- Erros viram JSON padronizado: 400 (validação/formato), 401 (login), 404 (não encontrado), 409 (duplicado/em uso), 500 (inesperado).
- `taxaPoupanca` vem `null` em mês sem receita (faixa `SEM_RECEITA`).

## O que ainda NÃO existe

- Autenticação por token (JWT) — o login só confere a senha.
- Integração com IA (classificação de transações, texto dos alertas, recomendações) — o schema atual não tem campos para isso.
- Testes automatizados.
