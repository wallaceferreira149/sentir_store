# Peça cadastrada sob demanda

Os catálogos das fabricantes têm dezenas ou centenas de peças e o cadastro prévio de todas elas custaria mais do que o retorno no v1. Decidimos que a Peça nasce na primeira seleção de uma cliente, com código, tamanho, cor e categoria; o lojista informa o custo de atacado e pode anexar uma foto. O código é único por catálogo e as seleções seguintes reutilizam a peça por autocomplete. O PDF do catálogo continua sendo a fonte de verdade para fotos e preços.

## Consequences

- Não existe catálogo de produtos completo no v1; a base cresce com o uso.
- A qualidade dos dados depende da revisão do lojista antes da confirmação.
- Busca, autocomplete e deduplicação por código+tamanho+cor passam a ser partes centrais da UX.
