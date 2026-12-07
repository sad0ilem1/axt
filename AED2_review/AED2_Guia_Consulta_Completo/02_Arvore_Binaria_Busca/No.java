public class No<K, V> {

    private K chave;
    private V item;
    private No<K, V> esquerda;
    private No<K, V> direita;

    public No(K chave, V item) {
        this.chave = chave;
        this.item = item;
        this.esquerda = null;
        this.direita = null;
    }

    public K getChave() {
        return chave;
    }

    public void setChave(K chave) {
        this.chave = chave;
    }

    public V getItem() {
        return item;
    }

    public void setItem(V item) {
        this.item = item;
    }

    public No<K, V> getEsquerda() {
        return esquerda;
    }

    public void setEsquerda(No<K, V> esquerda) {
        this.esquerda = esquerda;
    }

    public No<K, V> getDireita() {
        return direita;
    }

    public void setDireita(No<K, V> direita) {
        this.direita = direita;
    }
}
