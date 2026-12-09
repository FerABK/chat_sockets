import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Cliente {

	private static final int PORTA = 50123;

	private static Logger logger = ConfigLog.criar("Cliente");

	private String apelido;
	private Socket socket;
	private ObjectOutputStream saida;
	private ObjectInputStream entrada;
	private boolean encerrando = false;

	private JFrame janela;
	private JTextArea areaMensagens = new JTextArea();
	private JTextArea areaDigitar = new JTextArea(3, 30);
	private JButton botaoEnviar = new JButton("Send");

	public static void main(String[] args) {
		String ip;
		String apelido;

		if (args.length >= 2) {
			ip = args[0];
			apelido = args[1];
		} else {
			ip = JOptionPane.showInputDialog("IP do servidor:", "localhost");
			apelido = JOptionPane.showInputDialog("Apelido:");
		}
		if (ip == null || apelido == null || ip.isEmpty() || apelido.isEmpty()) {
			return;
		}

		Cliente cliente = new Cliente(apelido);
		cliente.conectar(ip);
	}

	public Cliente(String apelido) {
		this.apelido = apelido;
		montarJanela();
	}

	private void conectar(String ip) {
		try {
			socket = new Socket(ip, PORTA);
			saida = new ObjectOutputStream(socket.getOutputStream());
			saida.flush();
			entrada = new ObjectInputStream(socket.getInputStream());
			logger.info("(" + apelido + ") - Conectado ao servidor " + ip);

			enviar(new Mensagem(Mensagem.Comando.ENTRAR, apelido, ""));

			Thread receptor = new Thread(() -> receber());
			receptor.start();
		} catch (IOException e) {
			logger.severe("(" + apelido + ") - Nao foi possivel conectar: " + e.getMessage());
			JOptionPane.showMessageDialog(null, "Nao foi possivel conectar ao servidor.");
			System.exit(1);
		}
	}

	private void receber() {
		SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		try {
			while (true) {
				Mensagem msg = (Mensagem) entrada.readObject();
				logger.fine("(" + apelido + ") - Recebeu mensagem de " + msg.getApelido());

				String linha = formato.format(new Date()) + " (" + msg.getApelido() + ") - " + msg.getTexto() + "\n";
				
				SwingUtilities.invokeLater(() -> areaMensagens.append(linha));
			}
		} catch (IOException | ClassNotFoundException e) {
			if (!encerrando) {
				logger.severe("(" + apelido + ") - Conexao perdida: " + e.getMessage());
			}
		}
	}

	private void enviar(Mensagem msg) {
		try {
			saida.writeObject(msg);
			saida.flush();
		} catch (IOException e) {
			logger.severe("(" + apelido + ") - Erro ao enviar: " + e.getMessage());
		}
	}

	private void enviarTexto() {
		String texto = areaDigitar.getText().trim();
		if (!texto.isEmpty()) {
			enviar(new Mensagem(Mensagem.Comando.TEXTO, apelido, texto));
			areaDigitar.setText("");
		}
	}

	private void encerrar() {
		encerrando = true;
		
		enviar(new Mensagem(Mensagem.Comando.SAIR, apelido, "##sair##"));
		try {
			socket.close();
		} catch (IOException e) {
			logger.severe("(" + apelido + ") - Erro ao fechar socket: " + e.getMessage());
		}
		logger.info("(" + apelido + ") - Cliente encerrado");
		System.exit(0);
	}

	private void montarJanela() {
		janela = new JFrame("Chat - " + apelido);
		areaMensagens.setEditable(false);

		JPanel painelBaixo = new JPanel(new BorderLayout());
		painelBaixo.add(new JScrollPane(areaDigitar), BorderLayout.CENTER);
		painelBaixo.add(botaoEnviar, BorderLayout.EAST);

		janela.add(new JScrollPane(areaMensagens), BorderLayout.CENTER);
		janela.add(painelBaixo, BorderLayout.SOUTH);

		botaoEnviar.addActionListener(e -> enviarTexto());

		janela.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		janela.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				encerrar();
			}
		});

		janela.setSize(400, 350);
		janela.setLocationRelativeTo(null);
		janela.setVisible(true);
	}
}
