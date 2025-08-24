package model;

import java.util.Date;

public class Card {
    private int id;
    private String titulo;
    private String descricao;
    private Date dataCriacao;
    private boolean bloqueado;
    private String motivoBloqueio;
    private int colunaId;

    public Card(int id, String titulo, String descricao, Date dataCriacao, boolean bloqueado, String motivoBloqueio, int colunaId) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
        this.bloqueado = bloqueado;
        this.motivoBloqueio = motivoBloqueio;
        this.colunaId = colunaId;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Date getDataCriacao() { return dataCriacao; }
    public boolean isBloqueado() { return bloqueado; }
    public String getMotivoBloqueio() { return motivoBloqueio; }
    public int getColunaId() { return colunaId; }

    public void setId(int id) { this.id = id; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setDataCriacao(Date dataCriacao) { this.dataCriacao = dataCriacao; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
    public void setMotivoBloqueio(String motivoBloqueio) { this.motivoBloqueio = motivoBloqueio; }
    public void setColunaId(int colunaId) { this.colunaId = colunaId; }
}
