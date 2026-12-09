import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Logger;

public class Participante implements Runnable {

	private static Logger logger = ConfigLog.criar("Participante");

	private Socket socket;
	private ObjectInputStream entrada;
	private ObjectOutputStream saida;
	private String apelido = "?";

	public Participante(Socket socket) {
		this.socket = socket;
	}

	@Override
	public void run() {
		try {
			saida = new ObjectOutputStream(socket.getOutputStream());
			saida.flush();
			entrada = new ObjectInputStream(socket.getInputStream());

			Servidor.participantes.add(this);
			logger.fine("(servidor) - Participante adicionado. Total: " + Servidor.participantes.size());

			boolean continua = true;
			while (continua) {
				Mensagem msg = (Mensagem) entrada.readObject();

				if (msg.getComando() == Mensagem.Comando.ENTRAR) {
					apelido = msg.getApelido();
					logger.info("(servidor) - " + apelido + " entrou no chat");
					msg.setTexto("entrou no chat");
				} else if (msg.getComando() == Mensagem.Comando.SAIR) {
					msg.setTexto("saiu do chat");
					continua = false;
				}
				Servidor.fofoqueiro.execute(new ServicoMensagem(msg));
			}
		} catch (IOException | ClassNotFoundException e) {
			logger.severe("(servidor) - Erro com o participante " + apelido + ": " + e.getMessage());
		} finally {
			Servidor.participantes.remove(this);
			try {
				socket.close();
			} catch (IOException e) {
				logger.severe("(servidor) - Erro ao fechar socket de " + apelido);
			}
			logger.info("(servidor) - " + apelido + " desconectado. Total: " + Servidor.participantes.size());
		}
	}

	public void enviar(Mensagem msg) throws IOException {
		saida.writeObject(msg);
		saida.flush();
	}
}
