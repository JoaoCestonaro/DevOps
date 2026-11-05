# Atividade prática — Tema 8: Validação de quantidade de produtos

## Objetivo

Implementar as validações descritas para o tema 8 do enunciado: impedir quantidades negativas, valores inválidos e inconsistências no estoque de produtos.

## Situação encontrada

O cadastro de produtos não mantinha quantidade disponível. O serviço que gravava pedidos aceitava a quantidade recebida sem conferir estoque ou validar valores positivos. Além disso, a vitrine do usuário comum não correspondia aos campos atuais da entidade Produto e não tinha acesso às rotas necessárias para visualizar e solicitar produtos.

## Implementação

- Adicionado o campo `quantidadeDisponivel` à entidade Produto, com valor inicial zero e persistência obrigatória. Com `spring.jpa.hibernate.ddl-auto=update`, o Hibernate cria a coluna na próxima inicialização; produtos antigos passam a iniciar com estoque zero.
- Incluído campo inteiro não negativo no formulário de cadastro/edição e coluna de estoque na listagem administrativa. O serviço rejeita preço nulo, não finito ou menor/igual a zero e quantidade vazia ou negativa.
- A vitrine passa a mostrar descrição, preço, imagem e quantidade/unidade disponível. Produtos sem estoque não podem ser adicionados. O carrinho limita cada item ao estoque exibido e informa quando a quantidade excede o disponível.
- O serviço de pedido valida itens, IDs e quantidades positivas, agrega quantidades repetidas do mesmo produto, bloqueia cada produto no banco durante a transação, verifica o estoque e só então baixa as quantidades. O bloqueio pessimista evita que dois pedidos simultâneos aprovem juntos mais unidades do que existem.
- Erros de estoque ou dados inválidos retornam HTTP 400 com mensagem. A interface apresenta a mensagem retornada.
- Após login, `ROLE_ADMIN` continua direcionado para `/home` e `ROLE_USER` para `/homecliente`. O usuário pode consultar catálogo/imagens e enviar pedidos; cadastro, edição e exclusão do catálogo continuam restritos ao administrador. A criação de pedido do cliente associa o pedido ao aluno encontrado pelo e-mail da conta.

## Cenários de validação previstos

| Cenário | Resultado esperado |
| --- | --- |
| Salvar produto com estoque zero ou positivo | Cadastro permitido |
| Informar quantidade negativa ou ausente | Cadastro rejeitado |
| Informar preço nulo, inválido ou não positivo | Cadastro rejeitado |
| Adicionar mais unidades que o estoque ao carrinho | Operação impedida na interface |
| Enviar pedido com quantidade zero/negativa ou produto inexistente | HTTP 400, pedido não gravado |
| Enviar pedido acima do estoque | HTTP 400, estoque e pedido sem alteração |
| Enviar pedido válido | Pedido persistido e estoque baixado pela quantidade total |
| Dois pedidos simultâneos disputarem o saldo restante | Bloqueio e revalidação preservam estoque não negativo |
| Usuário comum tentar acessar rotas de manutenção de produto | Acesso negado |

## Arquivos principais

- `src/main/java/br/com/fatecads/fatecads/entity/Produto.java`
- `src/main/java/br/com/fatecads/fatecads/service/ProdutoService.java`
- `src/main/java/br/com/fatecads/fatecads/service/PedidoService.java`
- `src/main/java/br/com/fatecads/fatecads/controller/PedidoController.java`
- `src/main/java/br/com/fatecads/fatecads/security/SecurityConfig.java`
- `src/main/resources/homecliente.html`

## Observação sobre testes

Este documento registra os cenários e o comportamento implementado. A execução automatizada da suíte de testes não faz parte deste trabalho; o fluxo depende também de PostgreSQL configurado conforme `application.properties`.
