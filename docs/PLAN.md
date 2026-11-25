# Plano de implementação — v1

## Objetivo

Substituir a planilha no fluxo de seleção, pedido de fábrica e controle financeiro de uma loja de roupas que intermedeia catálogos de fabricantes. O catálogo continua em PDF no WhatsApp; o sistema começa na escolha da cliente e termina no envio e no financeiro.

## Escopo

### Dentro

- Auth ADMIN/LOJISTA, Loja, usuários.
- Clientes (telefone único, múltiplos endereços, consentimento LGPD, histórico por categoria).
- Fabricantes, representantes e catálogos (validade, comissão, prazos, mínimo 12, PDF, categorias).
- Peças sob demanda (código único por catálogo, tamanho, cor, categoria, custo, foto opcional).
- Seleções por cliente/catálogo, link por catálogo, confirmação.
- Pedidos de Fábrica por fabricante (mínimo 12 confirmações, representante, Confirmação de Estoque, pedido parcial).
- Pedidos da Cliente por Pedido de Fábrica (pagamento consolidado, frete de entrada rateado, frete de saída).
- Recibos, lista de separação e exportação do Pedido de Fábrica (PDF/CSV, só agregado).
- Financeiro (ledger, GMV, receita, a receber, a repassar, perdas).
- Sobras (envio a mais/fora do pedido) e venda para outra cliente.
- Devolução excepcional (manual).
- Landing + leads.
- Deploy VPS + Docker + Postgres + R2 + backup.

### Fora

- Cadastro prévio do catálogo inteiro, OCR/parse de PDF.
- Estoque/almoxarifado.
- Gateway de pagamento (Pix manual).
- API dos Correios e do WhatsApp.
- Login da cliente e página “meus catálogos”.
- Resolução de tenant (mas `Loja` e `loja_id` desde já).
- BI avançado.

## Modelo de domínio

| Agregado | Campos-chave | Regras |
|---|---|---|
| **Loja** | nome, CNPJ, endereço, Pix | uma linha no v1; `loja_id` em tudo |
| **Usuario** | nome, email, senha, papel | ADMIN único; LOJISTA múltiplos |
| **Cliente** | nome, telefone único, código de acesso, consentimento, status | múltiplos endereços; histórico por categoria |
| **EnderecoCliente** | CEP, rua, número, complemento, bairro, cidade/UF | padrão + alternativos; Brasília no v1 |
| **Fabricante** | nome, contato | mínimo padrão 12 |
| **Representante** | nome, contato, fabricante | um por Pedido de Fábrica; sem login |
| **Catalogo** | fabricante, nome, validade, comissão, prazos, PDF, status | comissão e prazos por catálogo |
| **Categoria** | nome | lista fixa editável |
| **Peca** | catálogo, código, categoria, tamanho, cor, custo, foto | código único por catálogo; criada sob demanda |
| **Selecao** | cliente, catálogo, status, prazo | intenção; uma por cliente/catálogo |
| **LinkCatalogo** | catálogo, token | um ativo por catálogo; revogável |
| **SessaoCliente** | cliente, token, expira_em | 30 dias; revogável |
| **ItemSelecao** | peça, quantidade | quantidade livre |
| **PedidoFabrica** | fabricante, representante, status, frete de entrada | mínimo 12 confirmações; agregado por fabricante |
| **ItemPedidoFabrica** | peça, quantidade confirmada | pode ser parcial após estoque |
| **PedidoCliente** | cliente, pedido de fábrica, status, fretes | pagamento consolidado; um por cliente/pedido de fábrica |
| **ItemPedidoCliente** | peça, quantidade, preço, comissão, status | ocorrências por item |
| **Pagamento** | pedido da cliente, tipo (produto/frete), valor, data, comprovante | Pix manual |
| **LancamentoFinanceiro** | tipo, categoria, valor, data, vínculo | receita × repasse × despesa |
| **Ocorrencia** | item, tipo (falta/erro/defeito), resolução | falta = reembolso; defeito = reposição; erro = cliente fica |
| **Sobra** | peça, custo, status | envio a mais/fora do pedido; venda sem frete de entrada |
| **DevolucaoExcepcional** | pedido, motivo, reembolso, destino | caso a caso |
| **Lead** | nome, telefone, cidade, catálogo, consentimento | landing |

## Estados

- **Catálogo**: rascunho → aberto → em fechamento → fechado → cancelado.
- **Seleção**: rascunho → enviada → aguardando confirmação → confirmada → em pedido → paga → recebida → enviada → entregue; cancelada/expirada.
- **Pedido de Fábrica**: em formação → mínimo atingido → enviado ao representante → estoque confirmado → aguardando pagamentos → pronto para envio → enviado pela fábrica → em trânsito → recebido → conferido; cancelado.
- **Pedido da Cliente**: aguardando estoque → aguardando pagamento → pago → em separação → aguardando frete de saída → enviado → entregue; cancelado/reembolsado.
- **Sobra**: disponível → reservada → vendida → devolvida à fábrica.
- **Devolução Excepcional**: solicitada → aprovada → reembolsada → peça destinada.

## Fluxos

1. **Lançamento**: lojista cria o catálogo, sobe o PDF, define comissão, prazos e mínimo; gera o link do catálogo e o código de acesso da cliente; envia os dois no WhatsApp.
2. **Seleção**: cliente abre o link, vê o PDF e adiciona código/tamanho/cor/quantidade; o lojista lança o custo; o sistema calcula o Preço de Venda e mostra a estimativa.
3. **Confirmação**: lojista pede confirmação; cliente confirma no prazo do catálogo; lojista pode confirmar/pagar por ela.
4. **Pedido de Fábrica**: com 12 confirmações, o lojista envia o agregado ao representante; o representante confirma o estoque em até 48h; o lojista registra disponíveis/indisponíveis e o frete de entrada.
5. **Pagamento**: cliente é avisada e paga produto + frete de entrada em 48h; quem não paga sai do pedido; o mínimo é reavaliado.
6. **Envio da fábrica**: pedido pronto, fábrica envia para a loja; loja recebe e confere por status.
7. **Separação e envio**: loja gera a lista por cliente, cobra o frete de saída (mototáxi/retirada) e envia.
8. **Exceções**: falta = reembolso (custo + comissão + frete de entrada do item); defeito = reposição; tamanho/cor errado = cliente fica com a peça; devolução excepcional = caso a caso.
9. **Sobras**: peça a mais/fora do pedido entra na lista; venda para outra cliente sem frete de entrada.
10. **Financeiro**: ledger de recebimentos, repasses, fretes, despesas, reembolsos e perdas; métricas de GMV, receita, a receber, a repassar.

## Telas

### Admin/Lojista

- Login.
- Dashboard (métricas e caixa).
- Catálogos (lista, detalhe, novo, PDF, links).
- Clientes (lista, detalhe, novo, endereços, histórico, consentimento).
- Seleções (revisar custos, pedir confirmação).
- Pedidos de Fábrica (mínimo, representante, estoque, pagamentos, status).
- Pedidos das Clientes (pagamento, separação, frete de saída, ocorrências, reembolsos).
- Sobras.
- Financeiro (ledger, contas, métricas).
- Configurações (loja, usuários, fabricantes, representantes, categorias, prazos).

### Cliente

- Página de seleção por catálogo (token, PDF, adicionar peças, estimativa, confirmação).
- Landing pública + lead.
- “Meus catálogos” fica para o v2.

## Stack

- **Backend**: Spring Boot 4.2 / Java 25 / Maven; JPA; Flyway; Postgres (prod) e H2 (dev/test); Spring Security + JWT; ProblemDetail; organização por feature (`controllers`, `services`, `useCases`, `repositories`, `entities`, `dtos`, `mappers`, `specifications`); auditoria; R2/S3 para PDFs e fotos; PDF (OpenPDF/Thymeleaf) e CSV.
- **Frontend**: React 19 / Vite / TypeScript; TanStack Router; TanStack Query; Zod; React Hook Form; Tailwind v4; shadcn/Base UI; lucide; Recharts; página da cliente mobile-first.
- **Infra**: Docker Compose (API + Postgres + Nginx), VPS, R2, domínio, HTTPS, backup diário do Postgres para o R2.

## Entregas

1. **Fundação (semanas 1–3)**: auth ADMIN/LOJISTA, Loja, usuários, clientes (com código de acesso), fabricantes/representantes, catálogos, categorias, peças sob demanda, upload de PDF, link do catálogo e sessão da cliente, landing/leads, LGPD.
2. **Operação (semanas 3–6)**: seleções, confirmações, Pedido de Fábrica (12), representante/estoque, pagamentos, frete de entrada/saída, recibos, lista de separação, exportação do Pedido de Fábrica, status, ocorrências, sobras.
3. **Financeiro e acabamento (semanas 6–8)**: ledger, dashboard, fechamento de catálogo, devolução excepcional, deploy, backup, monitoramento, polimento.

O **MVP** é a soma das três fatias (8 semanas), com dashboard e fechamento incluídos. A **v1.1** é o primeiro mês de estabilização e ajustes de uso real.

## Riscos e pontos abertos

- **Volumes desconhecidos**: assumir cenário pequeno (4 catálogos/mês, 150 peças/catálogo, 40 clientes/catálogo) e dimensionar para 10×.
- **Qualidade dos códigos/custos**: revisão obrigatória do lojista antes da confirmação.
- **Arredondamento opaco**: ADR 0003; o PDF mantém o custo visível.
- **CDC 7 dias**: fluxo manual de devolução excepcional; a peça devolvida vira sobra por padrão e pode ser revendida.
- **Pagamento após estoque**: quem não paga em 48h sai do pedido; o mínimo é reavaliado.
- **WhatsApp manual**: templates `wa.me`, sem API.
- **Frete de entrada**: estimativa até a confirmação de estoque; congelar depois.
- **Sobra**: só envio a mais/fora do pedido; venda sem frete de entrada.
- **SaaS**: `Loja` e `loja_id` desde já.
