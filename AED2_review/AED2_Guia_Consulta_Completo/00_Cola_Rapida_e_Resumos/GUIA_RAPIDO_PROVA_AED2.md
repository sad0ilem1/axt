# Guia Rápido de Consulta — Laboratório de AEDs II (PUC Minas)

## 1. Tabela Hash com Endereçamento Aberto (`TabelaHashCustomizada<K, V>`)

### Regras Fundamentais
1. **Função Hash:** `Math.abs(chave.hashCode()) % this.capacidade`
2. **Sondagem Linear:** `int pos = (hashInicial + i) % this.capacidade;` (para `i = 0` até `capacidade - 1`).
3. **Por que usar lápide (`REMOVIDO`)?**
   - Se atribuir `null` na remoção, a cadeia de sondagem quebra e elementos inseridos após colisão deixam de ser encontrados.
   - Com a sentinela `REMOVIDO`:
     - `pesquisar()`: continua avançando ao encontrar `REMOVIDO` e **só para em `null`** (ou quando percorre `capacidade` posições).
     - `inserir()`: guarda o **primeiro índice `REMOVIDO`** encontrado, mas **continua avançando até `null`** para garantir que a chave já não esteja cadastrada mais à frente. Só então insere no primeiro espaço livre (`REMOVIDO` ou `null`).
4. **Exceções esperadas pelo `AppTestAlunos`:**
   - `inserir`: `IllegalArgumentException` (chave duplicada ou nula) | `IllegalStateException` (tabela cheia).
   - `pesquisar`: `NoSuchElementException` (chave não encontrada).
   - `remover`: `NoSuchElementException` (chave não encontrada).

### Gabarito da Simulação (`simulacao.txt`, capacidade 11, Sondagem Linear)
- `713507 % 11 = 3` -> Posição **3** (1 exame)
- `712770 % 11 = 3` -> Colisão na 3 -> Posição **4** (2 exames)
- `756045 % 11 = 4` -> Colisão na 4 -> Posição **5** (2 exames)
- `761027 % 11 = 3` -> Colisões 3, 4, 5 -> Posição **6** (4 exames)
- `731994 % 11 = 10` -> Posição **10** (1 exame)
- `775290 % 11 = 10` -> Colisão na 10 -> Volta circular -> Posição **0** (2 exames)
- `739354 % 11 = 0` -> Colisão na 0 -> Posição **1** (2 exames)
- `768838 % 11 = 4` -> Colisões 4, 5, 6 -> Posição **7** (4 exames)

---

## 2. Árvore Binária de Busca (`ABB<K, V>`)

### Poda de Subárvores vs. Varredura Completa
- **Consulta pela CHAVE (`K`)** — Ex.: `obterSubconjuntoMaiores(K chave)`, `obterSubconjuntoMenores(K chave)`, `obterSubconjuntoIntervalo(K ini, K fim)`:
  - Usa `this.comparador.compare(no.getChave(), chave)`.
  - Se `no.getChave() <= chave` em `obterSubconjuntoMaiores`: **NÃO** chama recursão à esquerda (poda O(log n)), vai apenas para `no.getDireita()`.
  - Nunca modifica a árvore original: cria `new ABB<>(this.comparador)` e insere nela.
- **Consulta pelo VALOR (`V`)** — Ex.: `obterMenor(Function<V, Double> extrator)`, `obterMaior(...)`, `filtrar(Predicate<V>)`:
  - A árvore está ordenada por `K` (ex.: nome), **não** pelo atributo extraído de `V` (ex.: preço ou nota).
  - Portanto, **deve visitar obrigatoriamente ambas as subárvores** (`esquerda` e `direita`).

---

## 3. Ordenação e Filtros (`Comparator`, `Predicate`, `Function`)

### Sintaxe Rápida de Interfaces Funcionais em Java
- **`Predicate<T>`** (recebe `T`, retorna `boolean`):
  - `a -> a.getNota() >= 60.0`
  - Combinando filtros: `p1.and(p2)`, `p1.or(p2)`, `p1.negate()`
- **`Function<T, Double>`** (recebe `T`, retorna `Double`):
  - `Aluno::getNota` ou `a -> a.getNota()`
  - `Produto::valorDeVenda` ou `Pedido::valorTotal`
- **`Comparator<T>`** (compara dois objetos `T`):
  - Crescente por nota: `Comparator.comparingDouble(Aluno::getNota)`
  - Decrescente por nota: `Comparator.comparingDouble(Aluno::getNota).reversed()`
  - Por nome (alfabética): `Comparator.comparing(Aluno::getNome)`
  - Critério composto (nota decrescente, empate por nome):
    `Comparator.comparingDouble(Aluno::getNota).reversed().thenComparing(Aluno::getNome)`

### Complexidade dos Métodos de Ordenação (`Ordenacao.java`)
| Algoritmo | Melhor Caso | Caso Médio | Pior Caso | Estável? |
| :--- | :--- | :--- | :--- | :--- |
| **Selection Sort** | $O(n^2)$ | $O(n^2)$ | $O(n^2)$ | Não |
| **Insertion Sort** | $O(n)$ | $O(n^2)$ | $O(n^2)$ | Sim |
| **Bubble Sort** | $O(n)$ | $O(n^2)$ | $O(n^2)$ | Sim |
| **Shell Sort** | $O(n \log n)$ | $O(n^{1.5})$ | $O(n^2)$ | Não |
| **Merge Sort** | $O(n \log n)$ | $O(n \log n)$ | $O(n \log n)$ | Sim |
| **Quick Sort** | $O(n \log n)$ | $O(n \log n)$ | $O(n^2)$ | Não |
| **Heap Sort** | $O(n \log n)$ | $O(n \log n)$ | $O(n \log n)$ | Não |

---

## 4. Estruturas Lineares Flexíveis com Célula Sentinela

- **Lista com sentinela:** o primeiro elemento real é `this.primeiro.getProximo()`. Ao remover o último nó, atualizar `this.ultimo = anterior`.
- **Pilha com sentinela (`subPilha`):** desempilhar `K` itens para uma `Pilha` auxiliar e depois desempilhar da auxiliar devolvendo simultaneamente para `this` e para a `Pilha` resultado preserva a pilha original intacta e mantém a ordem do topo.
- **Fila com sentinela:** ao desenfileirar o último elemento (`celulaRemovida == this.tras`), atualizar `this.tras = this.frente`.
