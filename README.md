# Finanças Lite — API (Java + Spring Boot)

Sistema de Gestão Financeira Pessoal (Squad 2 — TakeOff). API REST em Spring Boot sobre o banco `financas_lite`
(8 tabelas + 4 views, MySQL/MariaDB).

## Como rodar no IntelliJ

1. **Banco**: ligue o MySQL/MariaDB (XAMPP) e rode o script `database/financas_lite.sql` no DBeaver
   (use **Alt+X** para executar o script inteiro). O script **apaga e recria** o banco `financas_lite`.
2. **Abrir o projeto**: `File > Open` e escolha a pasta do projeto (onde está o `pom.xml`).
   Aguarde o IntelliJ importar o Maven. JDK 17 ou superior.
3. **Senha do banco**: em `src/main/resources/application.properties` o padrão é usuário `root` e senha vazia (XAMPP).
   Se for diferente, defina as variáveis de ambiente `DB_USER` / `DB_PASSWORD`
   (`Run > Edit Configurations > Environment variables`). Para o banco na nuvem, defina também `DB_URL`
   (ex.: `jdbc:mysql://HOST:3306/financas_lite`).
4. **Rodar**: abra `FinancasLiteApplication` e clique em Run. A API sobe em `http://localhost:8080`.
5. **Testar**: Postman, Swagger em `http://localhost:8080/swagger-ui.html` (abrir no navegador)
   ou o arquivo `api-tests.http` (cliente HTTP do IntelliJ).

> O Hibernate não cria nem altera tabelas (`ddl-auto=none`): sempre que o `financas_lite.sql` mudar,
> todos precisam rodar o script de novo.

## Estrutura

```
src/main/java/com/financaslite/
  config/       CORS e BCrypt
  model/        entidades JPA (1 por tabela) + enums
  repository/   Spring Data JPA
  service/      regras de negócio (RelatorioService lê as views via JdbcTemplate)
  controller/   endpoints REST
  dto/          requests (com validação) e responses
  exception/    tratamento centralizado de erros (GlobalExceptionHandler)
database/       script SQL do banco
```

## Banco de dados

| Tabela | Para que serve |
|---|---|
| `usuario` | usuários (senha guardada com BCrypt) |
| `categoria` | categorias de receita e despesa, com `grupo` (NECESSIDADE, DESEJO, INVESTIMENTO) |
| `estabelecimento_categoria` | palavra-chave de estabelecimento → categoria sugerida |
| `transacao` | receitas e despesas (tipo, estabelecimento, recorrência, exclusão lógica) |
| `orcamento` | limite mensal por categoria |
| `meta_financeira` | metas com valor objetivo, valor acumulado e prazo |
| `alerta` | alertas do usuário (`referencia` evita alertas repetidos) |
| `relatorio_mensal` | histórico de relatórios (tabela criada, **ainda sem código**) |

Views (somente leitura, calculadas na hora, ignoram transações excluídas):
`vw_relatorio_mensal`, `vw_orcamento_utilizado`, `vw_saude_financeira` e `vw_gasto_categoria_mes`
(esta última ainda não é usada pela API).

O script traz 14 categorias padrão: Salário, Freelance, Moradia, Alimentação, Transporte, Lazer, Saúde, Educação,
Compras, Investimentos, Assinaturas, Impostos, Contas e Serviços e Outros. Traz também palavras-chave de exemplo
(McDonald's, Shell, Netflix, farmácia etc.) e dados de teste do usuário 1 (Ana).

## Endpoints

### Usuários

| Método | Endpoint | O que faz |
|---|---|---|
| POST | /api/usuarios | cria usuário (senha vira hash BCrypt) |
| GET | /api/usuarios/{id} | busca usuário |
| POST | /api/auth/login | confere e-mail/senha (ainda sem token JWT) |

### Categorias

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/categorias | lista categorias |
| GET | /api/categorias/sugestao?estabelecimento= | sugere a categoria pelo estabelecimento (204 se não houver) |
| POST | /api/categorias | cria categoria (`nome`, `tipo`, `grupo` opcional) |

### Transações

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/transacoes?usuarioId=&categoriaId=&tipo=&estabelecimento=&recorrente=&dataInicio=&dataFim= | lista com filtros opcionais (só `usuarioId` é obrigatório) |
| GET | /api/transacoes/{id} | busca uma transação |
| POST | /api/transacoes | lança transação |
| POST | /api/transacoes/importacao | importa um lote de até 500 transações (integração bancária simulada) |
| PUT | /api/transacoes/{id} | edita |
| DELETE | /api/transacoes/{id} | exclui (exclusão lógica) |

Corpo de `POST` e `PUT` de transação:

```json
{
  "usuarioId": 1,
  "categoriaId": 4,
  "tipo": "DESPESA",
  "valor": 20.00,
  "descricao": "Lanche",
  "dataTransacao": "2026-10-15",
  "estabelecimento": "McDonald's",
  "recorrente": false
}
```

Obrigatórios: `usuarioId`, `tipo`, `valor`, `descricao`, `dataTransacao`.
Opcionais: `categoriaId`, `estabelecimento`, `recorrente`.

### Orçamentos

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/orcamentos?usuarioId=&ano=&mes= | lista os limites |
| GET | /api/orcamentos/utilizacao?usuarioId=&ano=&mes= | gasto x limite, `saldoRestante` e `status` (view `vw_orcamento_utilizado`) |
| GET | /api/orcamentos/{id} | busca um orçamento |
| POST | /api/orcamentos | cria limite |
| PUT | /api/orcamentos/{id} | edita |
| DELETE | /api/orcamentos/{id} | apaga |

### Metas

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/metas?usuarioId= | lista metas |
| GET | /api/metas/{id} | busca uma meta |
| POST | /api/metas | cria meta |
| PUT | /api/metas/{id} | edita (também registra progresso, com o corpo completo) |
| DELETE | /api/metas/{id} | apaga |

### Alertas

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/alertas?usuarioId=&lido= | lista alertas (mais novos primeiro) |
| POST | /api/alertas | cria alerta manual (`tipo`: ORCAMENTO, GASTO ou ECONOMIA) |
| PUT | /api/alertas/{id}/lido | marca como lido |

### Relatórios

| Método | Endpoint | O que faz |
|---|---|---|
| GET | /api/relatorios/mensal?usuarioId=&ano=&mes= | view `vw_relatorio_mensal` |
| GET | /api/saude-financeira?usuarioId=&ano=&mes= | view `vw_saude_financeira` |

## Regras e tratamento de erros

**Transações**
- O `tipo` (RECEITA ou DESPESA) é obrigatório e fica na própria transação. O `valor` deve ser > 0
  (o banco não tem CHECK; a validação é feita na API).
- Toda despesa precisa de categoria: ou o `categoriaId` é informado, ou o sistema sugere uma pelo `estabelecimento`.
  Sem nenhuma das duas, a API responde 400. Receita pode ficar sem categoria.
- O `tipo` da transação deve combinar com o da categoria (400 caso contrário).
- **Sugestão de categoria:** ignora maiúsculas e acentos, e vale a palavra-chave mais longa contida no nome.
  As palavras ficam na tabela `estabelecimento_categoria` (sem acento).
- **Exclusão lógica:** o `DELETE` grava `excluida_em`. A transação some das listagens, do `GET /{id}` (404) e das views,
  mas continua no banco, preservando o histórico.
- **Importação:** processa o lote inteiro em uma transação (tudo ou nada).

**Orçamentos**
- Só para categorias de DESPESA; um por (usuário, categoria, ano, mês).
- `saldoRestante` = limite − gasto (negativo quando estourou).
- Faixas de `status`, comparando valores reais: até 70% = `NORMAL`; acima de 70% e abaixo de 90% = `ATENCAO`;
  de 90% até 100% = `RISCO`; acima de 100% = `ESTOURADO`.

**Alertas automáticos** (regra fixa, sem IA)
- Ao criar ou editar uma despesa com categoria, o sistema confere o orçamento da categoria no mês.
  Ao entrar em `ATENCAO`, `RISCO` ou `ESTOURADO`, cria um alerta `ORCAMENTO` com o percentual e o valor restante
  ou excedido.
- Cada faixa gera um único alerta por orçamento (campo `referencia`, ex.: `ORCAMENTO:1:RISCO`).
- Os alertas só nascem pela API: dados inseridos direto no SQL não disparam alertas, e apagar uma transação
  não reavalia o orçamento.

**Erros:** viram JSON padronizado: 400 (validação, formato ou regra de negócio), 401 (login), 404 (não encontrado),
409 (duplicado/em uso), 500 (inesperado). O campo `campos` indica qual campo falhou.

`taxaPoupanca` vem `null` em mês sem receita (faixa `SEM_RECEITA`).

## Mudanças que quebram versões anteriores

- `POST` e `PUT` de `/api/transacoes` agora exigem o campo `tipo`.
- As respostas de transação, categoria e utilização de orçamento têm campos novos, e `categoriaId` e
  `categoriaNome` podem vir vazios em receitas.
- O banco precisa ser recriado com o `database/financas_lite.sql` novo.

## O que ainda NÃO existe

- Autenticação por token (JWT) e checagem de dono dos dados — o login só confere a senha.
- Paginação nas listagens e testes automatizados.
- Integração bancária real (a importação atual é um lote enviado por JSON).
- Relatório de distribuição de gastos (valor e percentual por categoria, ranking), comparativo mês a mês,
  economia acumulada, comprometimento da renda e gastos por estabelecimento.
- Histórico de relatórios mensais (a tabela `relatorio_mensal` existe, mas nenhum código a usa).
- Metas: valor necessário por mês e tempo estimado de conclusão.
- Mapeamento salarial (receitas recorrentes e variáveis, regra 50/30/20) e recomendação de investimentos.
- Score de saúde financeira de 0 a 100 (hoje a saúde financeira usa só a taxa de poupança) e insights
  (aumento incomum de gastos, queda de renda, reserva insuficiente).
- Integração com IA (classificação de transações, texto dos alertas, recomendações).
