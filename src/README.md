# 🐾 Bathing Machine - Java

Sistema de gerenciamento de uma máquina de banho para
pet shop, desenvolvido em Java com aplicação dos
conceitos de Programação Orientada a Objetos (POO).

## 📋 Sobre o projeto

O sistema permite controlar o banho dos pets,
o abastecimento dos reservatórios de água e shampoo,
a ocupação e a limpeza da máquina.

A interação com o usuário é realizada por meio de
um menu interativo no terminal.

## 🚀 Funcionalidades

- Colocar pet na máquina.
- Retirar pet da máquina.
- Realizar banho.
- Abastecer o reservatório de água.
- Abastecer o reservatório de shampoo.
- Consultar os níveis dos reservatórios.
- Verificar a presença de um pet.
- Realizar a limpeza da máquina.
- Validar as operações conforme as regras de negócio.

## 📏 Regras de negócio

| Descrição | Valor |
|---|---:|
| Capacidade simultânea | 1 pet |
| Capacidade de água | 30 litros |
| Capacidade de shampoo | 10 litros |
| Consumo de água por banho | 10 litros |
| Consumo de shampoo por banho | 2 litros |
| Consumo de água por limpeza | 3 litros |
| Consumo de shampoo por limpeza | 1 litro |
| Abastecimento por operação | 2 litros |

Caso um pet seja retirado sem tomar banho, a máquina
deverá ser limpa antes de receber outro pet.

## 🛠️ Tecnologias utilizadas

- Java
- Programação Orientada a Objetos (POO)
- IntelliJ IDEA
- Git
- GitHub

## 🧠 Conceitos aplicados

- Classes e objetos.
- Encapsulamento.
- Atributos e métodos.
- Constantes (`static final`).
- Estruturas condicionais.
- Estruturas de repetição.
- Estrutura `switch`.
- Operadores lógicos e aritméticos.
- Reutilização de métodos.
- Validação de regras de negócio.
- Tratamento de entradas inválidas.

## 📂 Estrutura do projeto

```text
Bathing_Machine/
├── src/
│   ├── Main.java
│   └── BankAccount.java
└── README.md
```

## 💻 Como executar

Clone o repositório:

```bash
git clone https://github.com/AdalbertoCarlos/Bathing_Machine.git
```

Acesse o diretório:

```bash
cd Bathing_Machine
```

Compile o projeto:

```bash
javac -encoding UTF-8 -d out src/*.java
```

Execute a aplicação:

```bash
java -cp out Main
```

## 🖥️ Menu da aplicação

```text
========== PET SHOP ==========

1 - Colocar pet na máquina
2 - Retirar pet da máquina
3 - Dar banho no pet
4 - Abastecer água
5 - Abastecer shampoo
6 - Verificar nível de água
7 - Verificar nível de shampoo
8 - Verificar presença do pet
9 - Limpar máquina
0 - Sair

==============================
```

## 🎯 Objetivo do projeto

Aprimorar os conhecimentos em Java, lógica de
programação e orientação a objetos, aplicando boas
práticas de desenvolvimento, organização de código
e implementação de regras de negócio.

## 👨‍💻 Autor

Adalberto Carlos de Oliveira Junior

GitHub: https://github.com/AdalbertoCarlos

## 📌 Status do projeto

Implementação concluída.