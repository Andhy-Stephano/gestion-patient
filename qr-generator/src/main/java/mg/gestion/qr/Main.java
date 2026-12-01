package mg.gestion.qr;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Programme autonome de generation des QR codes.
 *
 * Convention de sortie :
 *   &lt;racine&gt;/patient/&lt;id&gt;/QRcode/&lt;id&gt;-QRcode.jpeg
 *
 * Contenu encode : &lt;qr.scanPage&gt;?id=&lt;id&gt; (page PHP de scan).
 *
 * Usage :
 *   java -cp "dist/qr-generator.jar;lib/*" mg.gestion.qr.Main        (tous les patients)
 *   java -cp "dist/qr-generator.jar;lib/*" mg.gestion.qr.Main 3      (un seul patient)
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        Config config = Config.load();
        Path root = Paths.get(config.get("qr.root")).toAbsolutePath().normalize();
        String scanPage = config.get("qr.scanPage");
        int size = config.getInt("qr.size");

        PatientRepository repository = new PatientRepository(config);
        List<Patient> patients;
        if (args.length > 0 && args[0].matches("\\d+")) {
            Patient patient = repository.findById(Integer.parseInt(args[0]));
            patients = patient == null ? List.of() : List.of(patient);
        } else {
            patients = repository.findAll();
        }

        if (patients.isEmpty()) {
            System.out.println("Aucun patient a traiter.");
            return;
        }

        System.out.println("Racine QR : " + root);
        for (Patient patient : patients) {
            Path directory = root.resolve("patient")
                    .resolve(String.valueOf(patient.id()))
                    .resolve("QRcode");
            Files.createDirectories(directory);
            Path file = directory.resolve(patient.id() + "-QRcode.jpeg");

            String content = scanPage + (scanPage.contains("?") ? "&" : "?") + "id=" + patient.id();
            QrGenerator.write(content, file, size);
            System.out.println("[OK] " + patient.nomComplet() + " -> " + file + " | " + content);
        }
    }
}
