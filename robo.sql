/*
Crie uma tabela `robo` para armazenar os atributos comuns dos participantes: código, nome, ataque, defesa, energia, vitórias, derrotas, empates e pontos.
Acrescente uma coluna para identificar o tipo de robô: ofensivo, defensivo ou equilibrado. Utilize o código como chave primária e defina restrições para i
mpedir códigos duplicados, campos obrigatórios vazios ou nulos e valores incompatíveis com as regras do sistema.
Os atributos específicos de comportamento continuarão implementados nas subclasses. Não é necessário criar uma tabela para cada subclasse.
*/

CREATE DATABASE IF NOT EXISTS dw;

USE dw;

CREATE TABLE IF NOT EXISTS robo (
    codigo INT NOT NULL,
    nome VARCHAR(50)  NOT NULL,
    tipo VARCHAR(11)  NOT NULL,
    ataque INT NOT NULL,
    defesa INT NOT NULL,
    energia INT  NOT NULL DEFAULT 100,
    vitorias INT NOT NULL DEFAULT 0,
    derrotas INT NOT NULL DEFAULT 0,
    empates INT NOT NULL DEFAULT 0,
    pontos  INT  NOT NULL DEFAULT 0,
    CONSTRAINT pk_robo PRIMARY KEY (codigo)
);

