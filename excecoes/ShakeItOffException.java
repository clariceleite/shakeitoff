package excecoes;
import java.lang.RuntimeException;

public class ShakeItOffException  extends RuntimeException{
	public ShakeItOffException(String saida) {
        super(saida);
    }
}
