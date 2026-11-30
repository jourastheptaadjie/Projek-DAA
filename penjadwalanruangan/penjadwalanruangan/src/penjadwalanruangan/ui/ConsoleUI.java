package penjadwalanruangan.ui;

import penjadwalanruangan.model.HasilSeleksi;
import penjadwalanruangan.model.HasilSeleksi.DetailPenolakan;
import penjadwalanruangan.model.Pengajuan;
import penjadwalanruangan.service.GreedySchedulerService;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final Scanner scanner;
    private final GreedySchedulerService schedulerService;
    private final List<Pengajuan> daftarPengajuan;
    private int autoIncrementId;
    private String namaRuangan;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.schedulerService = new GreedySchedulerService();
        this.daftarPengajuan = new ArrayList<>();
        this.autoIncrementId = 1;
        this.namaRuangan = "Lab Komputer Terpadu 01";
        muatDataContohAwal();
    }

    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            cetakHeader();
            cetakMenu();
            System.out.print("Pilih menu [0-6]: ");
            String pilihan = scanner.nextLine().trim();

            System.out.println();
            switch (pilihan) {
                case "1":
                    tampilkanDaftarPengajuan();
                    tekanEnterUntukLanjut();
                    break;
                case "2":
                    tambahPengajuan();
                    tekanEnterUntukLanjut();
                    break;
                case "3":
                    hapusPengajuan();
                    tekanEnterUntukLanjut();
                    break;
                case "4":
                    jalankanOptimasiGreedy();
                    tekanEnterUntukLanjut();
                    break;
                case "5":
                    ubahNamaRuangan();
                    tekanEnterUntukLanjut();
                    break;
                case "6":
                    resetPengajuanJadwalBaru();
                    tekanEnterUntukLanjut();
                    break;
                case "0":
                    berjalan = false;
                    System.out.println("Terima kasih. Program selesai.");
                    break;
                default:
                    System.out.println("[PERINGATAN] Pilihan tidak valid. Silakan masukkan angka 0 - 6.");
                    tekanEnterUntukLanjut();
            }
        }
        scanner.close();
    }

    private void cetakHeader() {
        System.out.println("\n================================================================================");
        System.out.println("          SISTEM OPTIMASI PENJADWALAN RUANGAN KAMPUS (ALGORITMA GREEDY)         ");
        System.out.println("================================================================================");
        System.out.printf(" Ruangan Aktif : %-35s Total Pengajuan: %d jadwal%n", namaRuangan, daftarPengajuan.size());
        System.out.println("--------------------------------------------------------------------------------");
    }

    private void cetakMenu() {
        System.out.println(" [1] Lihat Semua Pengajuan Masuk");
        System.out.println(" [2] Tambah Pengajuan Jadwal Baru");
        System.out.println(" [3] Hapus Pengajuan Jadwal");
        System.out.println(" [4] Proses & Lihat Jadwal Optimal (Greedy)");
        System.out.println(" [5] Ubah Nama Ruangan");
        System.out.println(" [6] Reset Pengajuan Jadwal Baru");
        System.out.println(" [0] Keluar");
        System.out.println("--------------------------------------------------------------------------------");
    }

    private void tampilkanDaftarPengajuan() {
        System.out.println(">> DAFTAR SELURUH PENGAJUAN PEMAKAIAN RUANGAN");
        if (daftarPengajuan.isEmpty()) {
            System.out.println("   (Belum ada pengajuan jadwal. Pilih menu [2] untuk menambahkan jadwal baru)");
            return;
        }
        cetakTabelJadwal(daftarPengajuan);
    }

    private void jalankanOptimasiGreedy() {
        System.out.println(">> HASIL OPTIMASI PENJADWALAN (EARLIEST FINISH TIME FIRST)");
        if (daftarPengajuan.isEmpty()) {
            System.out.println("   (Tidak ada data pengajuan untuk diproses. Silakan input jadwal terlebih dahulu)");
            return;
        }

        HasilSeleksi hasil = schedulerService.prosesOptimasi(daftarPengajuan);
        List<Pengajuan> diterima = hasil.getDiterima();

        System.out.println("\n1. JADWAL TERPILIH (DISETUJUI & BEBAS BENTROK):");
        cetakTabelJadwal(diterima);

        long totalMenitTerpakai = diterima.stream()
                .mapToLong(Pengajuan::getDurasiMenit)
                .sum();
        double rasioPenerimaan = (diterima.size() * 100.0) / daftarPengajuan.size();

        System.out.println("\n2. RINGKASAN STATISTIK:");
        System.out.printf("   - Jumlah Kegiatan Diakomodasi : %d dari %d pengajuan (%.1f%%)%n",
                diterima.size(), daftarPengajuan.size(), rasioPenerimaan);
        System.out.printf("   - Total Durasi Penggunaan     : %d jam %d menit (%d menit)%n",
                totalMenitTerpakai / 60, totalMenitTerpakai % 60, totalMenitTerpakai);

        System.out.println("\n3. TIMELINE PENGGUNAAN RUANGAN (07:00 - 21:00):");
        cetakTimelineVisual(diterima);

        System.out.println("\n4. JADWAL TIDAK TERAKOMODASI (DITOLAK KARENA BENTROK):");
        if (hasil.getDaftarPenolakan().isEmpty()) {
            System.out.println("   - Tidak ada jadwal yang ditolak. Semua pengajuan dapat diakomodasi!");
        } else {
            int maxDitolak = hasil.getDaftarPenolakan().stream()
                    .mapToInt(item -> item.getDitolak().getNamaKegiatan().length())
                    .max().orElse(24);
            int maxBentrok = hasil.getDaftarPenolakan().stream()
                    .mapToInt(item -> item.getBentrokDengan().getNamaKegiatan().length())
                    .max().orElse(18);

            String formatPenolakan = "   * [ID-%02d] %-" + maxDitolak + "s (%s-%s) -> Bentrok dengan [%-" + maxBentrok + "s] (%s-%s)%n";

            for (DetailPenolakan item : hasil.getDaftarPenolakan()) {
                Pengajuan ditolak = item.getDitolak();
                Pengajuan bentrok = item.getBentrokDengan();
                System.out.printf(formatPenolakan,
                        ditolak.getId(),
                        ditolak.getNamaKegiatan(),
                        ditolak.getMulai().format(TIME_FMT),
                        ditolak.getSelesai().format(TIME_FMT),
                        bentrok.getNamaKegiatan(),
                        bentrok.getMulai().format(TIME_FMT),
                        bentrok.getSelesai().format(TIME_FMT));
            }
        }
    }

    private void cetakTabelJadwal(List<Pengajuan> list) {
        int lebarKegiatan = Math.max("Nama Kegiatan".length(),
                list.stream().mapToInt(p -> p.getNamaKegiatan().length()).max().orElse(0));
        int lebarPenyelenggara = Math.max("Penyelenggara".length(),
                list.stream().mapToInt(p -> p.getPenyelenggara().length()).max().orElse(0));

        String garis = "+------+" + "-".repeat(lebarKegiatan + 2) + "+" + "-".repeat(lebarPenyelenggara + 2) + "+---------+---------+---------+";
        String formatHeader = "| %-4s | %-" + lebarKegiatan + "s | %-" + lebarPenyelenggara + "s | %-7s | %-7s | %-7s |%n";
        String formatBaris  = "| %04d | %-" + lebarKegiatan + "s | %-" + lebarPenyelenggara + "s | %-7s | %-7s | %3d mnt |%n";

        System.out.println(garis);
        System.out.printf(formatHeader, "ID", "Nama Kegiatan", "Penyelenggara", "Mulai", "Selesai", "Durasi");
        System.out.println(garis);

        for (Pengajuan p : list) {
            System.out.printf(formatBaris,
                    p.getId(),
                    p.getNamaKegiatan(),
                    p.getPenyelenggara(),
                    p.getMulai().format(TIME_FMT),
                    p.getSelesai().format(TIME_FMT),
                    p.getDurasiMenit());
        }
        System.out.println(garis);
    }

    private void cetakTimelineVisual(List<Pengajuan> terpilih) {
        LocalTime awalHari = LocalTime.of(7, 0);
        LocalTime akhirHari = LocalTime.of(21, 0);

        System.out.print("   Jam  : ");
        for (int jam = 7; jam <= 20; jam++) {
            System.out.printf("|%02d:00", jam);
        }
        System.out.println("|");

        System.out.print("   Slot : ");
        LocalTime cursor = awalHari;
        while (cursor.isBefore(akhirHari)) {
            LocalTime slotBerikutnya = cursor.plusMinutes(30);
            boolean terisi = false;
            int idAktif = 0;

            for (Pengajuan p : terpilih) {
                if (!cursor.isBefore(p.getMulai()) && cursor.isBefore(p.getSelesai())) {
                    terisi = true;
                    idAktif = p.getId();
                    break;
                }
            }

            if (terisi) {
                System.out.printf("|%02d", idAktif);
            } else {
                System.out.print("|..");
            }
            cursor = slotBerikutnya;
        }
        System.out.println("|");
        System.out.println("   Ket. : [|02|] = ID Kegiatan aktif (1 kotak = 30 menit) | [|..|] = Ruangan kosong");
    }

    private void tambahPengajuan() {
        System.out.println(">> TAMBAH PENGAJUAN JADWAL BARU");
        System.out.print("   Nama Kegiatan        : ");
        String nama = scanner.nextLine().trim();
        if (nama.isEmpty()) {
            System.out.println("[GAGAL] Nama kegiatan tidak boleh kosong.");
            return;
        }

        System.out.print("   Unit / UKM / Prodi   : ");
        String unit = scanner.nextLine().trim();
        if (unit.isEmpty()) unit = "Umum";

        LocalTime mulai = bacaWaktu("   Jam Mulai (HH:mm)    : ");
        if (mulai == null) return;

        LocalTime selesai = bacaWaktu("   Jam Selesai (HH:mm)  : ");
        if (selesai == null) return;

        if (!selesai.isAfter(mulai)) {
            System.out.println("[GAGAL] Jam selesai harus lebih akhir daripada jam mulai.");
            return;
        }

        daftarPengajuan.add(new Pengajuan(autoIncrementId++, nama, unit, mulai, selesai));
        System.out.println("[SUKSES] Pengajuan jadwal berhasil ditambahkan.");
    }

    private void hapusPengajuan() {
        tampilkanDaftarPengajuan();
        if (daftarPengajuan.isEmpty()) return;

        System.out.print("Masukkan ID jadwal yang akan dihapus: ");
        try {
            int idTarget = Integer.parseInt(scanner.nextLine().trim());
            boolean terhapus = daftarPengajuan.removeIf(p -> p.getId() == idTarget);
            if (terhapus) {
                System.out.println("[SUKSES] Jadwal dengan ID " + idTarget + " berhasil dihapus.");
            } else {
                System.out.println("[INFO] ID tidak ditemukan.");
            }
        } catch (NumberFormatException e) {
            System.out.println("[GAGAL] Input ID harus berupa angka.");
        }
    }

    private void ubahNamaRuangan() {
        System.out.print("Masukkan nama ruangan baru: ");
        String baru = scanner.nextLine().trim();
        if (!baru.isEmpty()) {
            namaRuangan = baru;
            System.out.println("[SUKSES] Nama ruangan diubah menjadi: " + namaRuangan);
        }
    }

    private void resetPengajuanJadwalBaru() {
        daftarPengajuan.clear();
        autoIncrementId = 1;
        System.out.println("[SUKSES] Seluruh daftar pengajuan telah dikosongkan (ID di-reset ke 0001).");
        System.out.println("         Silakan pilih menu [2] untuk mulai menginput pengajuan jadwal baru.");
    }

    private LocalTime bacaWaktu(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return LocalTime.parse(input, TIME_FMT);
        } catch (DateTimeParseException e) {
            System.out.println("[GAGAL] Format waktu salah. Gunakan format 24 jam HH:mm (contoh: 09:30 atau 14:00).");
            return null;
        }
    }

    private void muatDataContohAwal() {
        daftarPengajuan.clear();
        autoIncrementId = 1;

        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Praktikum Struktur Data", "Prodi Informatika", LocalTime.of(8, 0), LocalTime.of(10, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Rapat Pleno BEM", "BEM Kampus", LocalTime.of(8, 30), LocalTime.of(9, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Pelatihan Desain Grafis", "UKM Multimedia", LocalTime.of(9, 0), LocalTime.of(12, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Briefing Panitia PKKMB", "Himpunan Mahasiswa", LocalTime.of(9, 30), LocalTime.of(11, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Workshop Git & GitHub", "Komunitas OpenSource", LocalTime.of(11, 0), LocalTime.of(13, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Rapat Koordinasi Lomba", "UKM Robotika", LocalTime.of(11, 30), LocalTime.of(12, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Asistensi Basis Data", "Asisten Lab", LocalTime.of(13, 0), LocalTime.of(15, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Latihan Debat Bahasa Inggris", "UKM English Club", LocalTime.of(13, 30), LocalTime.of(16, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Evaluasi Program Kerja", "UKM Pecinta Alam", LocalTime.of(15, 0), LocalTime.of(16, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Sharing Session Alumni", "Prodi Sistem Informasi", LocalTime.of(16, 0), LocalTime.of(18, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Rapat Teknis Dies Natalis", "Panitia Kampus", LocalTime.of(16, 30), LocalTime.of(18, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Klinik Coding Malam", "Himpunan Mahasiswa", LocalTime.of(18, 30), LocalTime.of(20, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Seminar Teknologi AI", "Prodi Informatika", LocalTime.of(7, 30), LocalTime.of(9, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Rapat Divisi Humas", "BEM Kampus", LocalTime.of(10, 0), LocalTime.of(11, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Pelatihan Mikrokontroler", "UKM Robotika", LocalTime.of(12, 0), LocalTime.of(14, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Diskusi Publik Pendidikan", "BEM Fakultas", LocalTime.of(14, 0), LocalTime.of(16, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Workshop UI/UX Design", "UKM Multimedia", LocalTime.of(8, 0), LocalTime.of(11, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Rapat Persiapan Makrab", "Himpunan Mahasiswa", LocalTime.of(15, 30), LocalTime.of(17, 30)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Pelatihan Public Speaking", "UKM English Club", LocalTime.of(17, 0), LocalTime.of(19, 0)));
        daftarPengajuan.add(new Pengajuan(autoIncrementId++, "Evaluasi Kegiatan Organisasi", "BEM Kampus", LocalTime.of(19, 0), LocalTime.of(21, 0)));
    }

    private void tekanEnterUntukLanjut() {
        System.out.print("\nTekan [ENTER] untuk kembali ke menu utama...");
        scanner.nextLine();
    }
}