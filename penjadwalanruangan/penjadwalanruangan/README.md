# Sistem Optimasi Penjadwalan Penggunaan Ruang Kampus (Algoritma Greedy)

Aplikasi berbasis terminal (CLI) menggunakan bahasa pemrograman Java untuk menyelesaikan permasalahan bentrok jadwal pemakaian satu ruangan (ruang rapat UKM / laboratorium komputer) dalam satu hari.

## Disusun oleh

- Ilham Arya Pratama L0125015
- Kayana Humaira L0125019
- Jourast Hepta Adjie L0125104
- Rafi Akmal L0125124

## Struktur Proyek (VS Code Java Project)
```text
penjadwalanruangan/
├── .vscode/
│   └── settings.json
├── bin/
├── lib/
├── src/
│   └── penjadwalanruangan/
│       ├── Main.java
│       ├── model/
│       │   ├── Pengajuan.java
│       │   └── HasilSeleksi.java
│       ├── service/
│       │   └── GreedySchedulerService.java
│       └── ui/
│           └── ConsoleUI.java
├── .gitignore
└── README.md
```

## Pemodelan Algoritma
- **Permasalahan:** *Activity Selection Problem*
- **Pendekatan:** Algoritma Greedy (*Earliest Finish Time First*)
- **Kompleksitas Waktu:** $O(n \log n)$

## Cara Menjalankan
1. **Melalui VS Code:** Buka folder `penjadwalanruangan`, buka file `src/penjadwalanruangan/Main.java`, lalu klik tombol **Run**.
2. **Melalui Terminal:**
   ```bash
   javac -d bin src/penjadwalanruangan/model/*.java src/penjadwalanruangan/service/*.java src/penjadwalanruangan/ui/*.java src/penjadwalanruangan/Main.java
   java -cp bin penjadwalanruangan.Main
   ```
