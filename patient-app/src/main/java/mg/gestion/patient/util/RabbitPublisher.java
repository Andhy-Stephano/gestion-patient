package mg.gestion.patient.util;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Publication d'un message RabbitMQ quand un nouveau patient est cree.
 * Le message contient uniquement l'ID du patient.
 */
public final class RabbitPublisher {

    public static final String DEFAULT_QUEUE = "patient.nouveau";

    private static String host = "localhost";
    private static int port = 5672;
    private static String user = "admin";
    private static String password = "changez_moi";
    private static String queue = DEFAULT_QUEUE;

    static {
        loadConfiguration();
    }

    private RabbitPublisher() {
    }

    private static void loadConfiguration() {
        try (InputStream in = RabbitPublisher.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                return;
            }
            Properties properties = new Properties();
            properties.load(in);
            host = properties.getProperty("rabbit.host", host);
            String portValue = properties.getProperty("rabbit.port", String.valueOf(port));
            port = Integer.parseInt(portValue.trim());
            user = properties.getProperty("rabbit.user", user);
            password = properties.getProperty("rabbit.password", password);
            queue = properties.getProperty("rabbit.queue", queue);
        } catch (Exception e) {
            System.err.println("[RabbitMQ] Lecture de la configuration impossible : " + e.getMessage());
        }
    }

    public static void publierNouveauPatient(int patientId) {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(user);
        factory.setPassword(password);

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {
            channel.queueDeclare(queue, true, false, false, null);
            String message = String.valueOf(patientId);
            channel.basicPublish("", queue, MessageProperties.PERSISTENT_TEXT_PLAIN,
                    message.getBytes(StandardCharsets.UTF_8));
            System.out.println("[RabbitMQ] Message envoye queue=" + queue + " patientId=" + message);
        } catch (Exception e) {
            // La sauvegarde en base est deja faite : on journalise l'echec sans bloquer l'utilisateur.
            System.err.println("[RabbitMQ] Publication impossible (patientId=" + patientId + ") : " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }
}
