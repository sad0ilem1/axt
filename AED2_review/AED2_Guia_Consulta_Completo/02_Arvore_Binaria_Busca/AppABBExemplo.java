import java.util.Comparator;

public class AppABBExemplo {

    static class Produto {
        int codigo;
        String nome;
        double preco;

        Produto(int codigo, String nome, double preco) {
            this.codigo = codigo;
            this.nome = nome;
            this.preco = preco;
        }

        public double valorDeVenda() {
            return preco;
        }

        @Override
        public String toString() {
            return String.format("[%d] %s - R$ %.2f", codigo, nome, preco);
        }
    }

    public static void main(String[] args) {
        // ABB organizada por nome em ordem alfabética (ignorando maiúsculas/minúsculas)
        ABB<String, Produto> arvorePorNome = new ABB<>(String.CASE_INSENSITIVE_ORDER);

        arvorePorNome.inserir("Macarrão", new Produto(10, "Macarrão", 6.50));
        arvorePorNome.inserir("Arroz", new Produto(20, "Arroz", 24.90));
        arvorePorNome.inserir("Feijão", new Produto(30, "Feijão", 8.90));
        arvorePorNome.inserir("Café", new Produto(40, "Café", 18.00));
        arvorePorNome.inserir("Sal", new Produto(50, "Sal", 3.20));
        arvorePorNome.inserir("Óleo", new Produto(60, "Óleo", 7.80));

        System.out.println("=== Todos os produtos (em ordem alfabética) ===");
        System.out.println(arvorePorNome.percorrer());

        System.out.println("=== Posteriores a 'Feijão' ===");
        ABB<String, Produto> posteriores = arvorePorNome.obterSubconjuntoMaiores("Feijão");
        System.out.println("Qtd: " + posteriores.tamanho());
        System.out.println(posteriores.percorrer());

        System.out.println("=== Intervalo de 'Café' até 'Macarrão' ===");
        ABB<String, Produto> intervalo = arvorePorNome.obterSubconjuntoIntervalo("Café", "Macarrão");
        System.out.println(intervalo.percorrer());

        System.out.println("Produto mais barato: " + arvorePorNome.obterMenor(Produto::valorDeVenda));
        System.out.println("Produto mais caro:   " + arvorePorNome.obterMaior(Produto::valorDeVenda));
        System.out.printf("Preço médio:         R$ %.2f%n", arvorePorNome.calcularValorMedio(Produto::valorDeVenda));

        System.out.println("\n=== Filtrados (preço < R$ 10,00) ===");
        System.out.println(arvorePorNome.filtrar(p -> p.valorDeVenda() < 10.00).percorrer());
    }
}
