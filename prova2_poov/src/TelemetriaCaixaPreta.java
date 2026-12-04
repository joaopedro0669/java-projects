import java.util.LinkedList;
import java.util.List;

public class TelemetriaCaixaPreta {
    private final String codigoSerieGravador;
    private List<String> listaRegistrosLog;

    public TelemetriaCaixaPreta(String codigoSerieGravador) {
        this.codigoSerieGravador = codigoSerieGravador;
        listaRegistrosLog =  new LinkedList<>();
    }

    void adicionarRegistro(String mensagem){
        listaRegistrosLog.add(mensagem);
    }

    String getListaRegistrosLog(){
        String retorno = "";
        for(String s : listaRegistrosLog){
            retorno += s + "\n";
        }
        return retorno;
    }
}
