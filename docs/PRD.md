# PRD — Renata Store v1

**Versão:** 1.1
**Data:** 25/11/2026
**Status:** rascunho para aprovação
**Documentos relacionados:** `GLOSSARY.md`, `docs/PLAN.md`, `docs/adr/0001`–`0004`

**Alterações da 1.1:** link único por catálogo com código de acesso pessoal; dashboard e fechamento dentro do MVP; retenção LGPD de 5 anos confirmada.

---

## 1. Sumário Executivo

### Problema

A loja intermedeia a venda de peças de roupa entre fabricantes e clientes, mas opera com PDFs no WhatsApp e uma planilha. Isso produz quatro perdas recorrentes: seleções esquecidas ou duplicadas, custo de atacado lançado errado, Pedido de Fábrica fechado sem o mínimo de 12 peças e ausência de controle sobre o dinheiro de terceiros (repasse à fabricante e fretes).

### Solução

Um sistema web onde o lojista cadastra o catálogo, publica um link único por catálogo e envia a cada cliente o link e seu código de acesso; a cliente monta a seleção sem senha; o sistema consolida as confirmações em um Pedido de Fábrica por fabricante, registra a Confirmação de Estoque do representante, cobra produto e frete de entrada, acompanha recebimento, separação e frete de saída, e mantém um ledger que separa GMV, receita de comissão e valores a repassar.

O catálogo continua em PDF: nenhuma peça é cadastrada antes da primeira seleção.

### Critérios de sucesso

| # | Critério | Medida |
|---|---|---|
| CS-1 | Operar um mês sem planilha | 100% das seleções, pedidos e recebimentos do mês registrados no sistema; planilha não editada no período |
| CS-2 | Fechar dois catálogos com margem e caixa conciliados | Diferença entre o ledger e o extrato bancário ≤ R$ 0,01 por catálogo; receita realizada = comissões − reembolsos |
| CS-3 | Nenhum Pedido de Fábrica abaixo do mínimo | 100% dos pedidos enviados ao representante com ≥ 12 peças confirmadas, ou liberação manual com justificativa registrada |
| CS-4 | Nenhum envio sem Confirmação de Estoque | 0 Pedidos da Cliente em cobrança antes do registro da confirmação do representante |
| CS-5 | Velocidade de lançamento | Mediana ≤ 3 min para o lojista lançar a seleção de uma cliente com 5 peças, do link ao custo lançado |

---

## 2. Experiência e Funcionalidade

### Personas

| Persona | Acesso | O que faz |
|---|---|---|
| **Admin** | Login (e-mail/senha) | Único. Cria a Loja, usuários Lojista, configura categorias e parâmetros globais; enxerga tudo |
| **Lojista** | Login (e-mail/senha) | Opera a loja: clientes, catálogos, seleções, pedidos, pagamentos, fretes, financeiro |
| **Cliente** | Link do catálogo + código de acesso, sem senha | Monta a seleção, confirma, acompanha o pedido pelo mesmo link |
| **Representante** | Nenhum acesso | Recebe o Pedido de Fábrica em PDF/CSV e devolve a Confirmação de Estoque por WhatsApp |

### Jornada macro

1. Lojista cria a cliente, o catálogo (PDF, comissão, prazos, mínimo) e envia no WhatsApp o link do catálogo com o código de acesso da cliente.
2. Cliente abre o link, identifica-se com telefone e código, consulta o PDF, adiciona código/cor/tamanho/quantidade e vê a estimativa.
3. Lojista revisa, lança o custo de atacado de cada peça e pede a confirmação.
4. Cliente confirma dentro do prazo do catálogo.
5. Confirmações ≥ 12 peças por fabricante → lojista gera o Pedido de Fábrica agregado e envia ao representante.
6. Representante confirma o estoque em até 48h (prazo configurável) e informa o frete de entrada.
7. Cliente é avisada do que existe, aceita o pedido parcial (se houver) e paga produto + frete de entrada em 48h.
8. Fábrica envia; loja recebe, confere item a item e separa.
9. Loja cobra o frete de saída (mototáxi ou retirada) e entrega.
10. Financeiro registra recebimentos, repasses, fretes, reembolsos e perdas.

### Histórias de usuário e critérios de aceite

#### Épico A — Acesso e Loja

**US-01 — Login com papéis**
Como Lojista, quero entrar com e-mail e senha para operar a loja com segurança.

- AC-01.1: autenticação por e-mail/senha; senha armazenada com Argon2id; JWT de acesso com validade de 8h e refresh de 7 dias.
- AC-01.2: ADMIN acessa todas as lojas e usuários; LOJISTA acessa apenas a própria loja.
- AC-01.3: 5 tentativas falhas em 15 min bloqueiam o e-mail por 15 min, com mensagem genérica.
- AC-01.4: toda requisição sem token válido retorna 401; papel insuficiente retorna 403.
- AC-01.5: logout invalida o refresh token.

**US-02 — Gestão de usuários**
Como Admin, quero criar e desativar Lojistas para controlar quem opera a loja.

- AC-02.1: Admin cria Lojista com nome, e-mail único e senha temporária; troca de senha obrigatória no primeiro acesso.
- AC-02.2: Admin redefine senha e desativa usuário; desativação impede login e invalida sessões.
- AC-02.3: não é possível excluir o último Admin nem se auto-desativar.

**US-03 — Dados da Loja**
Como Lojista, quero manter os dados da loja para que recibos e listas saiam corretos.

- AC-03.1: nome, CNPJ, endereço, telefone e chave Pix são obrigatórios para emitir recibo.
- AC-03.2: alteração fica registrada em auditoria (quem, quando, valor anterior).

#### Épico B — Clientes e LGPD

**US-04 — Cadastro de cliente**
Como Lojista, quero cadastrar a cliente com telefone único e endereços para enviar o link e entregar as peças.

- AC-04.1: telefone é o identificador único, normalizado em E.164 (`+55DDDNÚMERO`); duplicata é bloqueada com sugestão do cadastro existente.
- AC-04.2: nome, telefone e consentimento LGPD são obrigatórios; e-mail é opcional.
- AC-04.3: múltiplos endereços por cliente, com um padrão; CEP, rua, número, complemento, bairro, cidade e UF.
- AC-04.4: consentimento registra texto, data/hora e origem; revogação é registrada sem apagar o histórico.

**US-05 — Histórico da cliente**
Como Lojista, quero ver o histórico por categoria para sugerir tamanhos e evitar erros.

- AC-05.1: o detalhe da cliente lista pedidos, peças compradas e categorias, com tamanho e cor.
- AC-05.2: o histórico mostra a última compra por categoria e o tamanho mais frequente.

**US-06 — Direitos LGPD**
Como Cliente, quero solicitar exclusão dos meus dados para exercer meus direitos.

- AC-06.1: Lojista registra a solicitação com data e canal.
- AC-06.2: anonimização em até 15 dias, preservando dados fiscais/financeiros exigidos por lei (ver §4.4).
- AC-06.3: a operação gera um relatório do que foi anonimizado e do que foi retido e por quê.

#### Épico C — Catálogos

**US-07 — Criar catálogo**
Como Lojista, quero criar um catálogo com PDF, validade, comissão, prazos e mínimo para iniciar uma campanha.

- AC-07.1: campos obrigatórios: fabricante, nome, data de início, data de validade, comissão (0–100%, padrão 15%), mínimo de peças (padrão 12), prazo de confirmação da cliente (padrão 48h), prazo de Confirmação de Estoque (padrão 48h) e prazo de pagamento (padrão 48h).
- AC-07.2: aceita PDF de até 20 MB ou até 10 imagens (JPG/PNG/WebP, 10 MB cada); validação por tipo real do arquivo, não pela extensão.
- AC-07.3: catálogo nasce em `RASCUNHO` e só aceita seleções em `ABERTO`.
- AC-07.4: mudança de comissão ou prazos após a primeira confirmação exige confirmação explícita e é auditada; não altera preços já confirmados.

**US-08 — Link do catálogo e identificação da cliente**
Como Lojista, quero um link único por catálogo e um código pessoal para a cliente montar a seleção sem senha.

- AC-08.1: o link é único por catálogo, com token opaco de 256 bits; o token é armazenado apenas como hash e pode ser revogado ou reemitido pelo Lojista.
- AC-08.2: o mesmo link é enviado a todas as clientes do catálogo; a identificação ocorre na primeira visita com telefone cadastrado + código de acesso pessoal de 8 caracteres, gerado pelo sistema e enviado pelo Lojista.
- AC-08.3: após a identificação, a sessão fica lembrada no dispositivo por 30 dias em cookie httpOnly/SameSite=Lax, sem senha, com opção de sair.
- AC-08.4: 5 tentativas inválidas de código em 15 min bloqueiam telefone + IP por 15 min; a resposta não revela se o telefone existe.
- AC-08.5: o link permite edição e confirmação apenas enquanto o catálogo está `ABERTO`; continua válido para consulta de status até 30 dias após a entrega ou o cancelamento.
- AC-08.6: o código é único por cliente, revogável e reemitível; fica armazenado apenas como hash e é exibido ao Lojista somente na geração ou no reenvio.
- AC-08.7: acesso inválido/expirado mostra mensagem neutra, sem revelar dados de outra cliente; a página é mobile-first, funcional a partir de 360 px, e não indexa em buscadores (`noindex`).

**US-09 — Ciclo de vida do catálogo**
Como Lojista, quero abrir, fechar e cancelar catálogos para controlar quando seleções entram.

- AC-09.1: transições permitidas: `RASCUNHO → ABERTO → EM_FECHAMENTO → FECHADO`; `RASCUNHO/ABERTO/EM_FECHAMENTO → CANCELADO`.
- AC-09.2: em `EM_FECHAMENTO` novas seleções são bloqueadas, mas confirmações pendentes continuam válidas.
- AC-09.3: em `FECHADO` nenhum item novo entra; pedidos existentes seguem o fluxo.
- AC-09.4: cancelamento exige motivo e não apaga dados.

#### Épico D — Peças sob demanda

**US-10 — Peça criada na primeira seleção**
Como Lojista, quero que a peça nasça na primeira seleção para não cadastrar o catálogo inteiro.

- AC-10.1: ao adicionar um código inexistente, o sistema cria a peça com código, cor e tamanho informados pela cliente; o Lojista completa categoria, custo e foto antes da confirmação.
- AC-10.2: código é único por catálogo, comparado sem espaços, sem diferenciar maiúsculas/minúsculas.
- AC-10.3: a mesma combinação código + cor + tamanho reutiliza a peça; combinações diferentes geram peças distintas.
- AC-10.4: autocomplete por código e busca por categoria/cor/tamanho retornam em ≤ 300 ms para 5.000 peças.
- AC-10.5: a peça só pode entrar em pedido com categoria ativa e custo de atacado > 0; sem um deles, o item fica `AGUARDANDO_REVISAO` e a confirmação é bloqueada.
- AC-10.6: foto é opcional, até 10 MB, armazenada no R2; a peça mantém a foto do PDF quando não houver foto própria.

**US-11 — Categorias**
Como Lojista, quero uma lista fixa e editável de categorias para padronizar o histórico.

- AC-11.1: lista inicial: blusa, camisa, calça, vestido, saia, short, macacão, jaqueta, acessório.
- AC-11.2: Admin/Lojista adiciona ou desativa categoria; categoria em uso não pode ser excluída, apenas desativada.
- AC-11.3: toda peça exige categoria ativa no momento da criação.

#### Épico E — Seleção e confirmação

**US-12 — Montar a seleção**
Como Cliente, quero adicionar peças pelo código, cor, tamanho e quantidade para escolher o que quero comprar.

- AC-12.1: adicionar item exige código, cor, tamanho e quantidade entre 1 e 99.
- AC-12.2: o mesmo código/cor/tamanho soma quantidade em vez de duplicar a linha.
- AC-12.3: a cliente vê o Preço de Venda final por item e o total estimado, com a nota “inclui X% de comissão” (valor do catálogo); não vê a linha de arredondamento nem a aritmética aberta.
- AC-12.4: enquanto houver item sem custo lançado, o total é exibido como “estimativa” e a confirmação fica bloqueada.
- AC-12.5: a cliente pode editar e remover itens enquanto a seleção não estiver confirmada.
- AC-12.6: o frete de entrada aparece como “a confirmar” até a Confirmação de Estoque; o frete de saída não aparece na seleção.
- AC-12.7: cada alteração é salva em até 2 s e sobrevive a recarregar a página.

**US-13 — Confirmar a seleção**
Como Cliente, quero confirmar minha seleção para garantir as peças no Pedido de Fábrica.

- AC-13.1: confirmação exige aceite explícito dos termos (preço estimado, política de tamanho/cor, prazo de pagamento).
- AC-13.2: a confirmação é imutável e registra data/hora, IP e versão dos termos; alterações posteriores exigem cancelamento e nova seleção.
- AC-13.3: o prazo é o do catálogo (padrão 48h), contado do pedido de confirmação e limitado ao fim da validade do catálogo; após expirar, a seleção vira `EXPIRADA` e não conta no mínimo.
- AC-13.4: Lojista pode confirmar em nome da cliente, com registro de quem confirmou e justificativa.
- AC-13.5: a cliente recebe o comprovante da seleção na tela e um resumo copiável para WhatsApp.

**US-14 — Cancelar seleção**
Como Cliente, quero desistir antes de pagar para não seguir com a compra.

- AC-14.1: cancelamento é permitido até o pagamento; depois disso, apenas Devolução Excepcional.
- AC-14.2: cancelamento remove as peças do Pedido de Fábrica e dispara reavaliação do mínimo.
- AC-14.3: o motivo é obrigatório e registrado.

#### Épico F — Pedido de Fábrica

**US-15 — Consolidar por fabricante**
Como Lojista, quero consolidar as confirmações em um Pedido de Fábrica por fabricante para enviar ao representante.

- AC-15.1: o pedido agrega peças confirmadas de todos os catálogos da mesma fabricante que ainda não foram alocadas a outro pedido.
- AC-15.2: o mínimo é contado em peças (soma de quantidades), não em clientes nem em valor.
- AC-15.3: o envio ao representante é bloqueado abaixo do mínimo; liberação manual exige justificativa e fica auditada.
- AC-15.4: o pedido tem um representante; troca é permitida enquanto não enviado.
- AC-15.5: o prazo de Confirmação de Estoque é o menor prazo entre os catálogos do pedido, salvo override do Lojista.

**US-16 — Exportar para o representante**
Como Lojista, quero gerar PDF e CSV agregados para o representante separar o estoque.

- AC-16.1: o documento contém fabricante, catálogos, código, cor, tamanho, quantidade e total de peças.
- AC-16.2: nenhum dado pessoal da cliente (nome, telefone, endereço) aparece no PDF ou CSV.
- AC-16.3: a geração leva ≤ 5 s para 500 linhas e registra versão e data.
- AC-16.4: reenvio gera novo documento com número de versão; o representante não acessa o sistema.

**US-17 — Confirmação de Estoque**
Como Lojista, quero registrar o que o representante confirmou para cobrar somente o que existe.

- AC-17.1: cada item é marcado como `DISPONÍVEL`, `INDISPONÍVEL` ou `PARCIAL` (com quantidade).
- AC-17.2: o registro é feito dentro do prazo; atraso gera alerta no dashboard, mas não bloqueia.
- AC-17.3: itens indisponíveis são removidos do pedido, o frete de entrada é recalculado e os Pedidos da Cliente afetados entram em `AGUARDANDO_DECISAO`.
- AC-17.4: a cliente é avisada do pedido parcial antes de pagar e decide aceitar ou cancelar; sem resposta em 48h, o Lojista decide manter o parcial ou cancelar, com registro.
- AC-17.5: se o total disponível ficar abaixo do mínimo, o Lojista decide esperar ou cancelar, com motivo registrado.

**US-18 — Rateio do Frete de Entrada**
Como Lojista, quero ratear o frete da fábrica por peça para cobrar de forma justa.

- AC-18.1: o frete total é informado pelo representante e pode ser recalculado até a Confirmação de Estoque.
- AC-18.2: o rateio é proporcional à quantidade de peças de cada cliente no Pedido de Fábrica; a soma dos rateios é exatamente o frete total (ajuste de centavos na maior fração).
- AC-18.3: após a Confirmação de Estoque o frete é congelado; alteração posterior exige reabertura auditada.
- AC-18.4: cliente com peças de duas fabricantes paga dois fretes de entrada.
- AC-18.5: a cliente vê o valor rateado no Pedido da Cliente antes de pagar.

#### Épico G — Pedido da Cliente e pagamento

**US-19 — Gerar Pedido da Cliente**
Como Lojista, quero que cada cliente tenha um pedido consolidado por Pedido de Fábrica para cobrar uma vez.

- AC-19.1: um Pedido da Cliente por cliente × Pedido de Fábrica, com itens de todos os catálogos daquela fabricante.
- AC-19.2: o total é a soma dos preços dos itens disponíveis + frete de entrada rateado.
- AC-19.3: o pedido nasce em `AGUARDANDO_ESTOQUE`, passa por `AGUARDANDO_DECISAO` (parcial), `AGUARDANDO_PAGAMENTO`, `PAGO`, `EM_SEPARACAO`, `AGUARDANDO_FRETE`, `ENVIADO`, `ENTREGUE`, e pode terminar em `VENCIDO`, `CANCELADO` ou `REEMBOLSADO`.
- AC-19.4: qualquer alteração de item após o pagamento exige ocorrência e ajuste no ledger.

**US-20 — Registrar pagamento Pix**
Como Lojista, quero registrar o Pix integral para liberar a separação.

- AC-20.1: pagamento é integral, em um único Pix por Pedido da Cliente (produto + frete de entrada); não há parcelamento.
- AC-20.2: registro exige valor, data, comprovante (imagem/PDF) e confirmação de que o valor confere; divergência bloqueia o registro.
- AC-20.3: Lojista pode registrar pagamento em nome da cliente, com justificativa.
- AC-20.4: o sistema emite dois recibos: produto (itens) e frete de entrada; ambos com CNPJ da loja, sem CPF/CNPJ da cliente.
- AC-20.5: recibo é imutável após emissão; correção gera recibo substituto com vínculo ao original.

**US-21 — Inadimplência**
Como Lojista, quero que quem não paga em 48h saia do pedido para não travar a fábrica.

- AC-21.1: o sistema marca `VENCIDO` ao fim do prazo de pagamento e alerta o Lojista.
- AC-21.2: remoção do pedido é manual, com um clique e motivo; itens voltam ao Pedido de Fábrica como liberados.
- AC-21.3: após remoção, o mínimo é recalculado e o Lojista decide esperar, substituir ou cancelar.
- AC-21.4: a cliente é notificada por template de WhatsApp com o link da seleção.

#### Épico H — Recebimento, separação e envio

**US-22 — Conferir recebimento**
Como Lojista, quero conferir o que chegou da fábrica para tratar divergências antes de separar.

- AC-22.1: conferência item a item com `ENTREGUE`, `FALTANTE`, `ERRADO` (tamanho/cor) ou `DEFEITUOSO`.
- AC-22.2: peça a mais ou fora do pedido é registrada como Sobra.
- AC-22.3: o Pedido de Fábrica só vai a `CONFERIDO` quando todos os itens tiverem status.
- AC-22.4: a conferência é registrada com usuário e data/hora.

**US-23 — Lista de separação**
Como Lojista, quero uma lista por cliente para separar as peças sem erro.

- AC-23.1: a lista mostra cliente, endereço, itens (código, cor, tamanho, quantidade) e ocorrências.
- AC-23.2: a lista é imprimível e exportável em CSV.
- AC-23.3: itens faltantes/defeituosos aparecem destacados e não entram na lista de envio.

**US-24 — Frete de Saída**
Como Lojista, quero cobrar o frete de saída por entrega para fechar o custo.

- AC-24.1: por entrega, escolher `MOTO_TAXI` (valor editável, padrão R$ 15,00) ou `RETIRADA` (R$ 0,00).
- AC-24.2: entregas que saem juntas podem ser agrupadas e pagam um único frete.
- AC-24.3: o pagamento do frete de saída é registrado antes do despacho; retirada não exige pagamento.
- AC-24.4: o recibo do frete de saída é separado do recibo de produto.

**US-25 — Status de envio e entrega**
Como Lojista, quero acompanhar o envio para saber o que ainda está pendente.

- AC-25.1: status `EM_SEPARACAO → AGUARDANDO_FRETE → ENVIADO → ENTREGUE`.
- AC-25.2: envio registra data, modal e responsável; entrega registra data e aceite da cliente.
- AC-25.3: pedido `ENTREGUE` há 7 dias sem aceite registrado gera alerta.

#### Épico I — Exceções

**US-26 — Falta**
Como Lojista, quero reembolsar item faltante para não cobrar o que não entreguei.

- AC-26.1: reembolso = preço do item + frete de entrada rateado do item; frete de saída não entra.
- AC-26.2: a loja absorve o custo de atacado; se a fábrica reconhecer, o Lojista registra a recuperação no ledger.
- AC-26.3: o reembolso gera lançamento e recibo de reembolso; a comissão é estornada.
- AC-26.4: o item sai do Pedido da Cliente e o total é recalculado.

**US-27 — Defeito**
Como Lojista, quero repor a peça defeituosa sem cobrar a cliente de novo.

- AC-27.1: defeito gera Reposição com prazo e vínculo ao item original; não há reembolso.
- AC-27.2: a reposição não conta no mínimo de nenhum Pedido de Fábrica.
- AC-27.3: a peça defeituosa volta na próxima remessa ou é descartada, com registro da decisão.
- AC-27.4: o frete de saída da reposição é pago pela loja e registrado como despesa; a cliente não paga.
- AC-27.5: a reposição aparece no Pedido da Cliente como item de valor zero.

**US-28 — Tamanho/cor divergente**
Como Lojista, quero registrar a divergência sem reembolso, conforme a política da loja.

- AC-28.1: o item recebido fora da especificação é registrado como `ERRADO` e a cliente fica com a peça.
- AC-28.2: não há reembolso nem troca; o sistema exibe a política no aceite da confirmação.
- AC-28.3: o Lojista pode abrir Devolução Excepcional, caso a caso.

**US-29 — Sobra**
Como Lojista, quero registrar peças que chegaram a mais para vendê-las a outra cliente.

- AC-29.1: sobra tem código, cor, tamanho, categoria, custo, foto opcional e origem (envio a mais/fora do pedido).
- AC-29.2: “vender para outra cliente” cria seleção/pedido com o preço calculado pela regra do catálogo de origem (custo + comissão), cobra frete de saída e **não** cobra frete de entrada.
- AC-29.3: sobra vendida baixa do estoque de sobras e gera receita de comissão sobre o custo original; se vendida por valor diferente, a diferença é registrada como ganho ou perda.
- AC-29.4: sobra pode ser devolvida à fábrica ou descartada, com motivo.

**US-30 — Devolução Excepcional**
Como Lojista, quero registrar devoluções fora da política para tratar exceções (ex.: 7 dias do CDC).

- AC-30.1: registro com pedido, item, motivo, valor reembolsado, destino da peça e anexo opcional.
- AC-30.2: reembolso pode incluir produto e frete de entrada, conforme decisão do Lojista.
- AC-30.3: a peça devolvida vira Sobra por padrão, podendo ser devolvida à fábrica.
- AC-30.4: toda devolução excepcional aparece em relatório mensal com justificativa.

#### Épico J — Financeiro

**US-31 — Ledger**
Como Lojista, quero um livro de lançamentos para saber quanto é meu e quanto é de terceiros.

- AC-31.1: todo lançamento tem tipo (`ENTRADA`/`SAIDA`), categoria, valor, data, descrição e vínculo opcional (pedido, pagamento, frete, ocorrência).
- AC-31.2: categorias mínimas: comissão, repasse à fabricante, frete de entrada arrecadado, frete de entrada pago, frete de saída arrecadado, frete de saída pago, despesa operacional, reembolso, perda, recuperação.
- AC-31.3: lançamentos não são editados nem excluídos; correção por lançamento inverso vinculado.
- AC-31.4: lançamentos automáticos são gerados por eventos (pagamento, repasse, frete, reembolso) e identificados como tal.
- AC-31.5: filtros por período, categoria, pedido e cliente; exportação CSV.

**US-32 — Métricas**
Como Lojista, quero ver GMV, receita, a receber e a repassar para decidir com números.

- AC-32.1: GMV = soma dos preços de venda dos itens pagos, excluindo fretes.
- AC-32.2: Receita = comissões realizadas − comissões reembolsadas; perdas absorvidas e despesas entram no Resultado, não na Receita.
- AC-32.3: A receber = Pedidos da Cliente em `AGUARDANDO_PAGAMENTO` ou `VENCIDO`.
- AC-32.4: A repassar = custo de atacado recebido e ainda não repassado à fabricante.
- AC-32.5: Caixa = entradas − saídas no período; dashboard mostra o mês corrente e o acumulado do catálogo.
- AC-32.6: Resultado = Receita − despesas operacionais − perdas absorvidas.
- AC-32.7: métricas carregam em ≤ 1 s para 12 meses de dados.

**US-33 — Fechamento de catálogo**
Como Lojista, quero fechar o catálogo com a conta batendo para encerrar o ciclo.

- AC-33.1: o fechamento lista pedidos, recebimentos, repasses, fretes, reembolsos e sobras.
- AC-33.2: divergência entre ledger e soma dos pedidos acima de R$ 0,01 impede o fechamento sem justificativa.
- AC-33.3: o fechamento gera um resumo PDF/CSV e congela o catálogo.

#### Épico K — Landing e leads

**US-34 — Landing pública**
Como visitante, quero conhecer a loja e deixar meu contato para receber catálogos.

- AC-34.1: página pública com apresentação, como funciona, política de tamanho/cor e formulário (nome, telefone, cidade, consentimento).
- AC-34.2: lead exige consentimento LGPD e aparece no admin em ≤ 5 s.
- AC-34.3: formulário tem proteção contra spam (honeypot + rate limit por IP) e não permite duplicata de telefone em 24h.
- AC-34.4: a landing atende WCAG 2.1 AA e LCP ≤ 2,5 s em 4G.

### Não-objetivos

- Cadastro prévio do catálogo inteiro, OCR ou leitura automática do PDF.
- E-commerce, carrinho público, checkout online ou gateway de pagamento (Pix é registrado manualmente).
- Estoque/almoxarifado, previsão de demanda ou compra para estoque.
- Login da cliente com senha, área “meus catálogos” e histórico self-service (v2); o v1 identifica a cliente por telefone + código no link do catálogo.
- API dos Correios, cálculo automático de frete ou rastreamento.
- API do WhatsApp; comunicação por templates `wa.me` e envio manual.
- Multitenancy ativo, cobrança por loja ou onboarding self-service (v2).
- Emissão de NF-e, integração contábil ou conciliação bancária automática.
- BI avançado, metas, comissionamento de terceiros.

---

## 3. Requisitos de Sistema de IA

Não aplicável. O v1 não usa IA, LLM ou inferência: a leitura do catálogo é humana (PDF) e as decisões de preço, mínimo e exceção são do Lojista. OCR de PDF e sugestão automática de peças estão explicitamente fora do escopo (§2, Não-objetivos) e, se entrarem no futuro, exigirão avaliação de precisão e revisão humana obrigatória.

---

## 4. Especificações Técnicas

### 4.1 Arquitetura

```
Navegador (React 19 + Vite 8 + TS)
   │  HTTPS
   ▼
Nginx (TLS, arquivos estáticos, proxy /api)
   │
   ▼
API Spring Boot 4.2 (Java 25, MVC, Security/JWT)
   ├── PostgreSQL 16 (Flyway)
   ├── Cloudflare R2 (PDFs, fotos, comprovantes, backups)
   └── geração de PDF/CSV (OpenPDF + templates)
```

- SPA React com TanStack Router/Query, Zod e React Hook Form; Tailwind v4 + shadcn/Base UI.
- API REST versionada em `/api/v1`, respostas de erro em ProblemDetail (RFC 9457).
- Backend organizado por feature (`clientes`, `catalogos`, `pecas`, `selecoes`, `pedidos`, `financeiro`, `arquivos`, `auth`), com `controllers`, `services`, `useCases`, `repositories`, `entities`, `dtos`, `mappers`, `specifications`.
- Toda entidade de loja carrega `loja_id`; o v1 tem uma Loja e o Admin enxerga todas.
- Jobs internos (`@Scheduled`) para expiração de seleções, vencimento de pagamento, alertas e backup; sem fila externa no v1.
- Idempotência em endpoints de confirmação, pagamento e fechamento via chave de idempotência.

### 4.2 Modelo de dados (resumo)

| Entidade | Campos-chave | Restrições |
|---|---|---|
| `loja` | nome, cnpj, endereco, pix | uma linha no v1 |
| `usuario` | nome, email, senha_hash, papel, loja_id | e-mail único; ADMIN sem loja |
| `cliente` | nome, telefone, codigo_acesso_hash, consentimento_em, consentimento_texto, status | telefone único por loja |
| `endereco_cliente` | cliente_id, cep, logradouro, numero, complemento, bairro, cidade, uf, padrao | um padrão por cliente |
| `fabricante` | nome, contato, minimo_padrao | mínimo padrão 12 |
| `representante` | nome, telefone, fabricante_id | sem login |
| `catalogo` | fabricante_id, nome, validade_inicio/fim, comissao, prazos, minimo, status | comissão 0–100 |
| `catalogo_arquivo` | catalogo_id, chave_r2, tipo, mime, tamanho | PDF ou imagens |
| `catalogo_link` | catalogo_id, token_hash, status, criado_em, revogado_em | um link ativo por catálogo |
| `cliente_sessao` | cliente_id, token_hash, expira_em, ultimo_uso_em | 30 dias; revogável |
| `categoria` | nome, ativo | nome único |
| `peca` | catalogo_id, codigo, categoria_id, cor, tamanho, custo, foto_chave, criado_por | único (catalogo_id, codigo, cor, tamanho) |
| `selecao` | cliente_id, catalogo_id, status, expira_em, confirmada_em | uma ativa por cliente/catálogo |
| `item_selecao` | selecao_id, peca_id, quantidade | qtd 1–99 |
| `pedido_fabrica` | fabricante_id, representante_id, status, frete_entrada_total, prazo_estoque | mínimo por fabricante |
| `item_pedido_fabrica` | pedido_fabrica_id, peca_id, qtd_confirmada, qtd_disponivel | pós-estoque |
| `pedido_cliente` | cliente_id, pedido_fabrica_id, status, frete_entrada_rateado, total | único (cliente, pedido) |
| `item_pedido_cliente` | pedido_cliente_id, peca_id, qtd, preco_unitario, custo_unitario, comissao, status | preço congelado na confirmação |
| `pagamento` | pedido_cliente_id, valor, pago_em, comprovante_chave | integral; um por Pedido da Cliente |
| `lancamento` | tipo, categoria, valor, data, descricao, vinculo_tipo, vinculo_id, automatico | imutável |
| `ocorrencia` | item_pedido_cliente_id, tipo, qtd, resolucao, valor_reembolso | falta/errado/defeito |
| `sobra` | peca_id, custo, origem, status | sem frete de entrada na venda |
| `devolucao_excepcional` | pedido_cliente_id, motivo, valor, destino, status | caso a caso |
| `lead` | nome, telefone, cidade, consentimento_em, origem | landing |
| `auditoria` | usuario_id, entidade, entidade_id, acao, dados_antes/depois, em | append-only |

Índices obrigatórios: `cliente(loja_id, telefone)`, `peca(catalogo_id, codigo)`, `selecao(cliente_id, catalogo_id, status)`, `pedido_cliente(pedido_fabrica_id, status)`, `lancamento(data, categoria)`, `item_pedido_cliente(pedido_cliente_id)`.

### 4.3 Regras de cálculo

```
ceil90(x)            = ceil(x - 0.90) + 0.90        // em centavos, nunca para baixo
precoItem(custo)     = ceil90(custo * (1 + comissao))
comissaoItem         = precoItem - custo            // inclui a sobra do arredondamento
freteEntradaItem     = rateio(freteTotal, qtdItem, qtdTotalPedidoFabrica)  // maior resto
totalPedidoCliente   = Σ precoItem + Σ freteEntradaItem
reembolsoFalta       = precoItem + freteEntradaItem // frete de saída não entra
receitaRealizada     = Σ comissaoItem - Σ comissaoReembolsada
resultado            = receitaRealizada - Σ despesas - Σ perdasAbsorvidas
gmv                  = Σ precoItem (pagos, sem fretes)
aRepassar            = Σ custoItem recebido - Σ repasses pagos
```

- Dinheiro em centavos (`BIGINT`) no banco e `BigDecimal` na aplicação; nunca `double`.
- Rateio usa maior resto: distribui centavos inteiros e garante soma exata.
- Preço e custo do item são congelados no momento da confirmação da cliente.
- Comissão e prazos são copiados do catálogo para o pedido no momento da confirmação (snapshot), para que mudanças posteriores não afetem pedidos existentes.

### 4.4 Segurança e privacidade

- **Autenticação:** Argon2id; JWT curto + refresh rotativo; revogação por `jti`; bloqueio por tentativas.
- **Autorização:** RBAC `ADMIN`/`LOJISTA`; toda consulta filtra `loja_id`; testes de autorização por endpoint.
- **Links e acesso da cliente:** link único por catálogo (token de 256 bits, hash SHA-256 no banco); identificação por telefone + código pessoal de 8 caracteres (Argon2id, bloqueio por tentativas); sessão em cookie httpOnly de 30 dias; sem dados pessoais na URL.
- **Uploads:** validação de MIME real, limite de tamanho, nomes aleatórios no R2, URLs assinadas de curta duração; PDFs servidos com `Content-Disposition` e sem execução.
- **LGPD:** base legal de execução de contrato e consentimento para marketing; registro de consentimento e revogação; minimização (sem CPF, sem dados de pagamento sensíveis); anonimização em até 15 dias; retenção fiscal/financeira de 5 anos; política de privacidade pública; encarregado de dados indicado.
- **Dados sensíveis:** nenhum dado de cartão; comprovantes Pix podem conter dados bancários — acesso restrito a ADMIN/LOJISTA e retenção mínima.
- **Auditoria:** append-only para preço, custo, comissão, confirmação, pagamento, reembolso e fechamento.
- **Infra:** TLS obrigatório, Postgres sem porta pública, backups criptografados no R2, segredos em variáveis de ambiente, princípio do menor privilégio no token do R2.

### 4.5 Integrações

| Integração | Uso | Observação |
|---|---|---|
| Cloudflare R2 (S3 API) | PDFs, fotos, comprovantes, backups | URLs assinadas; sem CDN pública para comprovantes |
| WhatsApp `wa.me` | envio de links, cobranças e avisos | templates com texto pronto; envio manual |
| Correios | frete de entrada | valor informado manualmente pelo representante; sem API no v1 |
| Pix | recebimento | chave da loja; conciliação manual por comprovante |
| E-mail (SMTP) | reset de senha e alertas | opcional no v1 |

### 4.6 Requisitos não funcionais

| Área | Requisito |
|---|---|
| Desempenho | p95 ≤ 300 ms para listas até 5.000 registros; p95 ≤ 800 ms para consolidação de Pedido de Fábrica com 1.000 itens |
| Página da cliente | LCP ≤ 2,5 s em 4G; funcional em 360 px; sem login |
| Disponibilidade | 99,5% mensal; janela de manutenção comunicada |
| Backup | dump diário do Postgres para o R2; RPO 24h; RTO 4h; teste de restauração trimestral |
| Observabilidade | logs estruturados com `request_id`; health checks; alerta de erro 5xx e de job atrasado |
| Acessibilidade | WCAG 2.1 AA na página da cliente e na landing |
| Navegadores | últimas 2 versões de Chrome, Safari e Firefox; mobile-first |
| Idioma | pt-BR; valores em BRL; fuso `America/Sao_Paulo` |

### 4.7 API (superfície mínima)

```
POST   /api/v1/auth/login | /refresh | /logout
GET    /api/v1/me
CRUD   /api/v1/lojas | /usuarios | /clientes | /enderecos | /fabricantes | /representantes
CRUD   /api/v1/catalogos | /categorias | /pecas
POST   /api/v1/catalogos/{id}/arquivos        (upload assinado)
POST   /api/v1/catalogos/{id}/links           (emitir/revogar)
GET    /api/v1/publico/catalogos/{token}      (link do catálogo)
POST   /api/v1/publico/catalogos/{token}/identificar   (telefone + código)
GET    /api/v1/publico/selecao                (sessão da cliente)
PUT    /api/v1/publico/selecao/itens
POST   /api/v1/publico/selecao/confirmar
POST   /api/v1/publico/sessao/logout
GET    /api/v1/selecoes | /selecoes/{id}
POST   /api/v1/selecoes/{id}/confirmar        (em nome da cliente)
POST   /api/v1/pedidos-fabrica | /{id}/enviar | /{id}/estoque | /{id}/frete
GET    /api/v1/pedidos-fabrica/{id}/exportar?formato=pdf|csv
GET    /api/v1/pedidos-clientes | /{id}
POST   /api/v1/pedidos-clientes/{id}/pagamentos | /{id}/fretes | /{id}/ocorrencias
POST   /api/v1/pedidos-clientes/{id}/reembolsos
CRUD   /api/v1/sobras | /devolucoes-excepcionais
GET    /api/v1/financeiro/lancamentos | /metricas | /fechamentos
POST   /api/v1/financeiro/lancamentos | /fechamentos
POST   /api/v1/leads
```

---

## 5. Riscos e Roadmap

### 5.1 Roadmap

| Fase | Escopo | Critério de saída |
|---|---|---|
| **MVP (semanas 1–8)** | Fatias 1–3 completas: auth, loja, clientes, catálogos, peças sob demanda, links, seleções, confirmações, Pedido de Fábrica, estoque, pagamentos, fretes, recibos, listas, exportação, ocorrências, sobras, ledger, **dashboard**, fechamento de catálogo, devolução excepcional, landing/leads | Um catálogo real percorre o fluxo completo em produção, do link à entrega, com receita, GMV, caixa e a repassar visíveis no dashboard |
| **v1.1 (primeiro mês)** | Estabilização: backup testado, acessibilidade, automações de lembrete, ajustes de uso real | CS-1 a CS-5 medidos ao fim de 30 dias |
| **v2.0 (pós-lançamento)** | Portal da cliente (“meus catálogos”), multitenancy/SaaS, gateway Pix, API dos Correios, API do WhatsApp, OCR assistido de catálogo | Decisão baseada em uso real, não antecipada |

### 5.2 Riscos

| Risco | Prob. | Impacto | Mitigação |
|---|---|---|---|
| Código/cor/tamanho digitados errado geram peça errada | Alta | Alto | Revisão obrigatória do Lojista antes da confirmação; autocomplete; deduplicação; foto opcional |
| Pedido não atinge 12 peças e a campanha trava | Média | Alto | Dashboard de mínimo por fabricante; alerta com 48h; liberação manual auditada; comunicação por WhatsApp |
| Cliente não paga após a Confirmação de Estoque | Média | Médio | Prazo de 48h; remoção com um clique; reavaliação do mínimo; loja não adianta custo |
| Loja adianta frete de saída e não recebe | Média | Baixo | Cobrança antes do despacho; retirada como alternativa |
| Divergência entre ledger e caixa real | Média | Alto | Lançamentos automáticos por evento; fechamento bloqueado com divergência; conciliação mensal |
| CDC (7 dias) gerar devolução não prevista | Média | Médio | Devolução Excepcional registrada; política clara no aceite; revisão jurídica |
| LGPD: vazamento de telefone/endereço em link ou PDF | Baixa | Alto | Token sem PII; PDF do representante agregado; testes de autorização; auditoria |
| Compartilhamento do link/código permitir acesso indevido à seleção de outra cliente | Média | Médio | Código pessoal por cliente, bloqueio por tentativas, sessão por dispositivo, confirmação imutável e auditoria |
| Dependência de uma pessoa (desenvolvedor único) | Alta | Alto | Documentação (PRD/ADRs/glossário), deploy reproduzível, backup testado, runbook |
| WhatsApp bloquear envios manuais em massa | Baixa | Médio | Envio manual e segmentado; templates `wa.me`; sem automação de disparo |
| Custo/limite do R2 ou do VPS | Baixa | Baixo | Ciclo de vida de arquivos, compressão de imagens, alerta de uso |
| PDFs grandes travam a página da cliente | Média | Médio | Limite de 20 MB, preview paginado, download opcional, compressão no upload |

### 5.3 Dependências e premissas

- Um único desenvolvedor; sem prazo externo; ritmo estimado de 8 semanas para o v1.
- Volumes de referência: 4 catálogos/mês, 150 peças/catálogo, 40 clientes/catálogo; dimensionamento para 10×.
- Catálogo permanece em PDF; não há integração com a fábrica.
- Brasília-only no v1: mototáxi e retirada; Correios apenas no frete de entrada.
- Postgres no próprio VPS via Docker; backup no R2.

---

## Aprovação

Este PRD substitui a planilha como fonte de verdade do fluxo. A implementação começa somente após aprovação explícita da Fatia 1 (Fundação). Alterações de escopo depois disso entram por aditivo, não por reinterpretação do documento.
