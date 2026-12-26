import java.util.Scanner;
import java.util.Locale;
import java.util.InputMismatchException;

public class Main {

    public static void main(String[] args) {

        try (Scanner scan = new Scanner(System.in)) {

            scan.useLocale(Locale.forLanguageTag("pt-BR"));

            System.out.println("========== CADASTRO ==========");

            System.out.print("Digite seu nome: ");
            String nome = scan.nextLine();

            System.out.print("Digite sua idade: ");
            int idade = scan.nextInt();
            scan.nextLine();

            System.out.print("Digite seu CPF: ");
            String cpf;

            while (true) {

                System.out.print("Digite seu CPF: ");
                cpf = scan.nextLine().trim();

                if (User.validarCpf(cpf)) {
                    System.out.println("CPF válido!");
                    break;
                }

                System.out.println("CPF inválido. Tente novamente.");
            }

            System.out.print("Digite o depósito inicial: R$ ");
            double depositoInicial = scan.nextDouble();

            var conta = new BankAccount(depositoInicial);
            var user = new User(nome, idade, cpf, conta);

            System.out.println("Cadastro realizado com sucesso!");
            System.out.println("Bem-vindo, " + user.getName());
            System.out.printf("Saldo inicial: R$ %.2f%n",
                    user.getBankAccount().getSaldo());

        } catch (InputMismatchException e) {
            System.out.println("Valor numérico inválido.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}