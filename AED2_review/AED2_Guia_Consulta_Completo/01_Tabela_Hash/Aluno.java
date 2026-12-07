public class Aluno {

    private int numMatricula;
    private String nome;
    private double nota;

    public Aluno(int matricula, String nome, double nota) {
        this.numMatricula = matricula;
        this.nome = nome;
        this.nota = nota;
    }

    @Override
    public String toString() {
        return ("Nome: " + this.nome + " | Matrícula: " + this.numMatricula + " | Nota: " + this.nota);
    }

    public int getNumMatricula() {
        return this.numMatricula;
    }

    public void setNumMatricula(int numMatricula) {
        this.numMatricula = numMatricula;
    }

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getNota() {
        return this.nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }
}
