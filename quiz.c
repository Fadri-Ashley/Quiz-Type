#include <stdio.h>
#include <string.h>

#define JUMLAH_SOAL 3
#define PANJANG_JAWABAN 500

int main() {
    // Array soal
    char *soal[JUMLAH_SOAL] = {
        "What is capital city of Japan?",
        "Who is the creator of the Harry Potter series?",
        "Which planet known as red planet?"
    };
    

    // Array untuk menyimpan jawaban user
    char jawaban[JUMLAH_SOAL][PANJANG_JAWABAN];

    // Input jawaban
    for (int i = 0; i < JUMLAH_SOAL; i++) {
        printf("Soal %d:\n %s\n", i + 1, soal[i]);
        printf("\nJawaban Anda: \n");
        char baris[PANJANG_JAWABAN];
        jawaban[i][0] = '\0'; // Kosongkan jawaban sebelumnya

        while (1) {
            fgets(baris, sizeof(baris), stdin);
            // Cek apakah baris kosong (ENTER langsung)
            if (strcmp(baris, "\n") == 0) {
                break;
            }
            // Gabungkan ke jawaban[i]
            strcat(jawaban[i], baris);
        }

        // Menghapus newline dari fgets
        size_t len = strlen(jawaban[i]);
        if (len > 0 && jawaban[i][len - 1] == '\n') {
            jawaban[i][len - 1] = '\0';
        }

        printf("\n");
    }

    // Tampilkan hasil
    printf("=== Ringkasan Jawaban Anda ===\n");
    for (int i = 0; i < JUMLAH_SOAL; i++) {
        printf("Soal %d:\n %s\n", i + 1, soal[i]);
        printf("\nJawaban Anda: %s\n\n", jawaban[i]);
    }

    FILE *file = fopen("jawaban.txt", "w"); // buka file untuk ditulis
    if (file == NULL) {
        printf("Gagal membuat file.\n");
        return 1;
    }

    for (int i = 0; i < JUMLAH_SOAL; i++) {
        fprintf(file, "Soal %d:\n %s\n", i + 1, soal[i]);
        fprintf(file, "Jawaban Anda:\n%s\n\n", jawaban[i]);
    }

    fclose(file);
    printf("Jawaban Anda telah disimpan di 'jawaban.txt'.\n");

    return 0;
}
