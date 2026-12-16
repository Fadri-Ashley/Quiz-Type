import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class Quiz {

    private static final Path FOLDER_SOAL = Path.of("soal");

    record Soal(String pertanyaan, String jawaban) {
    }

    public static void main(String[] args) throws IOException {
        List<Path> daftarFile = cariFileSoal();
        if (daftarFile.isEmpty()) {
            System.out.println("Belum ada file soal. Taruh file .txt atau .csv di folder: "
                    + FOLDER_SOAL.toAbsolutePath());
            return;
        }

        Scanner input = new Scanner(System.in);
        Path file = pilihFile(input, daftarFile);
        if (file == null)
            return;

        List<Soal> daftarSoal;
        try {
            daftarSoal = bacaSoal(file);
        } catch (IOException e) {
            System.out.println("Gagal membaca file. Pastikan disimpan dengan encoding UTF-8.");
            return;
        }
        if (daftarSoal.isEmpty()) {
            System.out.println("Tidak ada soal yang valid di file ini.");
            return;
        }

        jalankanQuiz(input, file, daftarSoal);
    }

    private static List<Path> cariFileSoal() throws IOException {
        Files.createDirectories(FOLDER_SOAL);
        try (Stream<Path> isi = Files.list(FOLDER_SOAL)) {
            return isi.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().matches(".*\\.(txt|csv)"))
                    .sorted()
                    .toList();
        }
    }

    private static Path pilihFile(Scanner input, List<Path> daftarFile) {
        System.out.println("=== Pilih Soal ===");
        for (int i = 0; i < daftarFile.size(); i++) {
            System.out.println((i + 1) + ". " + daftarFile.get(i).getFileName());
        }
        while (true) {
            System.out.print("Nomor pilihan: ");
            if (!input.hasNextLine())
                return null;
            try {
                int n = Integer.parseInt(input.nextLine().trim());
                if (n >= 1 && n <= daftarFile.size())
                    return daftarFile.get(n - 1);
            } catch (NumberFormatException e) {
                // bukan angka, minta ulang
            }
            System.out.println("Pilihan tidak valid.");
        }
    }

    // Format per baris: pertanyaan|jawaban
    private static List<Soal> bacaSoal(Path file) throws IOException {
        List<Soal> hasil = new ArrayList<>();
        List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);

        for (int i = 0; i < baris.size(); i++) {
            String b = baris.get(i).replace("\uFEFF", "").trim(); // Notepad kadang menambah BOM
            if (b.isEmpty() || b.startsWith("#"))
                continue;

            String[] bagian = b.split("\\|", 2);
            if (bagian.length < 2 || bagian[0].isBlank() || bagian[1].isBlank()) {
                System.out.println("Baris " + (i + 1) + " dilewati (format salah).");
                continue;
            }
            hasil.add(new Soal(bagian[0].trim(), bagian[1].trim()));
        }
        return hasil;
    }

    private static void jalankanQuiz(Scanner input, Path file, List<Soal> daftarSoal) throws IOException {
        StringBuilder ringkasan = new StringBuilder();

        for (int i = 0; i < daftarSoal.size(); i++) {
            Soal soal = daftarSoal.get(i);
            System.out.printf("%nSoal %d:%n%s%nJawaban Anda: ", i + 1, soal.pertanyaan());
            String jawaban = input.hasNextLine() ? input.nextLine().trim() : "";

            ringkasan.append(String.format("Soal %d: %s%nJawaban Anda: %s%nJawaban Asli: %s%n%n",
                    i + 1, soal.pertanyaan(), jawaban, soal.jawaban()));
        }

        System.out.println("\n=== Ringkasan ===\n" + ringkasan);

        String nama = file.getFileName().toString().replaceFirst("\\.[^.]+$", "");
        Path folder = Files.createDirectories(Path.of("hasil"));
        Path hasil = folder.resolve("hasil_" + nama + ".txt");
        Files.writeString(hasil, ringkasan.toString());
        System.out.println("Hasil disimpan di '" + hasil + "'.");
    }
}
