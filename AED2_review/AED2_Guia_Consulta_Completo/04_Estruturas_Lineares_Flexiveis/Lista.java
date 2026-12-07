import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

public class Lista<E> {

    private Celula<E> primeiro;
    private Celula<E> ultimo;
    private int tamanho;

    public Lista() {
        Celula<E> sentinela = new Celula<>();
        this.primeiro = this.ultimo = sentinela;
        this.tamanho = 0;
    }

    public boolean vazia() {
        return (this.primeiro == this.ultimo);
    }

    public int tamanho() {
        return this.tamanho;
    }

    public void inserir(E novo, int posicao) {
        Celula<E> anterior, novaCelula, proximaCelula;

        if ((posicao < 0) || (posicao > this.tamanho))
            throw new IndexOutOfBoundsException("Não foi possível inserir o item na lista: "
                    + "a posição informada é inválida!");

        anterior = this.primeiro;
        for (int i = 0; i < posicao; i++)
            anterior = anterior.getProximo();

        novaCelula = new Celula<>(novo);
        proximaCelula = anterior.getProximo();

        anterior.setProximo(novaCelula);
        novaCelula.setProximo(proximaCelula);

        if (posicao == this.tamanho)
            this.ultimo = novaCelula;

        this.tamanho++;
    }

    public void inserirNoFim(E novo) {
        inserir(novo, this.tamanho);
    }

    public E remover(int posicao) {
        Celula<E> anterior, celulaRemovida, proximaCelula;

        if (vazia())
            throw new IllegalStateException("Não foi possível remover o item da lista: "
                    + "a lista está vazia!");

        if ((posicao < 0) || (posicao >= this.tamanho))
            throw new IndexOutOfBoundsException("Não foi possível remover o item da lista: "
                    + "a posição informada é inválida!");

        anterior = this.primeiro;
        for (int i = 0; i < posicao; i++)
            anterior = anterior.getProximo();

        celulaRemovida = anterior.getProximo();
        proximaCelula = celulaRemovida.getProximo();

        anterior.setProximo(proximaCelula);
        celulaRemovida.setProximo(null);

        if (celulaRemovida == this.ultimo)
            this.ultimo = anterior;

        this.tamanho--;

        return (celulaRemovida.getItem());
    }

    public E localizar(Predicate<E> criterio) {
        Celula<E> atual = this.primeiro.getProximo();

        while (atual != null) {
            if (criterio.test(atual.getItem()))
                return (atual.getItem());

            atual = atual.getProximo();
        }

        return (null);
    }

    // =========================================================================
    // TAREFAS DA OFICINA PROJ2C (LISTAS + FUNCTION / PREDICATE)
    // =========================================================================

    /**
     * Tarefa 1: Calcula o valor médio de um atributo extraído dos 'quantidade'
     * primeiros elementos armazenados na lista.
     */
    public double calcularValorMedio(Function<E, Double> extrator, int quantidade) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (quantidade <= 0 || vazia()) {
            return 0.0;
        }

        int limite = Math.min(quantidade, this.tamanho);
        Celula<E> atual = this.primeiro.getProximo();
        double soma = 0.0;
        int cont = 0;

        while (atual != null && cont < limite) {
            soma += extrator.apply(atual.getItem());
            atual = atual.getProximo();
            cont++;
        }

        return (cont > 0) ? (soma / cont) : 0.0;
    }

    public double calcularValorMedio(Function<E, Double> extrator) {
        return calcularValorMedio(extrator, this.tamanho);
    }

    /**
     * Tarefa 2: Retorna uma nova lista contendo apenas os elementos dentre os
     * 'quantidade' primeiros que satisfazem o predicado condicional.
     */
    public Lista<E> filtrar(Predicate<E> condicional, int quantidade) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }

        Lista<E> novaLista = new Lista<>();
        if (quantidade <= 0 || vazia()) {
            return novaLista;
        }

        int limite = Math.min(quantidade, this.tamanho);
        Celula<E> atual = this.primeiro.getProximo();
        int cont = 0;

        while (atual != null && cont < limite) {
            E item = atual.getItem();
            if (condicional.test(item)) {
                novaLista.inserir(item, novaLista.tamanho);
            }
            atual = atual.getProximo();
            cont++;
        }

        return novaLista;
    }

    public Lista<E> filtrar(Predicate<E> condicional) {
        return filtrar(condicional, this.tamanho);
    }

    // =========================================================================
    // MÉTODOS EXTRAS PROVÁVEIS PARA PROVA (REMOÇÃO, ORDENAÇÃO, EXTREMOS)
    // =========================================================================

    /**
     * Remove todos os elementos que satisfazem o predicado e retorna quantos foram removidos.
     */
    public int removerSe(Predicate<E> condicional) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }

        int removidos = 0;
        Celula<E> anterior = this.primeiro;
        Celula<E> atual = this.primeiro.getProximo();

        while (atual != null) {
            if (condicional.test(atual.getItem())) {
                anterior.setProximo(atual.getProximo());
                if (atual == this.ultimo) {
                    this.ultimo = anterior;
                }
                this.tamanho--;
                removidos++;
                atual = anterior.getProximo();
            } else {
                anterior = atual;
                atual = atual.getProximo();
            }
        }

        return removidos;
    }

    /**
     * Ordena os elementos da própria lista encadeada usando Comparator<E> (Insertion Sort).
     */
    public void ordenar(Comparator<E> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("O comparador não pode ser nulo.");
        }
        if (this.tamanho <= 1) return;

        Celula<E> atual = this.primeiro.getProximo().getProximo();
        while (atual != null) {
            E chave = atual.getItem();
            Celula<E> scanner = this.primeiro.getProximo();
            while (scanner != atual) {
                if (comparador.compare(scanner.getItem(), chave) > 0) {
                    E temp = scanner.getItem();
                    scanner.setItem(chave);
                    chave = temp;
                }
                scanner = scanner.getProximo();
            }
            atual.setItem(chave);
            atual = atual.getProximo();
        }
    }

    public E obterMaior(Function<E, Double> extrator) {
        if (extrator == null) throw new IllegalArgumentException("Extrator nulo.");
        if (vazia()) throw new NoSuchElementException("A lista está vazia.");

        Celula<E> atual = this.primeiro.getProximo();
        E maiorItem = atual.getItem();
        double maiorVal = extrator.apply(maiorItem);
        atual = atual.getProximo();

        while (atual != null) {
            double val = extrator.apply(atual.getItem());
            if (val > maiorVal) {
                maiorVal = val;
                maiorItem = atual.getItem();
            }
            atual = atual.getProximo();
        }
        return maiorItem;
    }

    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        Celula<E> atual = this.primeiro.getProximo();
        while (atual != null) {
            sb.append(atual.getItem()).append("\n");
            atual = atual.getProximo();
        }
        return sb.toString();
    }
}
