package penjadwalanruangan.model;

import java.time.Duration;
import java.time.LocalTime;

public class Pengajuan {
    private final int id;
    private final String namaKegiatan;
    private final String penyelenggara;
    private final LocalTime mulai;
    private final LocalTime selesai;

    public Pengajuan(int id, String namaKegiatan, String penyelenggara, LocalTime mulai, LocalTime selesai) {
        this.id = id;
        this.namaKegiatan = namaKegiatan;
        this.penyelenggara = penyelenggara;
        this.mulai = mulai;
        this.selesai = selesai;
    }

    public int getId() {
        return id;
    }

    public String getNamaKegiatan() {
        return namaKegiatan;
    }

    public String getPenyelenggara() {
        return penyelenggara;
    }

    public LocalTime getMulai() {
        return mulai;
    }

    public LocalTime getSelesai() {
        return selesai;
    }

    public long getDurasiMenit() {
        return Duration.between(mulai, selesai).toMinutes();
    }
}
