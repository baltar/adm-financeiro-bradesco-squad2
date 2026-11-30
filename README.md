# Saldo Mais — API

API REST do sistema de gestão financeira pessoal, construída com Java 17, Spring Boot 3.3.5, Spring Data JPA e MySQL/MariaDB.

## Requisitos

- Java 17+
- Maven 3.8+
- MySQL 8+ ou MariaDB compatível
- Banco `financas_lite` já criado com o schema do projeto

**Atenção:** não execute `database/financas_lite.sql` sobre um banco com dados existentes. Esse arquivo recria o banco. Para atualizar uma instalação existente, use somente as migrações incrementais em `database/migrations`.

## Configuração

Configure as variáveis de ambiente:

| Variável | Obrigatória | Descrição |
|---|---:|---|
| `DB_URL` | Sim em produção | JDBC URL do MySQL |
| `DB_USER` | Sim em produção | Usuário do banco |
| `DB_PASSWORD` | Sim em produção | Senha do banco |
| `JWT_SECRET` | Sim | Chave Base64 aleatória com pelo menos 32 bytes |
| `JWT_EXPIRATION_MS` | Não | Validade do token em milissegundos (padrão: 86400000) |
| `CORS_ALLOWED_ORIGINS` | Não | Origens separadas por vírgula (padrão: localhost:5173 e localhost:3000) |

Gere um segredo JWT no PowerShell:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Configure o resultado como `JWT_SECRET` no ambiente do backend. Não publique esse segredo no Git, no frontend ou em arquivos versionados.

Exemplo local (PowerShell):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/financas_lite?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Fortaleza"
$env:DB_USER="root"
$env:DB_PASSWORD=""
$env:JWT_SECRET="<segredo-base64-gerado>"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173,http://localhost:3000"
```

## Migração do banco

Antes de usar o campo de periodicidade e o grupo `BEM`, execute uma única vez:

```sql
SOURCE database/migrations/V2__recorrencia_e_grupo_bem.sql;
```

A migração adiciona a coluna `transacao.periodicidade_recorrencia` e inclui `BEM` no enum da coluna `categoria.grupo`. Não apaga registros.

## Executar

```powershell
mvn spring-boot:run
```

A API inicia em `http://localhost:8080`. Swagger: `http://localhost:8080/swagger-ui.html`.

## Autenticação

- Cadastro: `POST /api/usuarios` (público).
- Login: `POST /api/auth/login` (público). Retorna `token`, `tipo: Bearer` e `usuario`.
- Todas as demais rotas exigem `Authorization: Bearer <token>`.
- O token identifica o usuário. O backend rejeita `usuarioId` diferente do usuário autenticado.
- Rotas de busca, edição e exclusão por ID também verificam a propriedade do registro.
- JWT é stateless; não há sessão de servidor.

Exemplo de login:

```http
POST /api/auth/login
Content-Type: application/json

{"email":"usuario@exemplo.com","senha":"senha"}
```

Use o token retornado no cabeçalho das próximas chamadas:

```http
Authorization: Bearer eyJ...
```

## Recorrência

O campo `recorrente` indica se a transação é recorrente. `periodicidadeRecorrencia` aceita `SEMANAL`, `MENSAL` ou `ANUAL`. Para transações não recorrentes, o campo deve ser nulo.

## Segurança e dados

- Senhas são armazenadas com BCrypt.
- O segredo JWT é carregado exclusivamente do ambiente.
- Hibernate usa `ddl-auto=none`; o backend não altera o schema automaticamente.
- Os endpoints financeiros validam o usuário autenticado; IDs enviados no corpo ou query string não concedem acesso a contas de terceiros.
- O cadastro e o login são as únicas rotas de negócio públicas. Swagger permanece público por conveniência; restrinja-o em produção se não for necessário.

## Testes e qualidade

Execute:

```powershell
mvn test
```

A integração com banco real e os cenários de autorização entre dois usuários devem ser testados no ambiente configurado antes do deploy.
