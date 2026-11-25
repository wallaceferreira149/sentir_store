# Loja desde já, sem tenant no v1

O v1 atende uma loja, mas o produto deve virar SaaS depois. Decidimos criar a entidade Loja com uma única linha e `loja_id` em todas as tabelas da loja, com usuários Lojista vinculados a ela; não há resolução de tenant, middleware ou cobrança no v1. O Admin é único e gerencia o sistema.

## Consequences

- A migração para SaaS fica barata: os dados já estão separados por loja.
- Há um pequeno custo de modelagem agora, sem a complexidade de tenancy.
- O Admin é uma figura de plataforma; o Lojista é o usuário da loja.
