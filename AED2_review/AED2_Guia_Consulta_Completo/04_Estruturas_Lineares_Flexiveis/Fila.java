import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

public class Fila<E> {

    private Celula<E> frente;
    private Celula<E> tras;

    public Fila() {
        Celula<E> sentinela = new Celula<>();
        this.frente = this.tras = sentinela;
    }

    public boolean vazia() {
        return (this.frente == this.tras);
    }

    public void enfileirar(E item) {
        Celula<E> novaCelula = new Celula<>(item);
        this.tras.setProximo(novaCelula);
        this.tras = novaCelula;
    }

    public E desenfileirar() {
        if (vazia()) {
            throw new NoSuchElementException("Não foi possível desenfileirar: a fila está vazia!");
        }
        Celula<E> celulaRemovida = this.frente.getProximo();
        E item = celulaRemovida.getItem();
        this.frente.setProximo(celulaRemovida.getProximo());

        if (celulaRemovida == this.tras) {
            this.tras = this.frente;
        }
        return item;
    }

    public E consultarFrente() {
        if (vazia()) {
            throw new NoSuchElementException("A fila está vazia!");
        }
        return this.frente.getProximo().getItem();
    }

    public Fila<E> subFila(int numItens) {
        if (numItens < 0) {
            throw new IllegalArgumentException("O número de itens não pode ser negativo.");
        }
        Fila<E> resultado = new Fila<>();
        Celula<E> atual = this.frente.getProximo();
        int cont = 0;
        while (atual != null && cont < numItens) {
            resultado.enfileirar(atual.getItem());
            atual = atual.getProximo();
            cont++;
        }
        return resultado;
    }

    public Fila<E> filtrar(Predicate<E> condicional) {
        if (condicional == null) {
            throw new IllegalArgumentException("O predicado condicional não pode ser nulo.");
        }
        Fila<E> resultado = new Fila<>();
        Celula<E> atual = this.frente.getProximo();
        while (atual != null) {
            if (condicional.test(atual.getItem())) {
                resultado.enfileirar(atual.getItem());
            }
            atual = atual.getProximo();
        }
        return resultado;
    }

    public double calcularValorMedio(Function<E, Double> extrator, int quantidade) {
        if (extrator == null) {
            throw new IllegalArgumentException("A função extratora não pode ser nula.");
        }
        if (quantidade <= 0 || this.vazia()) {
            return 0.0;
        }
        Celula<E> atual = this.frente.getProximo();
        double soma = 0.0;
        int cont = 0;
        while (atual != null && cont < quantidade) {
            soma += extrator.apply(atual.getItem());
            atual = atual.getProximo();
            cont++;
        }
        return (cont > 0) ? (soma / cont) : 0.0;
    }

    public void inverter() {
        Pilha<E> pilhaAux = new Pilha<>();
        while (!this.vazia()) {
            pilhaAux.empilhar(this.desenfileirar());
        }
        while (!pilhaAux.vazia()) {
            this.enfileirar(pilhaAux.desempilhar());
        }
    }

    public void mostrar() {
        Celula<E> atual = this.frente.getProximo();
        while (atual != null) {
            System.out.println(atual.getItem());
            atual = atual.getProximo();
        }
    }
}
