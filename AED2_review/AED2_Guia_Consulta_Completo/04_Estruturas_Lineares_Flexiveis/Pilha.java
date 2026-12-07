import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

public class Pilha<E> {

    private Celula<E> topo;
    private Celula<E> fundo;

    public Pilha() {
        Celula<E> sentinela = new Celula<>();
        this.fundo = this.topo = sentinela;
    }

    public boolean vazia() {
        return (this.topo == this.fundo);
    }

    public void empilhar(E item) {
        Celula<E> novaCelula = new Celula<>(item, this.topo);
        this.topo = novaCelula;
    }

    public E desempilhar() {
        if (vazia()) {
            throw new NoSuchElementException("Não foi possível desempilhar: a pilha está vazia!");
        }
        E item = this.topo.getItem();
        this.topo = this.topo.getProximo();
        return item;
    }

    public E consultarTopo() {
        if (vazia()) {
            throw new NoSuchElementException("Não foi possível consultar: a pilha está vazia!");
        }
        return this.topo.getItem();
    }

    /**
     * Tarefa 3 (Proj2b): Retorna uma nova pilha contendo os 'numItens' primeiros
     * elementos do topo da pilha atual, sem alterar a pilha original.
     */
    public Pilha<E> subPilha(int numItens) {
        if (numItens < 0) {
            throw new IllegalArgumentException("O número de itens não pode ser negativo.");
        }

        Pilha<E> auxiliar = new Pilha<>();
        Pilha<E> resultado = new Pilha<>();

        int cont = 0;
        while (!this.vazia() && cont < numItens) {
            auxiliar.empilhar(this.desempilhar());
            cont++;
        }

        while (!auxiliar.vazia()) {
            E item = auxiliar.desempilhar();
            this.empilhar(item);
            resultado.empilhar(item);
        }

        return resultado;
    }

    /**
     * Filtra a pilha preservando a ordem do topo e mantendo a pilha original intacta.
     */
    public Pilha<E> filtrar(Predicate<E> condicional) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }

        Pilha<E> auxiliar = new Pilha<>();
        Pilha<E> resultado = new Pilha<>();

        while (!this.vazia()) {
            auxiliar.empilhar(this.desempilhar());
        }

        while (!auxiliar.vazia()) {
            E item = auxiliar.desempilhar();
            this.empilhar(item);
            if (condicional.test(item)) {
                resultado.empilhar(item);
            }
        }

        return resultado;
    }

    /**
     * Calcula a média de um atributo dos 'quantidade' elementos mais próximos ao topo.
     */
    public double calcularValorMedio(Function<E, Double> extrator, int quantidade) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (quantidade <= 0 || this.vazia()) {
            return 0.0;
        }

        Pilha<E> auxiliar = new Pilha<>();
        double soma = 0.0;
        int cont = 0;

        while (!this.vazia() && cont < quantidade) {
            E item = this.desempilhar();
            soma += extrator.apply(item);
            auxiliar.empilhar(item);
            cont++;
        }

        while (!auxiliar.vazia()) {
            this.empilhar(auxiliar.desempilhar());
        }

        return (cont > 0) ? (soma / cont) : 0.0;
    }

    public void mostrar() {
        Celula<E> atual = this.topo;
        while (atual != this.fundo) {
            System.out.println(atual.getItem());
            atual = atual.getProximo();
        }
    }
}
