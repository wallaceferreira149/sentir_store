# Plano de execução — Fatia 1: Fundação

**PRD:** `docs/PRD.md` v1.1
**Plano geral:** `docs/PLAN.md`
**Branch:** `feat/fat-1-fundacao`
**Prazo estimado:** 3 semanas

## Contexto

Esta fatia entrega a base sobre a qual seleção, pedido e financeiro serão construídos: repositório, banco, autenticação, loja, usuários, clientes, catálogos, categorias, peças sob demanda, link do catálogo com código de acesso, landing/leads e LGPD. Não entra seleção, pedido, pagamento nem financeiro — isso é a Fatia 2.

## Decisões de execução

- **Isolamento:** branch `feat/fat-1-fundacao` no próprio diretório, sem worktree. O projeto tem um único desenvolvedor e uma única linha de trabalho; um worktree separado adicionaria custo sem isolamento real.
- **Armazenamento de arquivos:** interface `ArmazenamentoArquivos` com implementação local em dev/test. A implementação R2 entra na fatia de deploy, atrás da mesma interface.
- **Seed de admin:** apenas no profile `dev`, via variáveis com defaults; produção exige `APP_ADMIN_EMAIL` e `APP_ADMIN_PASSWORD`.
- **Sem Lombok:** entidades com getters/setters explícitos, DTOs como `record`.
- **Dinheiro:** `BIGINT` em centavos no banco; `BigDecimal` na aplicação; nunca `double`.
- **IDs:** `UUID` gerado pela aplicação.
- **Erros:** `ProblemDetail` (RFC 9457) com `type`, `title`, `status`, `detail` e `errors`.
- **Testes:** H2 em modo PostgreSQL + Flyway; `MockMvc` para controllers; `@DataJpaTest` para repositórios.
- **Datas:** `Instant` em UTC; apresentação em `America/Sao_Paulo` no frontend.

## Interfaces globais

- `CurrentUser(UUID id, Papel papel, UUID lojaId)` — obtido do JWT; `lojaId` nulo para ADMIN.
- `ArmazenamentoArquivos` — `salvar(byte[] conteudo, String mime, String extensao)`, `urlAssinada(String chave, Duration ttl)`, `excluir(String chave)`.
- `TokenService` — emite e valida access token JWT; gera e valida refresh token opaco.
- `PaginaResponse<T>(List<T> itens, int pagina, int tamanho, long total)` — contrato de listagem.
- `RegraNegocioException(String codigo, String mensagem)` — mapeada para 409/422.
- `RecursoNaoEncontradoException(String recurso, Object id)` — mapeada para 404.

---

## Task 1: Build, perfis e schema inicial

**Objetivo:** o projeto compila, sobe com H2, aplica o Flyway e tem todas as tabelas da Fatia 1.

**Arquivos:**
- `api-store/pom.xml`
- `api-store/src/main/resources/application.yaml`
- `api-store/src/main/resources/application-dev.yaml`
- `api-store/src/main/resources/application-prod.yaml`
- `api-store/src/main/resources/db/migration/V1__schema_inicial.sql`
- `api-store/src/test/java/dev/arcanus/api_store/ApiStoreApplicationTests.java`

**Passos:**
1. Adicionar dependências: `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-flyway`, `flyway-database-postgresql`, `spring-boot-starter-actuator`, `org.bouncycastle:bcprov-jdk18on:1.81`, `spring-boot-starter-security-test` (teste).
2. Configurar `application.yaml`: nome, profile default `dev`, JPA `ddl-auto: validate`, `open-in-view: false`, Flyway habilitado, multipart 20 MB, `app.jwt.secret` com default de dev, TTLs, `app.armazenamento.tipo: local`.
3. Criar `application-dev.yaml` com H2 em memória (`MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE`) e console H2; `application-prod.yaml` com Postgres por variáveis.
4. Escrever `V1__schema_inicial.sql` com: `loja`, `usuario`, `refresh_token`, `cliente`, `endereco_cliente`, `fabricante`, `representante`, `catalogo`, `catalogo_arquivo`, `catalogo_link`, `cliente_sessao`, `categoria`, `peca`, `lead`, `auditoria`. Incluir FKs, únicos e índices do PRD.
5. Rodar o teste de contexto existente.

**Verificação:**
`cd api-store && mvn test`
Esperado: `BUILD SUCCESS`, 1 teste executado, Flyway com 1 migration aplicada.

**Commit:** `feat(api): configura perfis, dependências e schema inicial`

---

## Task 2: Entidades e repositórios

**Objetivo:** mapear o schema em JPA e provar que as restrições funcionam.

**Arquivos:**
- `api-store/src/main/java/dev/arcanus/api_store/comum/BaseEntity.java`
- `api-store/src/main/java/dev/arcanus/api_store/{loja,usuario,cliente,fabricante,catalogo,categoria,peca}/entities/*.java`
- `.../repositories/*.java`
- `api-store/src/test/java/dev/arcanus/api_store/repositorios/RepositoriosBaseTest.java`

**Passos:**
1. Criar `BaseEntity` com `id` UUID, `criadoEm`, `atualizadoEm` e callback `@PrePersist/@PreUpdate`.
2. Criar enums `Papel`, `CatalogoStatus`, `TipoArquivo`.
3. Mapear as entidades com `@ManyToOne(fetch = LAZY)` e `loja_id` obrigatório nas entidades de loja.
4. Criar repositórios `JpaRepository` com consultas por loja e por catálogo.
5. Testar: salvar loja + usuário + cliente + catálogo + peça; violar telefone único; violar código único por catálogo; garantir que `custo` aceita nulo e `comissao` é `BigDecimal`.

**Verificação:**
`cd api-store && mvn test -Dtest=RepositoriosBaseTest`
Esperado: todos os testes verdes, incluindo as duas violações de unicidade.

**Commit:** `feat(api): mapeia entidades e repositórios da fundação`

---

## Task 3: Autenticação e autorização

**Objetivo:** login ADMIN/LOJISTA com JWT, refresh rotativo, bloqueio por tentativas e RBAC.

**Arquivos:**
- `api-store/src/main/java/dev/arcanus/api_store/auth/**`
- `api-store/src/main/java/dev/arcanus/api_store/config/SecurityConfig.java`
- `api-store/src/main/java/dev/arcanus/api_store/comum/CurrentUser.java`
- `api-store/src/main/java/dev/arcanus/api_store/comum/GlobalExceptionHandler.java`
- `api-store/src/test/java/dev/arcanus/api_store/auth/AuthControllerTest.java`

**Passos:**
1. Escrever os testes de aceite: login 200 com tokens; senha errada 401; 5 falhas bloqueiam; refresh rotaciona e invalida o anterior; logout revoga; endpoint protegido sem token 401; LOJISTA em endpoint ADMIN 403.
2. Implementar `UsuarioRepository`, `RefreshTokenRepository`, `SenhaService` (Argon2id), `TokenService` (JWT HS256 via `NimbusJwtEncoder`), `AuthService` e `AuthController`.
3. Implementar `SecurityConfig` stateless, rotas públicas (`/api/v1/auth/**`, `/api/v1/publico/**`, `/actuator/health`, H2 no dev), filtro Bearer e `@EnableMethodSecurity`.
4. Implementar `GlobalExceptionHandler` com ProblemDetail.
5. Criar seed de admin no profile `dev` (`APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD`) e uma Loja padrão.
6. Rodar os testes e ajustar até verde.

**Verificação:**
`cd api-store && mvn test -Dtest=AuthControllerTest`
Esperado: 7 testes verdes, sem stack trace no log.

**Commit:** `feat(api): autenticação JWT com refresh, bloqueio e RBAC`

---

## Task 4: Clientes, endereços e código de acesso

**Objetivo:** CRUD de clientes com telefone único, endereços, consentimento LGPD e código de acesso pessoal.

**Arquivos:**
- `api-store/src/main/java/dev/arcanus/api_store/cliente/**`
- `api-store/src/test/java/dev/arcanus/api_store/cliente/ClienteControllerTest.java`
- `api-store/src/test/java/dev/arcanus/api_store/cliente/TelefoneTest.java`

**Passos:**
1. Testes de telefone: normaliza `(61) 99999-0000` para `+5561999990000`; rejeita fixo, curto e DDD inválido.
2. Testes de controller: criar 201; duplicado 409; sem consentimento 400; listar só a própria loja; endereço padrão único; código de acesso retornado na criação e nunca mais legível; reemitir invalida o anterior.
3. Implementar `ClienteService`, `EnderecoService`, `CodigoAcessoService` (8 caracteres, hash Argon2id), DTOs e controller.
4. Aplicar `@PreAuthorize` e escopo de loja em todas as consultas.

**Verificação:**
`cd api-store && mvn test -Dtest='ClienteControllerTest,TelefoneTest'`
Esperado: todos verdes; o teste de duplicidade confirma 409.

**Commit:** `feat(api): clientes, endereços e código de acesso`

---

## Task 5: Catálogos, categorias, peças e fabricantes

**Objetivo:** operar o catálogo da campanha e as peças sob demanda.

**Arquivos:**
- `api-store/src/main/java/dev/arcanus/api_store/{fabricante,catalogo,categoria,peca}/**`
- `api-store/src/main/java/dev/arcanus/api_store/arquivo/**`
- `api-store/src/test/java/dev/arcanus/api_store/catalogo/CatalogoControllerTest.java`
- `api-store/src/test/java/dev/arcanus/api_store/peca/PecaControllerTest.java`

**Passos:**
1. Testes de catálogo: criar 201 com comissão 15 e mínimo 12; comissão fora de 0–100 → 400; transições de status válidas; transição inválida → 409; validade fim antes do início → 400.
2. Testes de peça: criar com código/cor/tamanho/categoria; duplicata no mesmo catálogo → 409; mesmo código em outro catálogo → 201; custo nulo permitido; custo negativo → 400.
3. Implementar fabricantes, representantes, categorias (lista fixa + desativação), catálogos, peças e upload local de PDF/foto atrás de `ArmazenamentoArquivos`.
4. Gerar link do catálogo (token 256 bits, hash) na criação e permitir revogar/reemitir.

**Verificação:**
`cd api-store && mvn test -Dtest='CatalogoControllerTest,PecaControllerTest'`
Esperado: todos verdes.

**Commit:** `feat(api): catálogos, categorias, peças e arquivos`

---

## Task 6: Link público e sessão da cliente

**Objetivo:** a cliente abre o link do catálogo, identifica-se com telefone + código e vê o catálogo.

**Arquivos:**
- `api-store/src/main/java/dev/arcanus/api_store/publico/**`
- `api-store/src/test/java/dev/arcanus/api_store/publico/PublicoControllerTest.java`

**Passos:**
1. Testes: GET do link retorna catálogo sem PII; identificar com telefone + código cria cookie de sessão; código errado 401; 5 erros bloqueiam; sessão expirada 401; catálogo `FECHADO` não permite edição; token revogado 404.
2. Implementar `PublicoController`, `SessaoClienteService` (token opaco, hash, 30 dias, cookie httpOnly), rate limit em memória por telefone+IP.
3. Endpoint de logout da cliente.

**Verificação:**
`cd api-store && mvn test -Dtest=PublicoControllerTest`
Esperado: todos verdes; cookie presente no teste de identificação.

**Commit:** `feat(api): link público do catálogo e sessão da cliente`

---

## Task 7: Frontend — base, login e clientes

**Objetivo:** SPA com login, layout autenticado e lista/cadastro de clientes consumindo a API.

**Arquivos:**
- `web-store/package.json`, `vite.config.ts`, `src/main.tsx`, `src/router.tsx`
- `web-store/src/lib/api.ts`, `src/lib/auth.ts`
- `web-store/src/routes/**`
- `web-store/src/features/clientes/**`

**Passos:**
1. Instalar TanStack Router/Query, Zod, React Hook Form, resolver, Tailwind v4, shadcn (Base UI), lucide.
2. Configurar Tailwind e tema; criar `api.ts` com fetch tipado e tratamento de ProblemDetail.
3. Criar rotas: `/login`, `/_autenticado` (layout), `/_autenticado/dashboard`, `/_autenticado/clientes`, `/_autenticado/clientes/novo`.
4. Guarda de rota por token; refresh automático em 401; logout.
5. Formulário de cliente com Zod + RHF, máscara de telefone e exibição do código de acesso uma única vez.

**Verificação:**
`cd web-store && npm run build`
Esperado: build sem erro de TypeScript; `npm run lint` sem erros.

**Commit:** `feat(web): base da SPA, login e clientes`

---

## Task 8: Landing, leads e LGPD

**Objetivo:** página pública com captura de lead e política de privacidade, e lista de leads no admin.

**Arquivos:**
- `web-store/src/routes/index.tsx`, `web-store/src/routes/privacidade.tsx`
- `api-store/src/main/java/dev/arcanus/api_store/lead/**`
- testes de lead

**Passos:**
1. Testes: lead válido 201; sem consentimento 400; duplicado em 24h 409; rate limit por IP.
2. Implementar `LeadService` e endpoint público.
3. Criar landing mobile-first com formulário e link para a política.
4. Criar tela de leads no admin.

**Verificação:**
`cd api-store && mvn test -Dtest=LeadControllerTest` e `cd web-store && npm run build`
Esperado: testes verdes e build limpo.

**Commit:** `feat: landing, leads e política de privacidade`

---

## Critério de saída da Fatia 1

- `mvn test` verde no backend e `npm run build` verde no frontend.
- Um ADMIN consegue entrar, criar uma Loja, um Lojista, uma cliente, um catálogo com PDF e uma peça.
- Um LOJISTA consegue gerar o link do catálogo e o código da cliente.
- A cliente consegue abrir o link, identificar-se e ver o catálogo.
- Nenhum endpoint de loja retorna dados de outra loja.
