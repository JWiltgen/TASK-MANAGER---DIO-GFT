package model;

public class Coluna {
    private int id;
    private String nome;
    private int ordem;
    private String tipo;
    private int boardId;

    public Coluna(int id, String nome, int ordem, String tipo, int boardId) {
        this.id = id;
        this.nome = nome;
        this.ordem = ordem;
        this.tipo = tipo;
        this.boardId = boardId;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getOrdem() { return ordem; }
    public String getTipo() { return tipo; }
    public int getBoardId() { return boardId; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setBoardId(int boardId) { this.boardId = boardId; }
}
