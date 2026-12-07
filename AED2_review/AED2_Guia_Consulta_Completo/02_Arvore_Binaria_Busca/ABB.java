import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Implementação completa da Árvore Binária de Busca (ABB<K, V>)
 * contendo:
 * - Operações clássicas (inserir, pesquisar, remover, caminhamento em-ordem)
 * - Tarefas da Oficina Proj3c (obterSubconjuntoMaiores e obterMenor)
 * - Variações prováveis de prova (subconjuntoMenores, intervalo, obterMaior,
 *   filtrar com Predicate, média/soma com Function, altura, contagem de folhas)
 */
public class ABB<K, V> {

    private No<K, V> raiz;
    private Comparator<K> comparador;
    private int tamanho;
    private long comparacoes;
    private double tempo;
    private long inicio;

    @SuppressWarnings("unchecked")
    public ABB() {
        this((k1, k2) -> ((Comparable<K>) k1).compareTo(k2));
    }

    public ABB(Comparator<K> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("O comparador não pode ser nulo.");
        }
        this.raiz = null;
        this.comparador = comparador;
        this.tamanho = 0;
    }

    private void iniciarMedicao() {
        this.comparacoes = 0;
        this.inicio = System.nanoTime();
    }

    private void finalizarMedicao() {
        this.tempo = System.nanoTime() - this.inicio;
    }

    public boolean vazia() {
        return this.raiz == null;
    }

    public int tamanho() {
        return this.tamanho;
    }

    public long getComparacoes() {
        return this.comparacoes;
    }

    public double getTempo() {
        return this.tempo;
    }

    // =========================================================================
    // OPERAÇÕES BÁSICAS: INSERIR, PESQUISAR, REMOVER E PERCORRER
    // =========================================================================

    public int inserir(K chave, V item) {
        if (chave == null || item == null) {
            throw new IllegalArgumentException("Chave e item não podem ser nulos.");
        }
        iniciarMedicao();
        this.raiz = inserirRec(this.raiz, chave, item);
        this.tamanho++;
        finalizarMedicao();
        return this.tamanho;
    }

    private No<K, V> inserirRec(No<K, V> no, K chave, V item) {
        if (no == null) {
            return new No<>(chave, item);
        }
        this.comparacoes++;
        int cmp = this.comparador.compare(chave, no.getChave());
        if (cmp < 0) {
            no.setEsquerda(inserirRec(no.getEsquerda(), chave, item));
        } else if (cmp > 0) {
            no.setDireita(inserirRec(no.getDireita(), chave, item));
        } else {
            finalizarMedicao();
            throw new IllegalArgumentException("Chave duplicada na árvore: " + chave);
        }
        return no;
    }

    public V pesquisar(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula.");
        }
        iniciarMedicao();
        V resultado = pesquisarRec(this.raiz, chave);
        finalizarMedicao();
        if (resultado == null) {
            throw new NoSuchElementException("Item não encontrado na ABB para a chave: " + chave);
        }
        return resultado;
    }

    private V pesquisarRec(No<K, V> no, K chave) {
        if (no == null) {
            return null;
        }
        this.comparacoes++;
        int cmp = this.comparador.compare(chave, no.getChave());
        if (cmp == 0) {
            return no.getItem();
        } else if (cmp < 0) {
            return pesquisarRec(no.getEsquerda(), chave);
        } else {
            return pesquisarRec(no.getDireita(), chave);
        }
    }

    public V remover(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula.");
        }
        iniciarMedicao();
        V removido = pesquisarRec(this.raiz, chave);
        if (removido == null) {
            finalizarMedicao();
            throw new NoSuchElementException("Chave não encontrada para remoção: " + chave);
        }
        this.raiz = removerRec(this.raiz, chave);
        this.tamanho--;
        finalizarMedicao();
        return removido;
    }

    private No<K, V> removerRec(No<K, V> no, K chave) {
        if (no == null) return null;

        int cmp = this.comparador.compare(chave, no.getChave());
        if (cmp < 0) {
            no.setEsquerda(removerRec(no.getEsquerda(), chave));
        } else if (cmp > 0) {
            no.setDireita(removerRec(no.getDireita(), chave));
        } else {
            // Caso 1 e 2: folha ou apenas 1 filho
            if (no.getEsquerda() == null) return no.getDireita();
            if (no.getDireita() == null) return no.getEsquerda();

            // Caso 3: dois filhos -> substitui pelo sucessor em-ordem (menor da direita)
            No<K, V> sucessor = encontrarMenorNo(no.getDireita());
            no.setChave(sucessor.getChave());
            no.setItem(sucessor.getItem());
            no.setDireita(removerRec(no.getDireita(), sucessor.getChave()));
        }
        return no;
    }

    private No<K, V> encontrarMenorNo(No<K, V> no) {
        while (no.getEsquerda() != null) {
            no = no.getEsquerda();
        }
        return no;
    }

    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        percorrerEmOrdem(this.raiz, sb);
        return sb.toString();
    }

    private void percorrerEmOrdem(No<K, V> no, StringBuilder sb) {
        if (no != null) {
            percorrerEmOrdem(no.getEsquerda(), sb);
            sb.append(no.getItem()).append("\n");
            percorrerEmOrdem(no.getDireita(), sb);
        }
    }

    // =========================================================================
    // TAREFAS DA OFICINA PROJ3C (ABB)
    // =========================================================================

    /**
     * Tarefa 1: Retorna nova ABB contendo apenas itens com chave > chaveInformada.
     * Poda a subárvore esquerda sempre que no.getChave() <= chaveInformada.
     */
    public ABB<K, V> obterSubconjuntoMaiores(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave de referência não pode ser nula.");
        }
        return obterMaioresRec(this.raiz, chave);
    }

    private ABB<K, V> obterMaioresRec(No<K, V> no, K chave) {
        ABB<K, V> subArvore = new ABB<>(this.comparador);
        preencherMaioresRec(no, chave, subArvore);
        return subArvore;
    }

    private void preencherMaioresRec(No<K, V> no, K chave, ABB<K, V> destino) {
        if (no == null) {
            return;
        }
        int cmp = this.comparador.compare(no.getChave(), chave);
        if (cmp > 0) {
            destino.inserir(no.getChave(), no.getItem());
            preencherMaioresRec(no.getEsquerda(), chave, destino);
            preencherMaioresRec(no.getDireita(), chave, destino);
        } else {
            // Poda: toda a subárvore esquerda é menor ou igual a 'chave'
            preencherMaioresRec(no.getDireita(), chave, destino);
        }
    }

    /**
     * Tarefa 3: Retorna o item que produz o menor valor segundo a função extratora.
     * Visita ambos os lados pois a árvore é ordenada pela chave K, não por Double.
     */
    public V obterMenor(Function<V, Double> extrator) {
        if (vazia()) {
            throw new NoSuchElementException("A árvore está vazia.");
        }
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        return obterMenorRec(this.raiz, extrator);
    }

    public V obterMenorRec(No<K, V> no, Function<V, Double> extrator) {
        if (no == null) {
            return null;
        }

        V menorItem = no.getItem();
        double menorValor = extrator.apply(menorItem);

        V menorEsquerda = obterMenorRec(no.getEsquerda(), extrator);
        if (menorEsquerda != null) {
            double valorEsq = extrator.apply(menorEsquerda);
            if (valorEsq < menorValor) {
                menorItem = menorEsquerda;
                menorValor = valorEsq;
            }
        }

        V menorDireita = obterMenorRec(no.getDireita(), extrator);
        if (menorDireita != null) {
            double valorDir = extrator.apply(menorDireita);
            if (valorDir < menorValor) {
                menorItem = menorDireita;
            }
        }

        return menorItem;
    }

    // =========================================================================
    // VARIAÇÕES PROVÁVEIS PARA PROVA (SUBCONJUNTOS, FILTROS E EXTRAÇÕES)
    // =========================================================================

    /**
     * Retorna nova ABB com chaves estritamente menores que 'chave' (com poda à direita).
     */
    public ABB<K, V> obterSubconjuntoMenores(K chave) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave de referência não pode ser nula.");
        }
        ABB<K, V> subArvore = new ABB<>(this.comparador);
        preencherMenoresRec(this.raiz, chave, subArvore);
        return subArvore;
    }

    private void preencherMenoresRec(No<K, V> no, K chave, ABB<K, V> destino) {
        if (no == null) return;
        int cmp = this.comparador.compare(no.getChave(), chave);
        if (cmp < 0) {
            destino.inserir(no.getChave(), no.getItem());
            preencherMenoresRec(no.getEsquerda(), chave, destino);
            preencherMenoresRec(no.getDireita(), chave, destino);
        } else {
            // Poda: toda a subárvore direita é maior ou igual a 'chave'
            preencherMenoresRec(no.getEsquerda(), chave, destino);
        }
    }

    /**
     * Consulta por faixa [chaveInicio, chaveFim] (inclusivo) com dupla poda.
     */
    public ABB<K, V> obterSubconjuntoIntervalo(K chaveInicio, K chaveFim) {
        if (chaveInicio == null || chaveFim == null) {
            throw new IllegalArgumentException("As chaves do intervalo não podem ser nulas.");
        }
        if (this.comparador.compare(chaveInicio, chaveFim) > 0) {
            throw new IllegalArgumentException("A chave inicial não pode ser maior que a final.");
        }
        ABB<K, V> subArvore = new ABB<>(this.comparador);
        preencherIntervaloRec(this.raiz, chaveInicio, chaveFim, subArvore);
        return subArvore;
    }

    private void preencherIntervaloRec(No<K, V> no, K inicio, K fim, ABB<K, V> destino) {
        if (no == null) return;

        int cmpInicio = this.comparador.compare(no.getChave(), inicio);
        int cmpFim = this.comparador.compare(no.getChave(), fim);

        if (cmpInicio > 0) {
            preencherIntervaloRec(no.getEsquerda(), inicio, fim, destino);
        }
        if (cmpInicio >= 0 && cmpFim <= 0) {
            destino.inserir(no.getChave(), no.getItem());
        }
        if (cmpFim < 0) {
            preencherIntervaloRec(no.getDireita(), inicio, fim, destino);
        }
    }

    /**
     * Retorna o item com o maior valor segundo a função extratora (ex.: produto mais caro).
     */
    public V obterMaior(Function<V, Double> extrator) {
        if (vazia()) {
            throw new NoSuchElementException("A árvore está vazia.");
        }
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        return obterMaiorRec(this.raiz, extrator);
    }

    private V obterMaiorRec(No<K, V> no, Function<V, Double> extrator) {
        if (no == null) return null;

        V maiorItem = no.getItem();
        double maiorValor = extrator.apply(maiorItem);

        V maiorEsq = obterMaiorRec(no.getEsquerda(), extrator);
        if (maiorEsq != null && extrator.apply(maiorEsq) > maiorValor) {
            maiorItem = maiorEsq;
            maiorValor = extrator.apply(maiorEsq);
        }

        V maiorDir = obterMaiorRec(no.getDireita(), extrator);
        if (maiorDir != null && extrator.apply(maiorDir) > maiorValor) {
            maiorItem = maiorDir;
        }

        return maiorItem;
    }

    /**
     * Filtra os elementos da ABB usando Predicate<V> e retorna uma nova ABB.
     */
    public ABB<K, V> filtrar(Predicate<V> condicional) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }
        ABB<K, V> filtrada = new ABB<>(this.comparador);
        filtrarRec(this.raiz, condicional, filtrada);
        return filtrada;
    }

    private void filtrarRec(No<K, V> no, Predicate<V> condicional, ABB<K, V> destino) {
        if (no == null) return;
        filtrarRec(no.getEsquerda(), condicional, destino);
        if (condicional.test(no.getItem())) {
            destino.inserir(no.getChave(), no.getItem());
        }
        filtrarRec(no.getDireita(), condicional, destino);
    }

    /**
     * Exporta todos os itens da ABB em ordem crescente de chave para uma List<V>.
     */
    public List<V> paraListaOrdenada() {
        List<V> lista = new ArrayList<>();
        preencherListaRec(this.raiz, lista);
        return lista;
    }

    private void preencherListaRec(No<K, V> no, List<V> lista) {
        if (no == null) return;
        preencherListaRec(no.getEsquerda(), lista);
        lista.add(no.getItem());
        preencherListaRec(no.getDireita(), lista);
    }

    /**
     * Conta quantos nós satisfazem um Predicate<V>.
     */
    public int contar(Predicate<V> condicional) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }
        return contarRec(this.raiz, condicional);
    }

    private int contarRec(No<K, V> no, Predicate<V> condicional) {
        if (no == null) return 0;
        int atual = condicional.test(no.getItem()) ? 1 : 0;
        return atual + contarRec(no.getEsquerda(), condicional) + contarRec(no.getDireita(), condicional);
    }

    /**
     * Calcula a média de um atributo numérico de todos os itens da árvore.
     */
    public double calcularValorMedio(Function<V, Double> extrator) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (vazia()) {
            return 0.0;
        }
        return somarRec(this.raiz, extrator) / this.tamanho;
    }

    private double somarRec(No<K, V> no, Function<V, Double> extrator) {
        if (no == null) return 0.0;
        return extrator.apply(no.getItem())
                + somarRec(no.getEsquerda(), extrator)
                + somarRec(no.getDireita(), extrator);
    }

    /**
     * Retorna o item de menor chave (extremo esquerdo) em O(h).
     */
    public V obterItemMenorChave() {
        if (vazia()) {
            throw new NoSuchElementException("A árvore está vazia.");
        }
        return encontrarMenorNo(this.raiz).getItem();
    }

    /**
     * Retorna o item de maior chave (extremo direito) em O(h).
     */
    public V obterItemMaiorChave() {
        if (vazia()) {
            throw new NoSuchElementException("A árvore está vazia.");
        }
        No<K, V> atual = this.raiz;
        while (atual.getDireita() != null) {
            atual = atual.getDireita();
        }
        return atual.getItem();
    }

    /**
     * Calcula a altura da árvore (árvore vazia = -1, apenas raiz = 0).
     */
    public int altura() {
        return alturaRec(this.raiz);
    }

    private int alturaRec(No<K, V> no) {
        if (no == null) return -1;
        return 1 + Math.max(alturaRec(no.getEsquerda()), alturaRec(no.getDireita()));
    }

    /**
     * Conta o número de nós folha da árvore.
     */
    public int contarFolhas() {
        return contarFolhasRec(this.raiz);
    }

    private int contarFolhasRec(No<K, V> no) {
        if (no == null) return 0;
        if (no.getEsquerda() == null && no.getDireita() == null) return 1;
        return contarFolhasRec(no.getEsquerda()) + contarFolhasRec(no.getDireita());
    }
}
