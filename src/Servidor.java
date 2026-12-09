import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class Servidor {

	private static final int PORTA = 50123;

	private static Logger logger = ConfigLog.criar("Servidor");

	public static List<Participante> participantes = new CopyOnWriteArrayList<>();

	public static ExecutorService fofoqueiro = Executors.newSingleThreadExecutor();

	public static void main(String[] args) {
		ExecutorService pool = Executors.newFixedThreadPool(5);

		try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
			logger.info("(servidor) - Servidor aguardando conexoes na porta " + PORTA);

			while (true) {
				Socket socket = serverSocket.accept();
				logger.fine("(servidor) - Nova conexao de " + socket.getInetAddress());

				Participante participante = new Participante(socket);
				pool.execute(participante);
			}
		} catch (IOException e) {
			logger.severe("(servidor) - Erro no servidor: " + e.getMessage());
		}
	}
}
