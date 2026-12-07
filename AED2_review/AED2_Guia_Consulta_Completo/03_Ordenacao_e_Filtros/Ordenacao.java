import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Predicate;

/**
 * Classe utilitária genérica com os principais métodos de ordenação de AEDs II
 * usando Comparator<T>, contagem de comparações e movimentações, além de filtros.
 */
public class Ordenacao {

    private static long comparacoes;
    private static long movimentacoes;

    public static long getComparacoes() {
        return comparacoes;
    }

    public static long getMovimentacoes() {
        return movimentacoes;
    }

    private static void resetarContadores() {
        comparacoes = 0;
        movimentacoes = 0;
    }

    private static <T> void trocar(T[] v, int i, int j) {
        T temp = v[i];
        v[i] = v[j];
        v[j] = temp;
        movimentacoes += 3;
    }

    // 1. SELECTION SORT (Seleção) - O(n^2)
    public static <T> void selectionSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        int n = v.length;
        for (int i = 0; i < n - 1; i++) {
            int idxMenor = i;
            for (int j = i + 1; j < n; j++) {
                comparacoes++;
                if (comp.compare(v[j], v[idxMenor]) < 0) {
                    idxMenor = j;
                }
            }
            if (idxMenor != i) {
                trocar(v, i, idxMenor);
            }
        }
    }

    // 2. INSERTION SORT (Inserção) - O(n^2), ótimo para vetores quase ordenados
    public static <T> void insertionSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        int n = v.length;
        for (int i = 1; i < n; i++) {
            T chave = v[i];
            movimentacoes++;
            int j = i - 1;
            while (j >= 0) {
                comparacoes++;
                if (comp.compare(v[j], chave) > 0) {
                    v[j + 1] = v[j];
                    movimentacoes++;
                    j--;
                } else {
                    break;
                }
            }
            v[j + 1] = chave;
            movimentacoes++;
        }
    }

    // 3. BUBBLE SORT (Bolha otimizado) - O(n^2)
    public static <T> void bubbleSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        int n = v.length;
        boolean trocou;
        for (int i = 0; i < n - 1; i++) {
            trocou = false;
            for (int j = 0; j < n - 1 - i; j++) {
                comparacoes++;
                if (comp.compare(v[j], v[j + 1]) > 0) {
                    trocar(v, j, j + 1);
                    trocou = true;
                }
            }
            if (!trocou) break;
        }
    }

    // 4. SHELL SORT - O(n log n) a O(n^2)
    public static <T> void shellSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        int n = v.length;
        int h = 1;
        while (h < n / 3) {
            h = 3 * h + 1;
        }
        while (h >= 1) {
            for (int i = h; i < n; i++) {
                T chave = v[i];
                movimentacoes++;
                int j = i;
                while (j >= h) {
                    comparacoes++;
                    if (comp.compare(v[j - h], chave) > 0) {
                        v[j] = v[j - h];
                        movimentacoes++;
                        j -= h;
                    } else {
                        break;
                    }
                }
                v[j] = chave;
                movimentacoes++;
            }
            h /= 3;
        }
    }

    // 5. QUICK SORT - O(n log n) médio
    public static <T> void quickSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        if (v != null && v.length > 1) {
            quickSortRec(v, 0, v.length - 1, comp);
        }
    }

    private static <T> void quickSortRec(T[] v, int esq, int dir, Comparator<T> comp) {
        int i = esq, j = dir;
        T pivo = v[(esq + dir) / 2];

        while (i <= j) {
            while (true) {
                comparacoes++;
                if (comp.compare(v[i], pivo) < 0) i++;
                else break;
            }
            while (true) {
                comparacoes++;
                if (comp.compare(v[j], pivo) > 0) j--;
                else break;
            }
            if (i <= j) {
                trocar(v, i, j);
                i++;
                j--;
            }
        }
        if (esq < j) quickSortRec(v, esq, j, comp);
        if (i < dir) quickSortRec(v, i, dir, comp);
    }

    // 6. MERGE SORT - O(n log n) garantido e estável
    public static <T> void mergeSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        if (v != null && v.length > 1) {
            mergeSortRec(v, 0, v.length - 1, comp);
        }
    }

    private static <T> void mergeSortRec(T[] v, int esq, int dir, Comparator<T> comp) {
        if (esq < dir) {
            int meio = (esq + dir) / 2;
            mergeSortRec(v, esq, meio, comp);
            mergeSortRec(v, meio + 1, dir, comp);
            intercalar(v, esq, meio, dir, comp);
        }
    }

    private static <T> void intercalar(T[] v, int esq, int meio, int dir, Comparator<T> comp) {
        T[] aux = Arrays.copyOfRange(v, esq, dir + 1);
        int i = 0;
        int j = meio - esq + 1;
        int k = esq;

        while (i <= meio - esq && j <= dir - esq) {
            comparacoes++;
            if (comp.compare(aux[i], aux[j]) <= 0) {
                v[k++] = aux[i++];
            } else {
                v[k++] = aux[j++];
            }
            movimentacoes++;
        }
        while (i <= meio - esq) {
            v[k++] = aux[i++];
            movimentacoes++;
        }
        while (j <= dir - esq) {
            v[k++] = aux[j++];
            movimentacoes++;
        }
    }

    // 7. HEAP SORT - O(n log n) in-place
    public static <T> void heapSort(T[] v, Comparator<T> comp) {
        resetarContadores();
        int n = v.length;

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(v, n, i, comp);
        }
        for (int i = n - 1; i > 0; i--) {
            trocar(v, 0, i);
            heapify(v, i, 0, comp);
        }
    }

    private static <T> void heapify(T[] v, int n, int i, Comparator<T> comp) {
        int maior = i;
        int esq = 2 * i + 1;
        int dir = 2 * i + 2;

        if (esq < n) {
            comparacoes++;
            if (comp.compare(v[esq], v[maior]) > 0) {
                maior = esq;
            }
        }
        if (dir < n) {
            comparacoes++;
            if (comp.compare(v[dir], v[maior]) > 0) {
                maior = dir;
            }
        }
        if (maior != i) {
            trocar(v, i, maior);
            heapify(v, n, maior, comp);
        }
    }

    // 8. FILTRAR E ORDENAR UM VETOR (Combinando Predicate + Comparator)
    public static <T> T[] filtrarEOrdenar(T[] v, Predicate<T> filtro, Comparator<T> comp) {
        T[] temp = Arrays.copyOf(v, v.length);
        int count = 0;
        for (T item : v) {
            if (item != null && filtro.test(item)) {
                temp[count++] = item;
            }
        }
        T[] resultado = Arrays.copyOf(temp, count);
        quickSort(resultado, comp);
        return resultado;
    }
}
