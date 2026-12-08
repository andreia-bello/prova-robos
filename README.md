# Campeonato de Robôs - Atividade 3 (JDBC)

O campeonato de robôs agora salva os dados em um banco MySQL. Assim, quando o programa
é fechado e aberto de novo, os robôs continuam lá com energia, pontos e histórico.

## O que tem no projeto

- Robo, RoboOfensivo, RoboDefensivo, RoboEquilibrado: regras dos robôs e do combate.
- Conexao: abre a conexão com o banco.
- RoboDA`: todos os comandos SQL (inserir, buscar, listar, atualizar, excluir).
- Main: o menu.
- robo.sql: cria a tabela `robo`.
- lib: driver do MySQL (JDBC).

## Como configurar

1. Abrir o MySQL e rodar o script que cria a tabela:
   Ele cria o banco dw e a tabela robo.
2. No Conexao.java, conferir a linha da conexão. 
   ```java
   DriverManager.getConnection("jdbc:mysql://localhost:3306/banco", "usuario", "senha");
   ```

## Como demonstrar

1. No Main, cadastrar um robô de cada tipo (opção 1).
2. Tentar cadastrar de novo um código que já existe (é recusado).
3. Fazer um combate (opções 4 e 5) e listar para ver os valores mudando (opção 3).
4. Recuperar energia (opção 6).
5. Sair (opção 7), abrir o programa de novo e listar: os dados continuam.

## Como a solução funciona

**Encapsulamento.** Os atributos do Robo são private e não existem setters. O DAO só lê os dados pelos getters e para criar um robô
vindo do banco, usa um construtor que recebe todos os dados e valida de novo.

**Reconstrução das subclasses.** A tabela tem uma coluna tipo (Ofensivo, Defensivo
ou Equilibrado). Ao ler uma linha, o RoboDAO usa um if/else nesse texto para
criar RoboOfensivo, RoboDefensivo ou RoboEquilibrado, já com energia, pontos e
histórico que estavam salvos. 

**Consistência entre objetos e banco.**
- No cadastro, o objeto é validado e o código é conferido antes do `INSERT`.
- A mensagem de sucesso só aparece depois que o banco gravou.
- No combate, os dois robôs são gravados numa transação: se um `UPDATE` falhar, o
  `rollback` desfaz tudo e nenhum dos dois fica alterado.
- Depois de uma falha, os objetos da memória são descartados, e o próximo comando carrega tudo de novo do banco.
- A recuperação de energia só grava se a regra for válida.
- O banco tem chave primária 
