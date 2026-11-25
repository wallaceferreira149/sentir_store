# Comissão transparente, com arredondamento reservado

A loja não compra e estoca: ela intermedeia. O cliente vê o custo de atacado no PDF do catálogo e paga uma comissão de 15% sobre ele, mais os fretes. Decidimos modelar a receita da loja como Comissão, não como margem; o preço do item é custo + comissão, arredondado para cima em R$ 0,90, e o frete de entrada rateado é somado depois, sem arredondamento. O excedente do arredondamento fica com a loja e não aparece como linha no recibo; o recibo mostra o Preço de Venda final e a informação de que inclui 15% de comissão.

## Consequences

- Relatórios separam GMV (valor que passa) de Receita (comissão).
- Custo e frete são repasse, não receita.
- A opacidade do arredondamento é uma exceção deliberada à transparência; o PDF mantém o custo visível.
- A loja segura dinheiro de terceiros e precisa de um ledger com “a repassar”.
