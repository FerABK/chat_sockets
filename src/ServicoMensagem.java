import java.io.IOException;
import java.util.logging.Logger;

public class ServicoMensagem implements Runnable {

	private static Logger logger = ConfigLog.criar("ServicoMensagem");

	private Mensagem msg;

	public ServicoMensagem(Mensagem msg) {
		this.msg = msg;
	}

	@Override
	public void run() {
		logger.fine("(" + msg.getApelido() + ") - " + msg.getTexto());

		for (Participante p : Servidor.participantes) {
			try {
				p.enviar(msg);
			} catch (IOException e) {
				logger.severe("(servidor) - Erro ao enviar mensagem: " + e.getMessage());
			}
		}
	}
}