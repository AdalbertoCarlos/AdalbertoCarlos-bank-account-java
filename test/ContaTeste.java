import java.math.BigDecimal;

// Execute esta classe pelo método main. Não exige JUnit nem a opção -ea.
public class ContaTeste {

    private static int verificacoes;

    public static void main(String[] args) {
        limitesIniciais();
        centavosESaqueNoLimite();
        cobrancaDaTaxa();
        usoConsecutivo();
        fracaoDeCentavo();
        valoresInvalidos();
        cadastro();
        System.out.println("Verificações aprovadas: " + verificacoes);
    }

    private static void limitesIniciais() {
        BankAccount conta = new BankAccount(valor("500"));
        igual("Limite com R$ 500", "50", conta.getChequeEspecial());
        conta.deposito(valor("800"));
        igual("Limite após depósito", "50", conta.getChequeEspecial());
        estado(conta, "1300", "50", "0");

        BankAccount maior = new BankAccount(valor("500.01"));
        igual("Metade arredondada ao centavo", "250.01", maior.getChequeEspecial());
        maior.pagarBoleto(valor("750.02"));
        estado(maior, "-250.01", "0", "50");
    }

    private static void centavosESaqueNoLimite() {
        BankAccount centavos = new BankAccount(valor("0.30"));
        centavos.saque(valor("0.10"));
        centavos.pagarBoleto(valor("0.20"));
        estado(centavos, "0", "50", "0");

        BankAccount conta = new BankAccount(valor("14.01"));
        conta.saque(valor("64.01"));
        estado(conta, "-50", "0", "10");
        rejeita("Saque acima do limite", () -> conta.saque(valor("0.01")));
        rejeita("Boleto acima do limite", () -> conta.pagarBoleto(valor("0.01")));
        estado(conta, "-50", "0", "10");
    }

    private static void cobrancaDaTaxa() {
        BankAccount conta = new BankAccount(valor("20"));
        conta.saque(valor("60"));
        estado(conta, "-40", "10", "8");
        conta.deposito(valor("1"));
        estado(conta, "-39", "11", "8");

        // A cobrança integral espera até existir saldo próprio suficiente.
        conta.deposito(valor("39"));
        estado(conta, "0", "50", "8");
        conta.deposito(valor("7.99"));
        estado(conta, "7.99", "50", "8");
        conta.deposito(valor("0.01"));
        estado(conta, "0", "50", "0");
        conta.deposito(valor("10"));
        estado(conta, "10", "50", "0");
    }

    private static void usoConsecutivo() {
        BankAccount conta = new BankAccount(BigDecimal.ZERO);
        conta.pagarBoleto(valor("20"));
        estado(conta, "-20", "30", "4");
        conta.saque(valor("30"));
        estado(conta, "-50", "0", "10");
        conta.deposito(valor("70"));
        estado(conta, "10", "50", "0");
        conta.pagarBoleto(valor("10.03"));
        estado(conta, "-0.03", "49.97", "0.01");
    }

    private static void fracaoDeCentavo() {
        BankAccount conta = new BankAccount(BigDecimal.ZERO);
        for (int i = 0; i < 5; i++) {
            conta.saque(valor("0.01"));
        }
        estado(conta, "-0.05", "49.95", "0.01");
        conta.deposito(valor("0.06"));
        estado(conta, "0", "50", "0");
    }

    private static void valoresInvalidos() {
        BankAccount conta = new BankAccount(valor("100"));
        BigDecimal[] invalidos = {null, valor("-0.01"), valor("0.001"), BigDecimal.ZERO};
        for (BigDecimal valor : invalidos) {
            if (valor == null || valor.signum() != 0) {
                rejeita("Abertura com " + valor, () -> new BankAccount(valor));
            }
            rejeita("Depósito de " + valor, () -> conta.deposito(valor));
            rejeita("Saque de " + valor, () -> conta.saque(valor));
            rejeita("Boleto de " + valor, () -> conta.pagarBoleto(valor));
            estado(conta, "100", "50", "0");
        }
    }

    private static void cadastro() {
        BankAccount conta = new BankAccount(BigDecimal.ZERO);
        String cpf = "12345678909";
        User pessoa = new User("  Ana-Clara   D'Ávila  ", 18, "123.456.789-09", conta);
        verificar("Nome normalizado", "Ana-Clara D'Ávila".equals(pessoa.getName()));
        verificar("Idade mínima", pessoa.getAge() == 18);
        verificar("CPF sem máscara", cpf.equals(pessoa.getCpf()));
        verificar("Mesma conta", pessoa.getBankAccount() == conta);
        verificar("Idade máxima", User.validarIdade(120));
        verificar("CPF sem pontuação", User.validarCpf(cpf));
        verificar("CPF repetido", !User.validarCpf("11111111111"));
        verificar("CPF incompleto", !User.validarCpf("1234567890"));
        verificar("CPF longo", !User.validarCpf("123456789090"));
        verificar("Primeiro dígito incorreto", !User.validarCpf("12345678919"));
        verificar("Segundo dígito incorreto", !User.validarCpf("12345678900"));
        verificar("Nome com dígito", !User.validarNome("Ana1"));
        verificar("Nome com hífen duplicado", !User.validarNome("Ana--Clara"));
        rejeita("Nome vazio", () -> new User("  ", 20, cpf, conta));
        rejeita("Abaixo da idade mínima", () -> new User("Ana", 17, cpf, conta));
        rejeita("Acima da idade máxima", () -> new User("Ana", 121, cpf, conta));
        rejeita("CPF inválido", () -> new User("Ana", 20, "00000000000", conta));
        rejeita("Conta ausente", () -> new User("Ana", 20, cpf, null));
    }

    private static BigDecimal valor(String texto) {
        return new BigDecimal(texto);
    }

    private static void estado(BankAccount conta, String saldo, String disponivel, String taxa) {
        igual("Saldo", saldo, conta.getSaldo());
        igual("Limite disponível", disponivel, conta.getChequeEspecialDisponivel());
        igual("Taxa pendente", taxa, conta.getTaxaPendente());
        verificar("Uso do cheque especial com saldo " + saldo,
                conta.estaUsandoChequeEspecial() == (valor(saldo).signum() < 0));
    }

    private static void igual(String campo, String esperado, BigDecimal obtido) {
        verificar(campo + " esperado " + esperado + ", obtido " + obtido,
                valor(esperado).compareTo(obtido) == 0);
    }

    private static void rejeita(String caso, Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
            return;
        }
        throw new AssertionError(caso + " deveria ter sido rejeitado.");
    }

    private static void verificar(String caso, boolean resultado) {
        if (!resultado) {
            throw new AssertionError(caso);
        }
        verificacoes++;
    }
}
