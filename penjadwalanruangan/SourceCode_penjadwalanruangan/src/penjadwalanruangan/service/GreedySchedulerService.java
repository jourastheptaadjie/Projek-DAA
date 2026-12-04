package penjadwalanruangan.service;

import penjadwalanruangan.model.HasilSeleksi;
import penjadwalanruangan.model.HasilSeleksi.DetailPenolakan;
import penjadwalanruangan.model.Pengajuan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GreedySchedulerService {

    public HasilSeleksi prosesOptimasi(List<Pengajuan> daftarPengajuan) {
        HasilSeleksi hasil = new HasilSeleksi();
        if (daftarPengajuan == null || daftarPengajuan.isEmpty()) {
            return hasil;
        }

        List<Pengajuan> terurut = new ArrayList<>(daftarPengajuan);

        terurut.sort(Comparator
                .comparing(Pengajuan::getSelesai)
                .thenComparing(Pengajuan::getMulai));

        Pengajuan terpilihTerakhir = terurut.get(0);
        hasil.getDiterima().add(terpilihTerakhir);

        for (int i = 1; i < terurut.size(); i++) {
            Pengajuan kandidat = terurut.get(i);

            if (!kandidat.getMulai().isBefore(terpilihTerakhir.getSelesai())) {
                hasil.getDiterima().add(kandidat);
                terpilihTerakhir = kandidat;
            } else {
                hasil.getDaftarPenolakan().add(new DetailPenolakan(kandidat, terpilihTerakhir));
            }
        }

        return hasil;
    }
}
