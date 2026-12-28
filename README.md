# Conta bancária em Java

Simulador de terminal para cadastrar um cliente, consultar saldo e limite,
depositar, sacar e pagar boletos. Os dados ficam em memória até o encerramento.

## Execução

Use um JDK 17 ou superior. No IntelliJ, marque `src` como pasta de código-fonte
e execute o método `main` de `Main.java`. Pelo terminal, na raiz do projeto, rode

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Primeiro acesso

Use dados fictícios. Para reproduzir o exemplo abaixo, digite um valor por
linha na ordem solicitada pelo programa.

| Campo | Exemplo | Regra |
| --- | --- | --- |
| Nome | `Ana` | Aceita letras, espaços, hífens e apóstrofos. |
| Idade | `25` | Número inteiro de 18 a 120 anos. |
| CPF | `12345678909` | Aceita 11 dígitos ou o formato `123.456.789-09`. |
| Depósito inicial | `20,00` | Pode ser zero. |

O programa verifica o formato e os dígitos verificadores do CPF sem consultar
cadastros externos. Informe os valores em reais, sem o símbolo de moeda, com
até duas casas decimais, como `25,90` ou `1.000,00`. Depois da abertura,
depósitos, saques e pagamentos devem ter valor positivo.

## Menu

| Opção | Ação |
| --- | --- |
| `1` | Consultar o saldo |
| `2` | Consultar o limite total e o valor disponível do cheque especial |
| `3` | Depositar dinheiro |
| `4` | Sacar dinheiro |
| `5` | Simular o pagamento de um boleto pelo valor |
| `6` | Verificar quanto do cheque especial está em uso |
| `7` | Consultar a taxa pendente |
| `8` | Consultar dados do cliente, saldo e limite |
| `0` | Encerrar o programa |

## Como funciona o cheque especial

O depósito inicial define o limite da conta. Depósitos posteriores não alteram
esse limite. Se um saque ou pagamento ultrapassar o limite e o saldo próprio
disponíveis, o programa recusa a operação e mantém o saldo.

- O limite é de R$ 50,00 para abertura até R$ 500,00. Acima disso, vale
  metade do depósito inicial, arredondada para centavos com `HALF_UP`.
- A conta cobra 20% apenas sobre o aumento da dívida em cada saque ou boleto.
  As frações de centavo são acumuladas e o valor a pagar é arredondado
  com `HALF_UP`. Um depósito só quita a taxa quando há saldo próprio para
  pagá-la por inteiro depois de cobrir a dívida.

### Exemplo de saque e quitação

Com R$ 20,00 na conta, um saque de R$ 60,00 usa R$ 40,00 do cheque
especial. A taxa de 20% sobre esses R$ 40,00 fica em R$ 8,00.

| Operação | Saldo após a operação | Limite disponível | Taxa pendente |
| --- | ---: | ---: | ---: |
| Abertura com R$ 20,00 | R$ 20,00 | R$ 50,00 | R$ 0,00 |
| Saque de R$ 60,00 (opção 4) | −R$ 40,00 | R$ 10,00 | R$ 8,00 |
| Depósito de R$ 1,00 (opção 3) | −R$ 39,00 | R$ 11,00 | R$ 8,00 |
| Depósito de R$ 47,00 (opção 3) | R$ 0,00 | R$ 50,00 | R$ 0,00 |

O último depósito cobre os R$ 39,00 de dívida e os R$ 8,00 da taxa.

## Testes

Execute na raiz do projeto, sem bibliotecas externas.

```sh
javac -encoding UTF-8 -d out src/*.java test/*.java
java -cp out ContaTeste
java -cp out MenuTeste
```

`ContaTeste` verifica cadastro, limites, precisão em centavos e taxas.
`MenuTeste` simula o cadastro e todas as opções do menu, incluindo entradas
inválidas e interrupção da leitura.
