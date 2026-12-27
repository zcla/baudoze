# Fluxo de trabalho para alterações de código

- Antes de fazer alterações em código ou configuração, examine o contexto relevante e apresente um plano detalhado que identifique:
  - Todos os arquivos e classes que devem ser alterados.
  - Os métodos a criar ou modificar e a responsabilidade de cada um.
  - O fluxo de dados e de controle entre as partes afetadas.
  - Os testes ou outras validações a executar.
- Prefira a solução completa mais simples e mantenha as alterações pontuais. Evite código, abstrações, arquivos e configurações desnecessários.
- Não adicione dependências do Maven ao `pom.xml` a menos que sejam necessárias para atender ao pedido.
- Se uma nova dependência puder melhorar significativamente a solução, não edite o `pom.xml` ainda. Primeiro explique o benefício, compare alternativas de pacotes ou bibliotecas semelhantes (incluindo vantagens e desvantagens e, quando viável, a opção de não adicionar dependência) e aguarde a decisão explícita do usuário.
- Depois de apresentar o plano, pare e aguarde a confirmação explícita do usuário. Não edite arquivos nem execute outras ações que alterem o projeto antes dessa confirmação, mesmo que o pedido inicial já solicite uma implementação.
- Sempre apresente apenas um plano a princípio, e só o implemente após confirmação do usuário.
- Implemente somente o escopo confirmado. Se o escopo necessário mudar, apresente um plano atualizado e aguarde nova confirmação.
- Inspeções somente de leitura e planejamento são permitidos antes da confirmação.
- Nunca se preocupe com a interface para uso em celulares. O projeto será utilizado exclusivamente em computadores.
- Nunca use `var` para criar variáveis locais. Uso Java justamente porque é fortemente tipada.
