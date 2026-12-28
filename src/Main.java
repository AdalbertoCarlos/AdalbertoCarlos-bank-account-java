import java.io.EOFException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    public static void main(String[] args) {
        try (Scanner scan = new Scanner(System.in)) {
            User cliente = cadastrar(scan);
            System.out.println("Cadastro realizado com sucesso!");
            System.out.println("Bem-vindo, " + cliente.getName());
            System.out.printf(BRASIL, "Saldo inicial: R$ %.2f%n", cliente.getBankAccount().getSaldo());
            executarMenu(scan, cliente);
        } catch (EOFException e) {
            System.out.println("\nEntrada encerrada. Até logo!");
        }
    }

    private static String lerLinha(Scanner scan, String pergunta) throws EOFException {
        System.out.print(pergunta);
        if (!scan.hasNextLine()) {
            throw new EOFException();
        }
        return scan.nextLine().strip();
    }

    private static User cadastrar(Scanner scan) throws EOFException {
        System.out.println("========== CADASTRO ==========");

        String nome = lerLinha(scan, "Digite seu nome: ");
        while (!User.validarNome(nome)) {
            System.out.println("Nome inválido. Tente novamente.");
            nome = lerLinha(scan, "Digite seu nome: ");
        }

        int idade = lerIdade(scan);

        String cpf = lerLinha(scan, "Digite seu CPF: ");
        while (!User.validarCpf(cpf)) {
            System.out.println("CPF inválido. Tente novamente.");
            cpf = lerLinha(scan, "Digite seu CPF: ");
        }

        BigDecimal depositoInicial = lerValor(scan, "Depósito inicial", true);
        BankAccount conta = new BankAccount(depositoInicial);
        return new User(nome, idade, cpf, conta);
    }

    private static int lerIdade(Scanner scan) throws EOFException {
        while (true) {
            String texto = lerLinha(scan, "Digite sua idade: ");
            if (texto.matches("[0-9]{1,3}")) {
                int idade = Integer.parseInt(texto);
                if (User.validarIdade(idade)) {
                    return idade;
                }
            }
            System.out.println("Digite uma idade inteira entre 18 e 120 anos.");
        }
    }

    private static BigDecimal lerValor(Scanner scan, String operacao, boolean permiteZero)
            throws EOFException {
        while (true) {
            String texto = lerLinha(scan, operacao + ": R$ ");

            // Aceita 1000,50 ou 1.000,50 e verifica a linha inteira.
            if (!texto.matches("([0-9]+|[1-9][0-9]{0,2}(\\.[0-9]{3})++)(,[0-9]{1,2})?")) {
                System.out.println("Valor inválido. Use até duas casas decimais, como 25,90.");
                continue;
            }

            BigDecimal valor = new BigDecimal(texto.replace(".", "").replace(',', '.'));
            if (permiteZero || valor.signum() > 0) {
                return valor;
            }
            System.out.println("O valor da operação deve ser maior que zero.");
        }
    }

    private static void executarMenu(Scanner scan, User cliente) throws EOFException {
        BankAccount conta = cliente.getBankAccount();
        String opcao;
        do {
            System.out.println("""

                    ========== BANCO DIGITAL ==========
                    1 - Consultar saldo
                    2 - Consultar cheque especial
                    3 - Depositar dinheiro
                    4 - Sacar dinheiro
                    5 - Pagar boleto
                    6 - Verificar uso do cheque especial
                    7 - Consultar taxa pendente
                    8 - Consultar dados do cliente
                    0 - Encerrar programa
                    ===================================""");
            opcao = lerLinha(scan, "Escolha uma opção: ");

            try {
                switch (opcao) {
                    case "1" -> conta.consulta(1);
                    case "2" -> conta.consulta(2);
                    case "3" -> conta.deposito(lerValor(scan, "Valor do depósito", false));
                    case "4" -> conta.saque(lerValor(scan, "Valor do saque", false));
                    case "5" -> conta.pagarBoleto(lerValor(scan, "Valor do boleto", false));
                    case "6" -> {
                        if (conta.estaUsandoChequeEspecial()) {
                            System.out.printf(BRASIL, "Cheque especial em uso: R$ %.2f%n",
                                    conta.getSaldo().abs());
                        } else {
                            System.out.println("Você não está utilizando o cheque especial.");
                        }
                    }
                    case "7" -> System.out.printf(BRASIL, "Taxa pendente: R$ %.2f%n",
                            conta.getTaxaPendente());
                    case "8" -> {
                        System.out.println("Nome: " + cliente.getName());
                        System.out.println("Idade: " + cliente.getAge());
                        System.out.println("CPF: " + cliente.getCpf());
                        conta.consulta(1);
                        conta.consulta(2);
                    }
                    case "0" -> System.out.println("Programa encerrado com sucesso.");
                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } while (!opcao.equals("0"));
    }
}
