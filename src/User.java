public class User {

    private String name;
    private int age;
    private String cpf;
    private BankAccount bankAccount;

    public User(String name, int age, String cpf, BankAccount bankAccount) {

        if (!validarCpf(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }

        this.name = name;
        this.age = age;
        this.cpf = cpf.replaceAll("[.-]", "");
        this.bankAccount = bankAccount;
    }

    public static boolean validarCpf(String cpf) {

        if (cpf == null) {
            return false;
        }

        // Verifica o formato do CPF
        if (!cpf.matches("\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            return false;
        }

        // Remove pontos e traço
        cpf = cpf.replaceAll("[.-]", "");

        // Verifica números repetidos
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        // Calcula o primeiro dígito verificador
        int soma = 0;

        for (int i = 0; i < 9; i++) {
            int numero = cpf.charAt(i) - '0';
            soma += numero * (10 - i);
        }

        int resto = soma % 11;
        int primeiroDigito = (resto < 2) ? 0 : 11 - resto;

        if (primeiroDigito != cpf.charAt(9) - '0') {
            return false;
        }

        // Calcula o segundo dígito verificador
        soma = 0;

        for (int i = 0; i < 10; i++) {
            int numero = cpf.charAt(i) - '0';
            soma += numero * (11 - i);
        }

        resto = soma % 11;
        int segundoDigito = (resto < 2) ? 0 : 11 - resto;

        return segundoDigito == cpf.charAt(10) - '0';
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCpf() {
        return cpf;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }
}