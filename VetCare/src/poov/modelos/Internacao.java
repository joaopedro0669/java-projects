package poov.modelos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedList;
import java.util.List;

public class Internacao implements Faturavel {
    private Long codigo;
    private Animal animal;
    private Baia baia;
    private String veterianarioResponsavel;
    private LocalDate dataEntrada;
    private LocalTime horaEntrada;
    private LocalDate dataSaida;
    private LocalTime horaSaida;
    private StatusInternacao status;
    private double valorTotalFaturado;
    private List<ProcedimentoRealizado> procedimentos;

    public Internacao(Animal animal, Baia baia, String veterianarioResponsavel, LocalDate dataEntrada,
            LocalTime horaEntrada, LocalDate dataSaida, LocalTime horaSaida, StatusInternacao status,
            double valorTotalFaturado) {
        this.animal = animal;
        this.baia = baia;
        this.veterianarioResponsavel = veterianarioResponsavel;
        this.dataEntrada = dataEntrada;
        this.horaEntrada = horaEntrada;
        this.dataSaida = dataSaida;
        this.horaSaida = horaSaida;
        this.status = status;
        this.valorTotalFaturado = valorTotalFaturado;
        this.procedimentos = new LinkedList<>();
    }

    public Internacao(Long codigo, Animal animal, Baia baia, String veterianarioResponsavel, LocalDate dataEntrada,
            LocalTime horaEntrada, LocalDate dataSaida, LocalTime horaSaida, StatusInternacao status,
            double valorTotalFaturado) {
        this.codigo = codigo;
        this.animal = animal;
        this.baia = baia;
        this.veterianarioResponsavel = veterianarioResponsavel;
        this.dataEntrada = dataEntrada;
        this.horaEntrada = horaEntrada;
        this.dataSaida = dataSaida;
        this.horaSaida = horaSaida;
        this.status = status;
        this.valorTotalFaturado = valorTotalFaturado;
        this.procedimentos = new LinkedList<>();
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Baia getBaia() {
        return baia;
    }

    public void setBaia(Baia baia) {
        this.baia = baia;
    }

    public String getVeterianarioResponsavel() {
        return veterianarioResponsavel;
    }

    public void setVeterianarioResponsavel(String veterianarioResponsavel) {
        this.veterianarioResponsavel = veterianarioResponsavel;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDate dataSaida) {
        this.dataSaida = dataSaida;
    }

    public LocalTime getHoraSaida() {
        return horaSaida;
    }

    public void setHoraSaida(LocalTime horaSaida) {
        this.horaSaida = horaSaida;
    }

    public StatusInternacao getStatus() {
        return status;
    }

    public void setStatus(StatusInternacao status) {
        this.status = status;
    }

    public double getValorTotalFaturado() {
        return valorTotalFaturado;
    }

    public void setValorTotalFaturado(double valorTotalFaturado) {
        this.valorTotalFaturado = valorTotalFaturado;
    }

    public List<ProcedimentoRealizado> getProcedimentos() {
        return procedimentos;
    }

    public ProcedimentoRealizado registrarProcedimento(TipoProcedimento tipo, String descricao, double valorBase){
        if(status == StatusInternacao.ATIVA){
            ProcedimentoRealizado pr = new ProcedimentoRealizado(tipo, descricao, LocalDateTime.now(), valorBase, animal.getEspeciePorte().getFatorComplexidade());
            procedimentos.add(pr);
            return pr;
        }
        else{
            return null;
        }
    }

    public void carregarProcedimento(Long codigo, TipoProcedimento tipo, String descricao, LocalDateTime dataHora,
            double valorBase){
        if(status == StatusInternacao.ATIVA)
            procedimentos.add(new ProcedimentoRealizado(codigo, tipo, descricao, LocalDateTime.now(), valorBase, animal.getEspeciePorte().getFatorComplexidade()));
    }

    public int calcularDiasInternado() {
        int dias = (int) ChronoUnit.DAYS.between(dataSaida, dataEntrada);
        
        return (dias > 0) ? dias : 1;
    }

    @Override 
    public double calcularCusto(){
        return calcularDiasInternado() * baia.getTipo().getValorDiariaBase();
    }

    @Override 
    public String gerarLinhaFatura(){
        return String.format("Diárias: %d. Valor por cada diária: R$%.2f. Custo total das diárias: R$%.2f.", calcularDiasInternado(), baia.getTipo().getValorDiariaBase(), calcularCusto());
    }
    
    // falta arrumar isso aq
    public String fecharContaHospitalar(StatusInternacao desfecho){
        status = desfecho;
        return "";
    }

}
