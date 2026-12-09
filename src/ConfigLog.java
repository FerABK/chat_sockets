import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class ConfigLog {

	public static final Level NIVEL = Level.FINE;

	public static Logger criar(String nome) {
		Logger logger = Logger.getLogger(nome);
		logger.setUseParentHandlers(false);

		ConsoleHandler handler = new ConsoleHandler();
		handler.setLevel(NIVEL);
		handler.setFormatter(new Formatter() {
			private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");

			@Override
			public String format(LogRecord r) {
				return formato.format(new Date(r.getMillis())) + " " + r.getLevel() + " " + r.getMessage() + "\n";
			}
		});

		logger.addHandler(handler);
		logger.setLevel(NIVEL);
		return logger;
	}
}
