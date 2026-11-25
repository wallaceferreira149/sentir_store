# Renata Store

Contexto de uma loja que intermedeia a venda de peças de roupa entre fabricantes e clientes. Os catálogos são divulgados pelo WhatsApp e a loja cobra uma comissão transparente sobre o custo de atacado.

## Language

### Pessoas e papéis

**Loja**:
O negócio que intermedeia a venda entre a cliente e a fabricante, cobrando comissão e cuidando do recebimento, separação e envio.
_Avoid_: revenda, boutique, marketplace

**Cliente**:
A pessoa que escolhe peças em um catálogo e compra para uso próprio.
_Avoid_: consumidora, compradora, usuária

### Acesso

**Link do Catálogo**:
O endereço público e único de um catálogo, enviado às clientes junto com o Código de Acesso.
_Avoid_: link da cliente, URL

**Código de Acesso**:
O código pessoal que identifica a cliente no Link do Catálogo, sem senha.
_Avoid_: senha, PIN, token

**Fabricante**:
A empresa que publica catálogos de peças e vende no atacado.
_Avoid_: fornecedor, marca, fábrica

**Representante**:
A pessoa indicada pela fabricante para receber o pedido, separar as peças e remetê-las à loja.
_Avoid_: vendedor, agente, consultor

**Lojista**:
A pessoa que opera a loja no sistema, faz os lançamentos e acompanha o financeiro.
_Avoid_: operador, usuário, admin

**Admin**:
O usuário único que gerencia o sistema, as lojas e as permissões.
_Avoid_: administrador, superusuário

### Catálogo e peças

**Catálogo**:
A campanha/coleção de uma fabricante, com prazo de validade, comissão e mínimo de peças. O PDF é o Documento do Catálogo.
_Avoid_: PDF, coleção

**Documento do Catálogo**:
O PDF ou conjunto de fotos enviado pela fabricante com as peças e os custos de atacado.
_Avoid_: catálogo

**Peça**:
Um item de roupa identificado por código, tamanho e cor, pertencente a um catálogo.
_Avoid_: produto, SKU, item

**Categoria da Peça**:
O tipo de roupa da peça (blusa, calça, vestido etc.), usado para organizar o catálogo e o histórico de tamanhos.
_Avoid_: tipo, grupo, família

**Custo de Atacado**:
O preço da peça no catálogo da fabricante, antes da comissão e do frete.
_Avoid_: preço de custo, valor bruto, preço da fábrica

### Seleção e pedidos

**Seleção**:
A intenção de compra de uma cliente em um catálogo, ainda sem compromisso.
_Avoid_: pedido, carrinho, escolha

**Confirmação**:
O ato da cliente de transformar a seleção em compromisso de compra, antes do envio do Pedido de Fábrica.
_Avoid_: fechamento, aceite

**Pedido Mínimo**:
A quantidade mínima de peças confirmadas, definida pela fabricante (normalmente 12), para que um Pedido de Fábrica seja enviado.
_Avoid_: lote mínimo, mínimo

**Pedido de Fábrica**:
O pedido consolidado por fabricante, com o pedido mínimo atingido, enviado a um representante para separação e remessa.
_Avoid_: pedido mínimo, lote

**Confirmação de Estoque**:
O ato do representante de verificar, na fábrica, quais peças do Pedido de Fábrica estão disponíveis.
_Avoid_: reserva, checagem, disponibilidade

**Pedido da Cliente**:
O compromisso de uma cliente em um Pedido de Fábrica, com pagamento e envio próprios.
_Avoid_: pedido, compra

### Preço e dinheiro

**Comissão da Loja**:
A remuneração da loja sobre o custo de atacado de cada peça, normalmente 15%.
_Avoid_: margem, lucro, taxa

**Preço de Venda**:
O valor pago pela cliente por uma peça: custo de atacado + comissão, arredondado para cima em R$ 0,90, mais o frete de entrada rateado. O frete de saída é cobrado à parte, no envio.
_Avoid_: preço final, total

**Frete de Entrada**:
O custo do envio das peças da fábrica até a loja, rateado entre as clientes do Pedido de Fábrica proporcionalmente ao número de peças.
_Avoid_: frete, transporte, entrega

**Frete de Saída**:
O custo do envio das peças da loja até a cliente, por mototáxi ou retirada.
_Avoid_: frete, transporte, entrega

**Repasse**:
O valor do custo de atacado que a loja encaminha à fabricante; não é receita da loja.
_Avoid_: pagamento, compra

### Exceções

**Sobra**:
Uma peça que chegou à loja e não foi alocada a uma cliente, por envio a mais ou fora do pedido da fábrica. Não é estoque planejado.
_Avoid_: estoque, saldo

**Ocorrência**:
Uma divergência no recebimento de uma peça: faltou, veio errada ou veio com defeito.
_Avoid_: problema, erro

**Reposição**:
A peça nova enviada pela fábrica para substituir uma peça com defeito, sem novo pagamento da cliente.
_Avoid_: troca, reembolso, substituição

**Devolução Excepcional**:
A devolução aceita fora da política padrão, registrada manualmente pela loja, com reembolso e destino da peça definidos caso a caso.
_Avoid_: devolução, arrependimento
