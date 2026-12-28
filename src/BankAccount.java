import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class BankAccount {

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal FAIXA_INICIAL = new BigDecimal("500.00");
    private static final BigDecimal LIMITE_FIXO = new BigDecimal("50.00");
    private static final BigDecimal PERCENTUAL_LIMITE = new BigDecimal("0.50");
    private static final BigDecimal PERCENTUAL_TAXA = new BigDecimal("0.20");

    private BigDecimal saldo;
    private final BigDecimal chequeEspecial;
    private BigDecimal taxaAcumulada = ZERO;

    public BankAccount(BigDecimal depositoInicial) {
        saldo = validarValor(depositoInicial, true);

        if (saldo.compareTo(FAIXA_INICIAL) <= 0) {
            chequeEspecial = LIMITE_FIXO;
        } else {
            chequeEspecial = saldo.multiply(PERCENTUAL_LIMITE)
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    private static BigDecimal validarValor(BigDecimal valor, boolean permiteZero) {
        if (valor == null || valor.scale() > 2) {
            throw new IllegalArgumentException("Informe um valor com até duas casas decimais.");
        }
        if (valor.signum() < 0 || (!permiteZero && valor.signum() == 0)) {
            throw new IllegalArgumentException(permiteZero
                    ? "O depósito inicial não pode ser negativo."
                    : "O valor da operação deve ser maior que zero.");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }

    public void deposito(BigDecimal valor) {
        saldo = saldo.add(validarValor(valor, false));
        cobrarTaxaSePossivel();

        System.out.printf(BRASIL, "Saldo atualizado: R$ %.2f%n", saldo);
        System.out.printf(BRASIL, "Limite do cheque especial: R$ %.2f%n", chequeEspecial);
    }

    private void cobrarTaxaSePossivel() {
        BigDecimal taxaPendente = getTaxaPendente();
        if (taxaPendente.signum() == 0) {
            return;
        }

        // O limite de crédito não financia o pagamento da própria taxa.
        if (saldo.compareTo(taxaPendente) < 0) {
            System.out.printf(BRASIL, "Taxa pendente: R$ %.2f%n", taxaPendente);
            return;
        }

        saldo = saldo.subtract(taxaPendente);
        System.out.printf(BRASIL, "Taxa de R$ %.2f cobrada.%n", taxaPendente);
        taxaAcumulada = ZERO;
    }

    public void consulta(int escolha) {
        switch (escolha) {
            case 1:
                System.out.printf(BRASIL, "Saldo atual: R$ %.2f%n", saldo);
                break;
            case 2:
                System.out.printf(BRASIL, "Limite do cheque especial: R$ %.2f%n", chequeEspecial);
                System.out.printf(BRASIL, "Cheque especial disponível: R$ %.2f%n",
                        getChequeEspecialDisponivel());
                break;
            default:
                throw new IllegalArgumentException("Opção de consulta inválida.");
        }
    }

    public void saque(BigDecimal valor) {
        debitar(valor, "Saque de R$ %.2f realizado com sucesso.%n");
    }

    public void pagarBoleto(BigDecimal valor) {
        debitar(valor, "Boleto de R$ %.2f pago com sucesso.%n");
    }

    private void debitar(BigDecimal valor, String mensagem) {
        BigDecimal debito = validarValor(valor, false);
        BigDecimal novoSaldo = saldo.subtract(debito);

        if (novoSaldo.compareTo(chequeEspecial.negate()) < 0) {
            throw new IllegalArgumentException("Saldo e limite do cheque especial insuficientes.");
        }

        // Apenas a parcela que aumenta a dívida gera uma nova taxa.
        BigDecimal usoAnterior = saldo.negate().max(ZERO);
        BigDecimal usoAtual = novoSaldo.negate().max(ZERO);
        BigDecimal novoUso = usoAtual.subtract(usoAnterior);
        // Guarde as frações de centavo até a cobrança, mesmo em saques pequenos.
        saldo = novoSaldo;
        taxaAcumulada = taxaAcumulada.add(novoUso.multiply(PERCENTUAL_TAXA));

        System.out.printf(BRASIL, mensagem, debito);
        System.out.printf(BRASIL, "Saldo atual: R$ %.2f%n", saldo);
        if (estaUsandoChequeEspecial()) {
            System.out.printf(BRASIL, "Cheque especial utilizado: R$ %.2f%n", usoAtual);
        }
        if (getTaxaPendente().signum() > 0) {
            System.out.printf(BRASIL, "Taxa pendente: R$ %.2f%n", getTaxaPendente());
        }
    }

    public boolean estaUsandoChequeEspecial() {
        return saldo.signum() < 0;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public BigDecimal getChequeEspecial() {
        return chequeEspecial;
    }

    public BigDecimal getChequeEspecialDisponivel() {
        return chequeEspecial.add(saldo.min(ZERO));
    }

    public BigDecimal getTaxaPendente() {
        return taxaAcumulada.setScale(2, RoundingMode.HALF_UP);
    }
}
