import java.text.Normalizer;

public class User {

    private final String name;
    private final int age;
    private final String cpf;
    private final BankAccount bankAccount;

    public User(String name, int age, String cpf, BankAccount bankAccount) {
        if (!validarNome(name)) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        if (!validarIdade(age)) {
            throw new IllegalArgumentException("A idade deve estar entre 18 e 120 anos.");
        }
        if (!validarCpf(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        if (bankAccount == null) {
            throw new IllegalArgumentException("Informe uma conta bancária.");
        }

        this.name = normalizarNome(name);
        this.age = age;
        this.cpf = somenteDigitosCpf(cpf);
        this.bankAccount = bankAccount;
    }

    private static String normalizarNome(String nome) {
        String texto = Normalizer.normalize(nome, Normalizer.Form.NFC);
        return texto.replaceAll("(?U)\\s+", " ").strip();
    }

    public static boolean validarNome(String nome) {
        return nome != null && normalizarNome(nome).matches("\\p{L}++(?:[ '’-]\\p{L}++)*+");
    }

    public static boolean validarIdade(int idade) {
        return idade >= 18 && idade <= 120;
    }

    public static boolean validarCpf(String cpf) {
        if (cpf == null || !cpf.strip().matches("\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            return false;
        }

        String digitos = somenteDigitosCpf(cpf);
        if (digitos.matches("(\\d)\\1{10}")) {
            return false;
        }

        return calcularDigito(digitos, 9) == digitos.charAt(9) - '0'
                && calcularDigito(digitos, 10) == digitos.charAt(10) - '0';
    }

    private static String somenteDigitosCpf(String cpf) {
        return cpf.strip().replace(".", "").replace("-", "");
    }

    private static int calcularDigito(String digitos, int quantidade) {
        // No primeiro cálculo os pesos vão de 10 a 2. No segundo, de 11 a 2.
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            int numero = digitos.charAt(i) - '0';
            soma += numero * (quantidade + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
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
