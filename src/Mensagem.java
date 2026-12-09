import java.io.Serializable;

public class Mensagem implements Serializable {

	private static final long serialVersionUID = 1L;

	public enum Comando {
		ENTRAR, SAIR, TEXTO
	}

	private Comando comando;
	private String apelido;
	private String texto;

	public Mensagem(Comando comando, String apelido, String texto) {
		this.comando = comando;
		this.apelido = apelido;
		this.texto = texto;
	}

	public Comando getComando() {
		return comando;
	}

	public void setComando(Comando comando) {
		this.comando = comando;
	}

	public String getApelido() {
		return apelido;
	}

	public void setApelido(String apelido) {
		this.apelido = apelido;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}
}
