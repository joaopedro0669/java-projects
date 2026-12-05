package poov.modelos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProcedimentoRealizado implements Faturavel {
    private final Long codigo;
    private final TipoProcedimento tipo;
    private final String descricao;
    private final LocalDateTime dataHora;
    private final double valorBase;
    private final double fatorAnimal;

    //se não tem código, ele ficará errado para sempre...
    public ProcedimentoRealizado(TipoProcedimento tipo, String descricao, LocalDateTime dataHora,
            double valorBase, double fatorAnimal) {
        this.codigo = null;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = dataHora;
        this.valorBase = valorBase;
        this.fatorAnimal = fatorAnimal;
    }

    public ProcedimentoRealizado(Long codigo, TipoProcedimento tipo, String descricao, LocalDateTime dataHora,
            double valorBase, double fatorAnimal) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = dataHora;
        this.valorBase = valorBase;
        this.fatorAnimal = fatorAnimal;
    }

    public Long getCodigo() {
        return codigo;
    }

    public TipoProcedimento getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public double getValorBase() {
        return valorBase;
    }

    public double getFatorAnimal() {
        return fatorAnimal;
    }

    @Override 
    public double calcularCusto() {
        return (valorBase * fatorAnimal) + tipo.getTaxaInsumosFixa();
    }

    @Override 
    public String gerarLinhaFatura(){
        //retorna texto formatado com data/hora, tipo, descrição e custo calculado. 
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        return String.format("Data e hora: %s. Tipo: %s. Descrição: %s. Custo calculado: R$%.2f.\n", dataHora.format(formato), tipo.name(), descricao, calcularCusto());
        //return "Data e hora: " + dataHora.format(formato) + ". Tipo: " + tipo.name() + ". Descrição: " + descricao + ". Custo calculado: " + calcularCusto() + " reais.\n"
    }
}
