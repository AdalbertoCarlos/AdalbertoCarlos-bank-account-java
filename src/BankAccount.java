public class BankAccount {

    private double saldo;
    private double chequeEspecial;
    private double taxaPendente;

    public BankAccount(double depositoInicial) {
        if (depositoInicial < 0) {
            throw new IllegalArgumentException(
                    "O depósito inicial não pode ser negativo."
            );
        }

        this.saldo = depositoInicial;

        if (depositoInicial <= 500) {
            this.chequeEspecial = 50;
        } else {
            this.chequeEspecial = depositoInicial / 2;
        }
    }

    public void deposito(double valor) {
        if (valor <= 0) {
            System.out.println("O valor do depósito deve ser maior que zero.");
            return;
        }

        saldo += valor;
        cobrarTaxaSePossivel();

        System.out.printf("Saldo atualizado: R$ %.2f%n", saldo);
        System.out.printf("Limite do cheque especial: R$ %.2f%n", chequeEspecial);
    }

    public void consulta(int escolha) {
        switch (escolha) {
            case 1:
                System.out.printf("Saldo atual: R$ %.2f%n", saldo);
                break;

            case 2:
                System.out.printf("Limite do cheque especial: R$ %.2f%n",
                        chequeEspecial);
                break;

            default:
                System.out.println("Opção inválida.");
        }
    }

    public void saque(double valor) {
        if (valor <= 0) {
            System.out.println("O valor do saque deve ser maior que zero.");
            return;
        }

        realizarPagamento(valor, "Saque");
    }

    public void pagarBoleto(double valor) {
        if (valor <= 0) {
            System.out.println("O valor do boleto deve ser maior que zero.");
            return;
        }

        realizarPagamento(valor, "Boleto");
    }

    private void realizarPagamento(double valor, String tipo) {
        double saldoAnterior = saldo;
        double novoSaldo = saldo - valor;

        if (novoSaldo < -chequeEspecial) {
            System.out.println("Saldo e limite do cheque especial insuficientes.");
            return;
        }

        saldo = novoSaldo;

        // Calcula a taxa sobre o novo valor usado do cheque especial.
        double usoAnterior = Math.max(0, -saldoAnterior);
        double usoAtual = Math.max(0, -saldo);
        double novoUso = usoAtual - usoAnterior;

        if (novoUso > 0) {
            taxaPendente += novoUso * 0.20;
        }

        System.out.printf("%s de R$ %.2f realizado com sucesso.%n", tipo, valor);
        System.out.printf("Saldo atual: R$ %.2f%n", saldo);

        if (estaUsandoChequeEspecial()) {
            System.out.printf("Cheque especial utilizado: R$ %.2f%n",
                    Math.abs(saldo));
        }

        if (taxaPendente > 0) {
            System.out.printf("Taxa pendente: R$ %.2f%n", taxaPendente);
        }
    }

    private void cobrarTaxaSePossivel() {
        if (taxaPendente == 0) {
            return;
        }

        double saldoDepoisDaTaxa = saldo - taxaPendente;

        if (saldoDepoisDaTaxa >= -chequeEspecial) {
            System.out.printf("Taxa de R$ %.2f cobrada.%n", taxaPendente);
            saldo = saldoDepoisDaTaxa;
            taxaPendente = 0;
        } else {
            System.out.println(
                    "A taxa ainda não foi cobrada: não há saldo suficiente "
                            + "sem ultrapassar o limite do cheque especial."
            );
        }
    }

    public boolean estaUsandoChequeEspecial() {
        return saldo < 0;
    }

    public double getSaldo() {
        return saldo;
    }

    public double getChequeEspecial() {
        return chequeEspecial;
    }

    public double getTaxaPendente() {
        return taxaPendente;
    }
}