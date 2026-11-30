package penjadwalanruangan.model;

import java.util.ArrayList;
import java.util.List;

public class HasilSeleksi {

    public static class DetailPenolakan {
        private final Pengajuan ditolak;
        private final Pengajuan bentrokDengan;

        public DetailPenolakan(Pengajuan ditolak, Pengajuan bentrokDengan) {
            this.ditolak = ditolak;
            this.bentrokDengan = bentrokDengan;
        }

        public Pengajuan getDitolak() {
            return ditolak;
        }

        public Pengajuan getBentrokDengan() {
            return bentrokDengan;
        }
    }

    private final List<Pengajuan> diterima = new ArrayList<>();
    private final List<DetailPenolakan> daftarPenolakan = new ArrayList<>();

    public List<Pengajuan> getDiterima() {
        return diterima;
    }

    public List<DetailPenolakan> getDaftarPenolakan() {
        return daftarPenolakan;
    }
}
