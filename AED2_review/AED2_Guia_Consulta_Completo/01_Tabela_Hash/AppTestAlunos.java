import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class AppTestAlunos {

    static String nomeArquivoDados;
    static Scanner teclado;
    static TabelaHashCustomizada<Integer, Aluno> alunosCadastrados;
    static int[] matriculasDoArquivo;

    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    static void cabecalho() {
        System.out.println("AEDs II CONTROLE ACADÊMICO");
        System.out.println("==========================");
    }

    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {
        T valor;
        System.out.println(mensagem);
        try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException
                | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }

    static Aluno criarAluno(String linha) {
        String[] dados = linha.split(";");
        int matricula = Integer.parseInt(dados[0]);
        String nome = dados[1];
        double nota = Double.parseDouble(dados[2]);
        return new Aluno(matricula, nome, nota);
    }

    static TabelaHashCustomizada<Integer, Aluno> lerAlunos(String nomeArquivoDados, int capacidade) {
        Scanner arquivo = null;
        int numAlunos;
        Aluno aluno;
        TabelaHashCustomizada<Integer, Aluno> tabela;

        try {
            arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"));
            tabela = new TabelaHashCustomizada<>(capacidade);

            numAlunos = Integer.parseInt(arquivo.nextLine());
            matriculasDoArquivo = new int[numAlunos];

            for (int i = 0; i < numAlunos; i++) {
                aluno = criarAluno(arquivo.nextLine());
                matriculasDoArquivo[i] = aluno.getNumMatricula();
                try {
                    tabela.inserir(aluno.getNumMatricula(), aluno);
                } catch (IllegalArgumentException | IllegalStateException excecao) {
                    System.out.println("Aluno " + aluno.getNumMatricula() + " não inserido: " + excecao.getMessage());
                }
            }
        } catch (IOException excecaoArquivo) {
            tabela = null;
        } finally {
            if (arquivo != null)
                arquivo.close();
        }

        return tabela;
    }

    static boolean tabelaCriada() {
        if (alunosCadastrados == null) {
            System.out.println("A tabela de alunos ainda não foi criada. Utilize a opção 1.");
            return false;
        }
        return true;
    }

    static void carregarAlunos() {
        Integer capacidade;
        String nomeArquivo;

        cabecalho();
        System.out.println("Informe o nome do arquivo de dados (enter para " + nomeArquivoDados + "): ");
        nomeArquivo = teclado.nextLine().trim();
        if (nomeArquivo.isEmpty())
            nomeArquivo = nomeArquivoDados;

        capacidade = lerOpcao("Informe a capacidade da tabela hash: ", Integer.class);
        if (capacidade == null || capacidade < 1) {
            System.out.println("Capacidade inválida!");
            return;
        }

        alunosCadastrados = lerAlunos(nomeArquivo, capacidade);
        if (alunosCadastrados == null)
            System.out.println("Não foi possível ler o arquivo " + nomeArquivo);
        else
            System.out.println(alunosCadastrados.tamanho() + " alunos armazenados em uma tabela com "
                    + alunosCadastrados.getCapacidade() + " posições.");
    }

    static void cadastrarAluno() {
        int matricula, posicao;
        String nome;
        double nota;

        cabecalho();
        if (!tabelaCriada())
            return;

        try {
            System.out.print("Matrícula: ");
            matricula = Integer.parseInt(teclado.nextLine());
            System.out.print("Nome: ");
            nome = teclado.nextLine();
            System.out.print("Nota: ");
            nota = Double.parseDouble(teclado.nextLine());

            posicao = alunosCadastrados.inserir(matricula, new Aluno(matricula, nome, nota));
            System.out.println("Aluno armazenado na posição " + posicao + " da tabela.");
            System.out.println("Comparações: " + alunosCadastrados.getComparacoes()
                    + " | Tempo: " + alunosCadastrados.getTempo() + " ns");
        } catch (NumberFormatException excecao) {
            System.out.println("Dado inválido!");
        } catch (IllegalArgumentException | IllegalStateException excecao) {
            System.out.println(excecao.getMessage());
        }
    }

    static void pesquisarAluno() {
        Integer matricula;
        Aluno aluno;

        cabecalho();
        if (!tabelaCriada())
            return;

        matricula = lerOpcao("Informe a matrícula do aluno: ", Integer.class);
        if (matricula == null) {
            System.out.println("Matrícula inválida!");
            return;
        }

        try {
            aluno = alunosCadastrados.pesquisar(matricula);
            System.out.println(aluno);
        } catch (NoSuchElementException excecao) {
            System.out.println("Aluno não encontrado!");
        }
        System.out.println("Comparações: " + alunosCadastrados.getComparacoes()
                + " | Tempo: " + alunosCadastrados.getTempo() + " ns");
    }

    static void removerAluno() {
        Integer matricula;
        Aluno aluno;

        cabecalho();
        if (!tabelaCriada())
            return;

        matricula = lerOpcao("Informe a matrícula do aluno a ser removido: ", Integer.class);
        if (matricula == null) {
            System.out.println("Matrícula inválida!");
            return;
        }

        try {
            aluno = alunosCadastrados.remover(matricula);
            System.out.println("Aluno removido:\n" + aluno);
        } catch (NoSuchElementException excecao) {
            System.out.println("Aluno não encontrado!");
        }
        System.out.println("Comparações: " + alunosCadastrados.getComparacoes()
                + " | Tempo: " + alunosCadastrados.getTempo() + " ns");
    }

    static void exibirTabela() {
        cabecalho();
        if (tabelaCriada())
            System.out.println(alunosCadastrados.percorrer());
    }

    // --- OPÇÕES EXTRAS DE CONSULTA, FILTRO E ORDENAÇÃO ---

    static void exibirEstatisticas() {
        cabecalho();
        if (!tabelaCriada()) return;
        try {
            double media = alunosCadastrados.calcularMedia(Aluno::getNota);
            int aprovados = alunosCadastrados.contar(a -> a.getNota() >= 60.0);
            Aluno maior = alunosCadastrados.obterMaior(Aluno::getNota);
            Aluno menor = alunosCadastrados.obterMenor(Aluno::getNota);

            System.out.printf("Média da turma: %.2f%n", media);
            System.out.println("Aprovados (>= 60): " + aprovados + " de " + alunosCadastrados.tamanho());
            System.out.printf("Fator de carga: %.2f%%%n", alunosCadastrados.fatorDeCarga() * 100);
            System.out.println("Maior nota: " + maior);
            System.out.println("Menor nota: " + menor);
        } catch (IllegalStateException | NoSuchElementException e) {
            System.out.println(e.getMessage());
        }
    }

    static void filtrarPorNota() {
        cabecalho();
        if (!tabelaCriada()) return;
        Double min = lerOpcao("Informe a nota mínima para filtro: ", Double.class);
        if (min == null) {
            System.out.println("Valor inválido!");
            return;
        }
        TabelaHashCustomizada<Integer, Aluno> filtrados = alunosCadastrados.filtrar(a -> a.getNota() >= min);
        System.out.println("Encontrados: " + filtrados.tamanho());
        System.out.println(filtrados.percorrer());
    }

    static void listarOrdenadoPorNota() {
        cabecalho();
        if (!tabelaCriada()) return;
        Object[] ordenados = alunosCadastrados.exportarOrdenado(
            Comparator.comparingDouble(Aluno::getNota).reversed().thenComparing(Aluno::getNome)
        );
        for (Object obj : ordenados) {
            System.out.println(obj);
        }
    }

    static void redimensionarTabela() {
        cabecalho();
        if (!tabelaCriada()) return;
        Integer novaCap = lerOpcao("Nova capacidade da tabela: ", Integer.class);
        if (novaCap == null) return;
        try {
            alunosCadastrados.redimensionar(novaCap);
            System.out.println("Tabela redimensionada para " + novaCap + " posições.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    static int menu() {
        cabecalho();
        System.out.println("1 - Criar tabela e carregar alunos do arquivo");
        System.out.println("2 - Cadastrar novo aluno");
        System.out.println("3 - Pesquisar aluno por matrícula");
        System.out.println("4 - Remover aluno");
        System.out.println("5 - Exibir a tabela hash");
        System.out.println("6 - Estatísticas (Média, Maior/Menor nota, Fator de carga)");
        System.out.println("7 - Filtrar alunos por nota mínima");
        System.out.println("8 - Listar alunos ordenados por nota (decrescente)");
        System.out.println("9 - Redimensionar tabela hash (Rehash)");
        System.out.println("0 - Finalizar");

        Integer opcao = lerOpcao("Digite sua opção: ", Integer.class);
        return (opcao == null) ? -1 : opcao;
    }

    public static void main(String[] args) {
        teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        nomeArquivoDados = "alunos.txt";

        int opcao = -1;

        do {
            opcao = menu();
            switch (opcao) {
                case 1 -> carregarAlunos();
                case 2 -> cadastrarAluno();
                case 3 -> pesquisarAluno();
                case 4 -> removerAluno();
                case 5 -> exibirTabela();
                case 6 -> exibirEstatisticas();
                case 7 -> filtrarPorNota();
                case 8 -> listarOrdenadoPorNota();
                case 9 -> redimensionarTabela();
                case 0 -> System.out.println("FLW VLW OBG VLT SMP.");
            }
            pausa();
        } while (opcao != 0);

        teclado.close();
    }
}
