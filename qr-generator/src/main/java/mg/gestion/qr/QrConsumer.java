package mg.gestion.qr;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Consommateur RabbitMQ (Sprint 3 - streaming).
 * Attend les messages "nouveau patient" (ID) et genere le QR code du patient.
 */
public final class QrConsumer {

    public static void main(String[] args) throws Exception {
        Config config = Config.load();
        Path root = Paths.get(config.get("qr.root")).toAbsolutePath().normalize();
        int size = config.getInt("qr.size");

        String host = config.get("rabbit.host");
        int port = config.getInt("rabbit.port");
        String user = config.get("rabbit.user");
        String password = config.get("rabbit.password");
        String queue = config.get("rabbit.queue");

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(user);
        factory.setPassword(password);

        PatientRepository repository = new PatientRepository(config);

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();
        channel.queueDeclare(queue, true, false, false, null);
        channel.basicQos(1);

        System.out.println("[Consumer] En attente de messages. Queue=" + queue + " host=" + host + ":" + port);
        System.out.println("[Consumer] Racine QR : " + root);
        System.out.println("[Consumer] Appuyez sur Ctrl+C pour arreter.");

        DeliverCallback callback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8).trim();
            System.out.println("[Consumer] Message recu : patientId=" + message);
            try {
                int id = Integer.parseInt(message);
                Patient patient = repository.findById(id);
                if (patient == null) {
                    System.err.println("[Consumer] Patient introuvable pour id=" + id + " (message ignore)");
                } else {
                    Path directory = root.resolve("patient")
                            .resolve(String.valueOf(patient.id()))
                            .resolve("QRcode");
                    Files.createDirectories(directory);
                    Path file = directory.resolve(patient.id() + "-QRcode.jpeg");
                    String contentMode = config.get("qr.contentMode");
                    String scanPage = config.get("qr.scanPage");
                    String content = ("text".equalsIgnoreCase(contentMode) || scanPage == null || scanPage.trim().isEmpty())
                            ? patient.ficheTexte()
                            : scanPage + (scanPage.contains("?") ? "&" : "?") + "id=" + patient.id();
                    QrGenerator.write(content, file, size);
                    System.out.println("[Consumer] QR genere pour " + patient.nomComplet() + " -> " + file + " | " + content);
                }
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            } catch (Exception e) {
                System.err.println("[Consumer] Erreur traitement message '" + message + "' : " + e.getMessage());
                e.printStackTrace(System.err);
                // On rejette sans requeue pour eviter une boucle infinie sur un mauvais message.
                channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, false);
            }
        };

        channel.basicConsume(queue, false, callback, consumerTag -> { });
    }
}
