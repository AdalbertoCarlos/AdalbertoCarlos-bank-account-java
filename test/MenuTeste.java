import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class MenuTeste {
    private static final String CADASTRO = "Ana\n25\n12345678909\n";
    private static int verificacoes;

    public static void main(String[] args) {
        String fluxo = executar(CADASTRO + "20\n1\n2\n3\n5\n4\n15\n5\n50\n6\n7\n8\n0\n");
        conferir(fluxo, "Saldo inicial: R$ 20,00", "Saldo atual: R$ 20,00",
                "Limite do cheque especial: R$ 50,00", "Saldo atualizado: R$ 25,00",
                "Saque de R$ 15,00 realizado", "Boleto de R$ 50,00 pago",
                "Cheque especial em uso: R$ 40,00", "Taxa pendente: R$ 8,00",
                "Nome: Ana", "Idade: 25", "CPF: 12345678909",
                "Cheque especial disponível: R$ 10,00", "Programa encerrado com sucesso.");

        String erros = executar("Ana2\nAna\n25 anos\n25\n11111111111\n123.456.789-09\n"
                + "-1\n1.000,50\n3 5\n3\n1e3\n10 20\nNaN\n0,001\n0\n0,50\n4\n9999\n1\n0\n");
        conferir(erros, "Nome inválido", "Digite uma idade inteira", "CPF inválido",
                "Saldo inicial: R$ 1000,50", "Opção inválida", "Saldo atualizado: R$ 1001,00",
                "Saldo e limite do cheque especial insuficientes.", "Saldo atual: R$ 1001,00",
                "Programa encerrado com sucesso.");

        String centavos = executar(CADASTRO + "0,30\n4\n0,10\n5\n0,20\n6\n7\n0\n");
        conferir(centavos, "Saldo atual: R$ 0,00", "Você não está utilizando o cheque especial.",
                "Taxa pendente: R$ 0,00");

        for (String fim : new String[]{"", "Ana\n", "Ana\n25\n", CADASTRO,
                CADASTRO + "0\n", CADASTRO + "0\n3\n"}) {
            conferir(executar(fim), "Entrada encerrada.");
        }
        System.out.println("Verificações de terminal aprovadas: " + verificacoes);
    }

    private static String executar(String entrada) {
        InputStream original = System.in;
        PrintStream saida = System.out;
        ByteArrayOutputStream captura = new ByteArrayOutputStream();
        try (PrintStream tela = new PrintStream(captura, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(entrada.getBytes(Charset.defaultCharset())));
            System.setOut(tela);
            Main.main(new String[0]);
        } finally {
            System.setIn(original);
            System.setOut(saida);
        }
        return captura.toString(StandardCharsets.UTF_8);
    }

    private static void conferir(String texto, String... mensagens) {
        int posicao = 0;
        for (String mensagem : mensagens) {
            int indice = texto.indexOf(mensagem, posicao);
            if (indice == -1) {
                throw new AssertionError("Mensagem ausente ou fora de ordem: " + mensagem);
            }
            verificacoes++;
            posicao = indice + mensagem.length();
        }
    }
}
