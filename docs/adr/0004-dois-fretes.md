# Dois fretes, cobrados em momentos diferentes

O cliente paga dois fretes: o Frete de Entrada, da fábrica até a loja, por Correios, rateado entre as clientes do Pedido de Fábrica proporcionalmente ao número de peças; e o Frete de Saída, da loja até a cliente, por mototáxi (cerca de R$ 15) ou retirada. O Frete de Entrada é estimado, confirmado pelo representante e congelado após a Confirmação de Estoque; o Frete de Saída é cobrado no envio. A loja coleta e paga os dois.

## Consequences

- O Preço de Venda inclui o frete de entrada; o frete de saída é uma cobrança separada.
- O rateio precisa ser recalculado até a confirmação de estoque.
- O v1 é Brasília-only: mototáxi e retirada; Correios entra na expansão.
- A loja adianta o frete de saída e recebe antes do despacho.
