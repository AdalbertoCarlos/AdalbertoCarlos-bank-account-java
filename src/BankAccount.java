public class BankAccount {


    private double saldo;
    private double chequeEspecial;


    public BankAccount(double depositoInicial) {
        this.saldo = depositoInicial;

        if (depositoInicial <= 500) {
            this.chequeEspecial = 50;
        } else {
            this.chequeEspecial = depositoInicial / 2;
        }
    }

    public void deposito(double deposito) {
        if (deposito > 0) {
            saldo += deposito;
            System.out.printf("Saldo atualizado: R$ %.2f%n", saldo);
            System.out.printf("Limite do cheque especial: R$ %.2f%n", chequeEspecial);
        } else {
            System.out.println("O valor do depósito deve ser maior que zero.");
        }
    }

    public void consulta(int escolha){

        switch (escolha){


            case 1 :

                System.out.printf("Consultar Saldo : %.2f%n",getSaldo());
                break;

            case 2 :
                System.out.printf("Consultar Cheque Especial : %.2f%n",getChequeEspecial());
                break;

            default:

                System.out.println("Opção inválida");
        }
    }

    public double getSaldo() {
        return saldo;
    }

    public double getChequeEspecial() {
        return chequeEspecial;
    }
}
