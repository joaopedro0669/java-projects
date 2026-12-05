package poov.modelos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class Internacao implements Faturavel {
    private Long codigo;
    private Animal animal;
    private Baia baia;
    private String veterinarioResponsavel;
    private LocalDate dataEntrada;
    private LocalTime horaEntrada;
    private LocalDate dataSaida;
    private LocalTime horaSaida;
    private StatusInternacao status;
    private double valorTotalFaturado;
    private List<ProcedimentoRealizado> procedimentos;

    public Internacao(Animal animal, Baia baia, String veterinarioResponsavel, LocalDate dataEntrada,
            LocalTime horaEntrada, LocalDate dataSaida, LocalTime horaSaida, StatusInternacao status) {
        this.animal = animal;
        this.baia = baia;
        this.veterinarioResponsavel = veterinarioResponsavel;
        this.dataEntrada = dataEntrada;
        this.horaEntrada = horaEntrada;
        this.dataSaida = dataSaida;
        this.horaSaida = horaSaida;
        this.status = status;
        this.valorTotalFaturado = 0.0;
        this.procedimentos = new LinkedList<>();
    }

    public Internacao(Long codigo, Animal animal, Baia baia, String veterinarioResponsavel, LocalDate dataEntrada,
            LocalTime horaEntrada, LocalDate dataSaida, LocalTime horaSaida, StatusInternacao status, double valorTotalFaturado) {
        this.codigo = codigo;
        this.animal = animal;
        this.baia = baia;
        this.veterinarioResponsavel = veterinarioResponsavel;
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

    public Baia getBaia() {
        return baia;
    }

    public String getVeterinarioResponsavel() {
        return veterinarioResponsavel;
    }

    public void setVeterinarioResponsavel(String veterinarioResponsavel) {
        this.veterinarioResponsavel = veterinarioResponsavel;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public LocalTime getHoraSaida() {
        return horaSaida;
    }

    public StatusInternacao getStatus() {
        return status;
    }

    public double getValorTotalFaturado() {
        return valorTotalFaturado;
    }

    public List<ProcedimentoRealizado> getProcedimentos() {
        return Collections.unmodifiableList(procedimentos);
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
        procedimentos.add(new ProcedimentoRealizado(codigo, tipo, descricao, dataHora, valorBase, animal.getEspeciePorte().getFatorComplexidade()));
    }

    public int calcularDiasInternado() {
        LocalDate fim = (dataSaida != null) ? dataSaida : LocalDate.now();
        int dias = (int) ChronoUnit.DAYS.between(dataEntrada, fim);
        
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
        if(desfecho == StatusInternacao.ATIVA || desfecho == null)
            return "Estado do desfecho inválido.";
        if(status == StatusInternacao.ATIVA){
            status = desfecho;
            dataSaida = LocalDate.now();
            horaSaida = LocalTime.now();
            baia.liberar();

            List<Faturavel> lista = new LinkedList<>();
            lista.add(this);

            for (Faturavel f : procedimentos){ lista.add(f); }

            valorTotalFaturado = 0.0;
            String retorno = "";

            for (Faturavel f : lista){
                retorno += f.gerarLinhaFatura() + "\n";
                valorTotalFaturado += f.calcularCusto();
            }

            retorno += String.format("Total faturado: R$%.2f\n", valorTotalFaturado);
            return retorno;
        }
        else{
            return "Internação não ativa.";
        }
    }

}
