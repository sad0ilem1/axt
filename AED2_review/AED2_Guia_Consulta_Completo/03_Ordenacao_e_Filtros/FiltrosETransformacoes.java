import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Exemplos prontos de como combinar Predicate, Function e Comparator em Java
 * (padrão cobrado nas oficinas da Profa. Ariane Barbosa).
 */
public class FiltrosETransformacoes {

    static class Registro {
        int id;
        String nome;
        double valor;

        Registro(int id, String nome, double valor) {
            this.id = id;
            this.nome = nome;
            this.valor = valor;
        }

        public int getId() { return id; }
        public String getNome() { return nome; }
        public double getValor() { return valor; }

        @Override
        public String toString() {
            return String.format("%d | %-15s | %.2f", id, nome, valor);
        }
    }

    // Filtra uma lista genérica usando Predicate
    public static <T> List<T> filtrar(List<T> origem, Predicate<T> criterio) {
        List<T> destino = new ArrayList<>();
        for (T item : origem) {
            if (criterio.test(item)) {
                destino.add(item);
            }
        }
        return destino;
    }

    // Calcula média usando Function<T, Double>
    public static <T> double calcularMedia(List<T> lista, Function<T, Double> extrator) {
        if (lista == null || lista.isEmpty()) return 0.0;
        double soma = 0.0;
        for (T item : lista) {
            soma += extrator.apply(item);
        }
        return soma / lista.size();
    }

    public static void main(String[] args) {
        Registro[] dados = {
            new Registro(757815, "Olívia", 95.0),
            new Registro(764343, "Otávio", 34.5),
            new Registro(773924, "Beatriz", 62.0),
            new Registro(755340, "Samuel", 80.3),
            new Registro(798438, "Gustavo", 100.0)
        };

        // Filtro composto: valor >= 60.0 E nome começa com letra maior que 'G'
        Predicate<Registro> aprovados = r -> r.getValor() >= 60.0;
        Predicate<Registro> nomeAposG = r -> r.getNome().compareTo("G") > 0;
        Predicate<Registro> filtroCombinado = aprovados.and(nomeAposG);

        // Ordenação composta: maior valor primeiro; empate por nome crescente
        Comparator<Registro> porValorDescNomeAsc = Comparator
                .comparingDouble(Registro::getValor)
                .reversed()
                .thenComparing(Registro::getNome);

        Registro[] resultado = Ordenacao.filtrarEOrdenar(dados, filtroCombinado, porValorDescNomeAsc);

        System.out.println("=== Filtrados e Ordenados ===");
        for (Registro r : resultado) {
            System.out.println(r);
        }
    }
}
