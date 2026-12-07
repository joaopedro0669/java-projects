package poov.dao.exception;

public class AcessoBancoException extends RuntimeException{
    public AcessoBancoException(String mensagem) {
        super(mensagem);
    }

    public AcessoBancoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
