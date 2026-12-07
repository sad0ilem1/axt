import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Estratégia de tratamento de colisões (Tarefa 1):
 * Sondagem Linear (Linear Probing) com tratamento circular:
 * Quando a posição inicial h(k) = Math.abs(chave.hashCode()) % capacidade está ocupada,
 * examinam-se sequencialmente as posições (h(k) + i) % capacidade, para i = 0, 1, ..., capacidade - 1,
 * retornando ao início do vetor quando o índice ultrapassa (capacidade - 1).
 *
 * Alternativas caso solicitado na avaliação:
 * - Sondagem Quadrática: pos = (hashInicial + i * i) % this.capacidade
 * - Hash Duplo: int passo = 1 + (Math.abs(chave.hashCode()) % (this.capacidade - 1));
 *               pos = (hashInicial + i * passo) % this.capacidade
 */
public class TabelaHashCustomizada<K, V> implements IMapeamento<K, V> {

    private Entrada<K, V>[] tabela;
    private int capacidade;
    private int tamanho;
    private long comparacoes;
    private double tempo;
    private long inicio;

    // Sentinela ("lápide") para marcar posições removidas sem quebrar a cadeia de sondagem
    private final Entrada<K, V> REMOVIDO = new Entrada<>(null, null);

    @SuppressWarnings("unchecked")
    public TabelaHashCustomizada(int capacidade) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade da tabela deve ser maior que zero.");
        }
        this.capacidade = capacidade;
        this.tabela = (Entrada<K, V>[]) new Entrada[capacidade];
        this.tamanho = 0;
        this.comparacoes = 0;
        this.tempo = 0.0;
    }

    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode()) % this.capacidade;
    }

    private void iniciarMedicao() {
        this.comparacoes = 0;
        this.inicio = System.nanoTime();
    }

    private void finalizarMedicao() {
        this.tempo = System.nanoTime() - this.inicio;
    }

    /**
     * Tarefa 2: Insere uma nova Entrada<K, V> na tabela hash usando sondagem linear.
     */
    @Override
    public int inserir(K chave, V item) {
        if (chave == null || item == null) {
            throw new IllegalArgumentException("Chave e item não podem ser nulos.");
        }

        iniciarMedicao();

        int hashInicial = funcaoHash(chave);
        int primeiraPosicaoDisponivel = -1;

        for (int i = 0; i < this.capacidade; i++) {
            int pos = (hashInicial + i) % this.capacidade;
            this.comparacoes++;

            if (this.tabela[pos] == null) {
                if (primeiraPosicaoDisponivel == -1) {
                    primeiraPosicaoDisponivel = pos;
                }
                break;
            } else if (this.tabela[pos] == REMOVIDO) {
                if (primeiraPosicaoDisponivel == -1) {
                    primeiraPosicaoDisponivel = pos;
                }
            } else if (this.tabela[pos].getChave().equals(chave)) {
                finalizarMedicao();
                throw new IllegalArgumentException("A chave " + chave + " já está cadastrada na tabela.");
            }
        }

        if (primeiraPosicaoDisponivel == -1) {
            finalizarMedicao();
            throw new IllegalStateException("Não foi possível inserir: a tabela hash está cheia.");
        }

        this.tabela[primeiraPosicaoDisponivel] = new Entrada<>(chave, item);
        this.tamanho++;
        finalizarMedicao();
        return primeiraPosicaoDisponivel;
    }

    /**
     * Tarefa 3: Pesquisa um item pela chave seguindo a mesma sequência de tentativas da inserção.
     */
    @Override
    public V pesquisar(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula.");
        }

        iniciarMedicao();

        int hashInicial = funcaoHash(chave);

        for (int i = 0; i < this.capacidade; i++) {
            int pos = (hashInicial + i) % this.capacidade;
            this.comparacoes++;

            if (this.tabela[pos] == null) {
                break;
            }

            if (this.tabela[pos] != REMOVIDO && this.tabela[pos].getChave().equals(chave)) {
                finalizarMedicao();
                return this.tabela[pos].getValor();
            }
        }

        finalizarMedicao();
        throw new NoSuchElementException("Chave não encontrada na tabela hash.");
    }

    /**
     * Tarefa 4: Remove um item da tabela marcando sua posição com a sentinela REMOVIDO.
     * Decisão: atribuir null diretamente quebraria a cadeia de sondagem de chaves
     * deslocadas por colisão. Com a sentinela REMOVIDO, pesquisar() continua sondando
     * e inserir() pode reaproveitar o slot após verificar que a chave não é duplicada.
     */
    @Override
    public V remover(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula.");
        }

        iniciarMedicao();

        int hashInicial = funcaoHash(chave);

        for (int i = 0; i < this.capacidade; i++) {
            int pos = (hashInicial + i) % this.capacidade;
            this.comparacoes++;

            if (this.tabela[pos] == null) {
                break;
            }

            if (this.tabela[pos] != REMOVIDO && this.tabela[pos].getChave().equals(chave)) {
                V valorRemovido = this.tabela[pos].getValor();
                this.tabela[pos] = REMOVIDO;
                this.tamanho--;
                finalizarMedicao();
                return valorRemovido;
            }
        }

        finalizarMedicao();
        throw new NoSuchElementException("Chave não encontrada para remoção.");
    }

    @Override
    public int tamanho() {
        return this.tamanho;
    }

    public int getCapacidade() {
        return this.capacidade;
    }

    public boolean vazia() {
        return this.tamanho == 0;
    }

    @Override
    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.capacidade; i++) {
            sb.append("Posição ").append(i).append(": ");
            if (this.tabela[i] == null) {
                sb.append("[vazia]\n");
            } else if (this.tabela[i] == REMOVIDO) {
                sb.append("[removida]\n");
            } else {
                sb.append(this.tabela[i].toString()).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public long getComparacoes() {
        return this.comparacoes;
    }

    @Override
    public double getTempo() {
        return this.tempo;
    }

    // =========================================================================
    // MÉTODOS EXTRAS PROVÁVEIS PARA PROVA / ATIVIDADE AVALIATIVA
    // =========================================================================

    /**
     * Retorna o fator de carga atual da tabela (entre 0.0 e 1.0).
     */
    public double fatorDeCarga() {
        return (double) this.tamanho / this.capacidade;
    }

    /**
     * Redimensiona a tabela (Rehash) para novaCapacidade, limpando as lápides REMOVIDO.
     */
    @SuppressWarnings("unchecked")
    public void redimensionar(int novaCapacidade) {
        if (novaCapacidade <= this.tamanho) {
            throw new IllegalArgumentException("A nova capacidade deve ser maior que o tamanho atual.");
        }

        Entrada<K, V>[] tabelaAntiga = this.tabela;
        int capacidadeAntiga = this.capacidade;

        this.capacidade = novaCapacidade;
        this.tabela = (Entrada<K, V>[]) new Entrada[novaCapacidade];
        this.tamanho = 0;

        for (int i = 0; i < capacidadeAntiga; i++) {
            if (tabelaAntiga[i] != null && tabelaAntiga[i] != REMOVIDO) {
                this.inserir(tabelaAntiga[i].getChave(), tabelaAntiga[i].getValor());
            }
        }
    }

    /**
     * Atualiza o valor associado a uma chave já existente na tabela.
     */
    public void atualizar(K chave, V novoItem) {
        if (chave == null || novoItem == null) {
            throw new IllegalArgumentException("Chave e item não podem ser nulos.");
        }

        iniciarMedicao();
        int hashInicial = funcaoHash(chave);

        for (int i = 0; i < this.capacidade; i++) {
            int pos = (hashInicial + i) % this.capacidade;
            this.comparacoes++;

            if (this.tabela[pos] == null) {
                break;
            }
            if (this.tabela[pos] != REMOVIDO && this.tabela[pos].getChave().equals(chave)) {
                this.tabela[pos].setValor(novoItem);
                finalizarMedicao();
                return;
            }
        }

        finalizarMedicao();
        throw new NoSuchElementException("Chave não encontrada para atualização.");
    }

    /**
     * Verifica se a chave existe na tabela sem lançar exceção.
     */
    public boolean contemChave(K chave) {
        try {
            pesquisar(chave);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Retorna uma nova TabelaHashCustomizada contendo apenas os registros
     * cujo valor satisfaz o Predicate<V>.
     */
    public TabelaHashCustomizada<K, V> filtrar(Predicate<V> criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("O critério de filtro não pode ser nulo.");
        }

        TabelaHashCustomizada<K, V> filtrada = new TabelaHashCustomizada<>(this.capacidade);
        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                V valor = this.tabela[i].getValor();
                if (criterio.test(valor)) {
                    filtrada.inserir(this.tabela[i].getChave(), valor);
                }
            }
        }
        return filtrada;
    }

    /**
     * Conta quantos itens ativos na tabela satisfazem o predicado.
     */
    public int contar(Predicate<V> criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("O critério não pode ser nulo.");
        }

        int total = 0;
        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                if (criterio.test(this.tabela[i].getValor())) {
                    total++;
                }
            }
        }
        return total;
    }

    /**
     * Calcula a média de um atributo numérico extraído de todos os itens ativos.
     */
    public double calcularMedia(Function<V, Double> extrator) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (this.tamanho == 0) {
            throw new IllegalStateException("Não é possível calcular média de uma tabela vazia.");
        }

        double soma = 0.0;
        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                soma += extrator.apply(this.tabela[i].getValor());
            }
        }
        return soma / this.tamanho;
    }

    /**
     * Retorna o item com o maior valor extraído (ex.: aluno com maior nota).
     */
    public V obterMaior(Function<V, Double> extrator) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (this.tamanho == 0) {
            throw new NoSuchElementException("A tabela está vazia.");
        }

        V melhorItem = null;
        double maiorValor = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                V atual = this.tabela[i].getValor();
                double valorAtual = extrator.apply(atual);
                if (valorAtual > maiorValor) {
                    maiorValor = valorAtual;
                    melhorItem = atual;
                }
            }
        }
        return melhorItem;
    }

    /**
     * Retorna o item com o menor valor extraído (ex.: aluno com menor nota).
     */
    public V obterMenor(Function<V, Double> extrator) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (this.tamanho == 0) {
            throw new NoSuchElementException("A tabela está vazia.");
        }

        V menorItem = null;
        double menorValor = Double.POSITIVE_INFINITY;

        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                V atual = this.tabela[i].getValor();
                double valorAtual = extrator.apply(atual);
                if (valorAtual < menorValor) {
                    menorValor = valorAtual;
                    menorItem = atual;
                }
            }
        }
        return menorItem;
    }

    /**
     * Extrai todos os valores ativos da tabela para um vetor ordenado pelo Comparator informado.
     * Útil quando a prova pede: "Liste os elementos da tabela hash ordenados por nome ou nota".
     */
    @SuppressWarnings("unchecked")
    public V[] exportarOrdenado(Comparator<V> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("O comparador não pode ser nulo.");
        }

        V[] vetor = (V[]) new Object[this.tamanho];
        int idx = 0;
        for (int i = 0; i < this.capacidade; i++) {
            if (this.tabela[i] != null && this.tabela[i] != REMOVIDO) {
                vetor[idx++] = this.tabela[i].getValor();
            }
        }

        // Ordenação por inserção no vetor extraído
        for (int i = 1; i < vetor.length; i++) {
            V chave = vetor[i];
            int j = i - 1;
            while (j >= 0 && comparador.compare(vetor[j], chave) > 0) {
                vetor[j + 1] = vetor[j];
                j--;
            }
            vetor[j + 1] = chave;
        }

        return vetor;
    }
}
