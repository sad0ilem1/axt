import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class TestesLinearesExemplo {

    public static void main(String[] args) {
        // Tarefa 1 (Proj2b): Inserir dígitos da matrícula sem repetição na Pilha e na Fila
        String matricula = "764343";
        Pilha<Integer> pilha = new Pilha<>();
        Fila<Integer> fila = new Fila<>();
        Set<Integer> vistos = new HashSet<>();

        for (char c : matricula.toCharArray()) {
            int digito = Character.getNumericValue(c);
            if (vistos.add(digito)) {
                pilha.empilhar(digito);
                fila.enfileirar(digito);
            }
        }

        System.out.println("=== Pilha (topo -> base) ===");
        pilha.mostrar();

        System.out.println("=== SubPilha (2 primeiros do topo) ===");
        pilha.subPilha(2).mostrar();

        System.out.println("=== Fila (frente -> trás) ===");
        fila.mostrar();

        // Testes de Lista com filtrar, calcularValorMedio e ordenar
        Lista<Double> notas = new Lista<>();
        notas.inserirNoFim(78.5);
        notas.inserirNoFim(92.0);
        notas.inserirNoFim(55.0);
        notas.inserirNoFim(88.0);

        System.out.printf("Média das 3 primeiras notas: %.2f%n",
                notas.calcularValorMedio(n -> n, 3));

        System.out.println("=== Notas >= 70 ===");
        System.out.println(notas.filtrar(n -> n >= 70.0).percorrer());

        notas.ordenar(Comparator.naturalOrder());
        System.out.println("=== Notas Ordenadas ===");
        System.out.println(notas.percorrer());
    }
}
