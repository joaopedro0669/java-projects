import java.util.LinkedList;
import java.util.List;

public class Missao {
    private final String nomeCodigo;
    private final OrbitaAlvo orbitaAlvo;
    private Astronauta comandante;
    private TelemetriaCaixaPreta caixaPreta;
    private List<ModuloEspacial> modulosAcopladosNave;

    public Missao(String nomeCodigo, OrbitaAlvo orbitaAlvo, Astronauta comandante) {
        this.nomeCodigo = nomeCodigo;
        this.orbitaAlvo = orbitaAlvo;
        this.comandante = comandante;
        caixaPreta = new TelemetriaCaixaPreta("CX-" + nomeCodigo);
        modulosAcopladosNave = new LinkedList<>();
    }

    void trocarComandante(Astronauta comandante){
        this.comandante = comandante;
    }

    void registrarEventoCaixaPreta(String evento){
        caixaPreta.adicionarRegistro(evento);
    }

    void acoplarModulo(ModuloEspacial modulo){
        modulosAcopladosNave.add(modulo);
        registrarEventoCaixaPreta("Módulo " + modulo.getNome() + " acoplado.");
    }

    double calcularConsumoTotalEnergia(){
        double total = 0.0;
        for(ModuloEspacial me : modulosAcopladosNave){
            total += me.calcularConsumoEnergia(orbitaAlvo.getFatorDeRadiacao());
        }
        return total;
    }

    void emitirRelatorioMissao(){
        String retorno = "Nome código da missão: " + nomeCodigo + "\n" +
            "Orbita alvo: " + orbitaAlvo + "\n" +
            "\nDados Astronauta Comandante Atual: \n" + comandante.toString() + "\n" +
            "\nMódulos: \n";
        
        int contador = 1;

        for(ModuloEspacial me : modulosAcopladosNave){
            retorno += "Módulo " + (contador++) + ": \n" + me.toString() + "consumoCalculado=" +
            me.calcularConsumoEnergia(orbitaAlvo.getFatorDeRadiacao()) + "\n\n";
        }

        retorno += "Consumo Energético Total: " + calcularConsumoTotalEnergia() +
        "\n\nLista Interna de Registros de Logs: \n" + caixaPreta.getListaRegistrosLog();
        
        System.out.println(retorno);
    }
}
