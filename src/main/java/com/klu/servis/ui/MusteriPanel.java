package com.klu.servis.ui;

import com.klu.servis.dao.*;
import com.klu.servis.model.*;
import com.klu.servis.pattern.observer.MusteriBildirimObserver;
import com.klu.servis.pattern.strategy.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class MusteriPanel {
    private final Kullanici musteri;
    private final AracDao aracDao = new AracDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final KullaniciDao kullaniciDao = new KullaniciDao();

    public MusteriPanel(Kullanici musteri) {
        this.musteri = musteri;
    }

    public Node ekranGetir(String menuAdi) {
        return switch (menuAdi) {
            case "Araçlarım" -> araclarimEkrani();
            case "Randevu Al" -> randevuAlEkrani();
            case "Randevularım & İş Emri Takibi" -> randevuVeIsEmriTakipEkrani();
            case "Bakım Geçmişi" -> bakimGecmisiEkrani();
            default -> araclarimEkrani();
        };
    }

    private Node araclarimEkrani() {
        VBox ana = new VBox(15);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Araçlarım ve Profil Bilgilerim"));

        VBox aracFormKart = UIHelper.kartOlustur();
        aracFormKart.getChildren().add(UIHelper.altBaslikOlustur("Araç Kaydı Oluştur veya Seçili Aracı Güncelle"));

        HBox satir1 = new HBox(10);
        TextField plakaF = new TextField(); plakaF.setPromptText("Plaka (39 ABC 123)");
        TextField markaF = new TextField(); markaF.setPromptText("Marka (Toyota)");
        TextField modelF = new TextField(); modelF.setPromptText("Model (Corolla)");
        TextField yilF = new TextField(); yilF.setPromptText("Model Yılı (2022)");
        TextField kmF = new TextField(); kmF.setPromptText("Kilometre (45000)");
        ComboBox<String> tipBox = new ComboBox<>(FXCollections.observableArrayList("BINEK", "TICARI"));
        tipBox.setValue("BINEK");
        satir1.getChildren().addAll(plakaF, markaF, modelF, yilF, kmF, tipBox);

        TableView<Arac> aracTablo = new TableView<>();
        aracTablo.setPrefHeight(210);
        TableColumn<Arac, String> cPlaka = new TableColumn<>("Plaka");
        cPlaka.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlaka()));
        TableColumn<Arac, String> cMarka = new TableColumn<>("Marka / Model");
        cMarka.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarka() + " " + d.getValue().getModel()));
        TableColumn<Arac, String> cYil = new TableColumn<>("Model Yılı");
        cYil.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getModelYili())));
        TableColumn<Arac, String> cKm = new TableColumn<>("Kilometre");
        cKm.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKilometre() + " km"));
        TableColumn<Arac, String> cTip = new TableColumn<>("Araç Sınıfı (Abstract)");
        cTip.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAracTipiAdi() + " (x" + d.getValue().getBakimKatsayisi() + ")"));
        aracTablo.getColumns().addAll(cPlaka, cMarka, cYil, cKm, cTip);
        aracTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        aracTablo.getSelectionModel().selectedItemProperty().addListener((obs, o, secili) -> {
            if (secili != null) {
                plakaF.setText(secili.getPlaka());
                markaF.setText(secili.getMarka());
                modelF.setText(secili.getModel());
                yilF.setText(String.valueOf(secili.getModelYili()));
                kmF.setText(String.valueOf(secili.getKilometre()));
                tipBox.setValue(secili.getBakimKatsayisi() > 1.0 ? "TICARI" : "BINEK");
            }
        });

        Runnable tabloyuYenile = () -> {
            try {
                aracTablo.setItems(FXCollections.observableArrayList(aracDao.musteriAraclariniGetir(musteri.getId())));
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        };
        tabloyuYenile.run();

        HBox aracButonSatir = new HBox(10);
        Button aracEkleBtn = UIHelper.birincilButon("Yeni Araç Kaydet");
        aracEkleBtn.setOnAction(e -> {
            try {
                aracFormDogrula(plakaF.getText(), markaF.getText(), modelF.getText(), yilF.getText(), kmF.getText());
                int yil = Integer.parseInt(yilF.getText().trim());
                int km = Integer.parseInt(kmF.getText().trim());
                aracDao.aracEkle(musteri.getId(), plakaF.getText(), markaF.getText(), modelF.getText(), yil, km, tipBox.getValue());
                plakaF.clear(); markaF.clear(); modelF.clear(); yilF.clear(); kmF.clear();
                tabloyuYenile.run();
                UIHelper.bilgiGoster("Başarılı", "Aracınız sisteme kaydedildi.");
            } catch (IllegalArgumentException iae) {
                UIHelper.hataGoster("Doğrulama Uyarısı", iae.getMessage());
            } catch (Exception ex) {
                UIHelper.hataGoster("Kayıt Hatası", ex.getMessage());
            }
        });

        Button aracGuncelleBtn = UIHelper.yesilButon("Seçili Aracı Güncelle");
        aracGuncelleBtn.setOnAction(e -> {
            Arac secili = aracTablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen tablodan güncellenecek aracı seçin.");
                return;
            }
            try {
                aracFormDogrula(plakaF.getText(), markaF.getText(), modelF.getText(), yilF.getText(), kmF.getText());
                int yil = Integer.parseInt(yilF.getText().trim());
                int km = Integer.parseInt(kmF.getText().trim());
                aracDao.aracGuncelle(secili.getId(), plakaF.getText(), markaF.getText(), modelF.getText(), yil, km, tipBox.getValue());
                tabloyuYenile.run();
                UIHelper.bilgiGoster("Güncellendi", "Araç bilgileriniz güncellendi.");
            } catch (IllegalArgumentException iae) {
                UIHelper.hataGoster("Doğrulama Uyarısı", iae.getMessage());
            } catch (Exception ex) {
                UIHelper.hataGoster("Güncelleme Hatası", ex.getMessage());
            }
        });

        Button aracSilBtn = UIHelper.tehlikeButon("Seçili Aracı Sil");
        aracSilBtn.setOnAction(e -> {
            Arac secili = aracTablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen tablodan silinecek aracı seçin.");
                return;
            }
            try {
                aracDao.aracSil(secili.getId());
                plakaF.clear(); markaF.clear(); modelF.clear(); yilF.clear(); kmF.clear();
                tabloyuYenile.run();
                UIHelper.bilgiGoster("Silindi", "Araç kaydı silindi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Silme Engellendi", "Bu araca ait randevu veya servis geçmişi bulunduğu için silinemiyor.");
            }
        });

        aracButonSatir.getChildren().addAll(aracEkleBtn, aracGuncelleBtn, aracSilBtn);
        aracFormKart.getChildren().addAll(satir1, aracButonSatir);

        VBox profilKart = UIHelper.kartOlustur();
        profilKart.getChildren().add(UIHelper.altBaslikOlustur("Profil ve İletişim Bilgilerim (" + musteri.getTamAd() + ")"));
        HBox profilSatir = new HBox(10);
        TextField emailF = new TextField(musteri.getEmail());
        TextField telF = new TextField(musteri.getTelefon());
        Button profilGuncelleBtn = UIHelper.yesilButon("İletişim Bilgilerini Güncelle");
        profilGuncelleBtn.setOnAction(e -> {
            String yeniEmail = emailF.getText().trim();
            String yeniTel = telF.getText().trim();
            if (!yeniEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                UIHelper.hataGoster("Geçersiz E-posta", "Lütfen geçerli bir e-posta adresi girin.");
                return;
            }
            if (yeniTel.length() < 10) {
                UIHelper.hataGoster("Geçersiz Telefon", "Lütfen geçerli bir telefon numarası girin.");
                return;
            }
            try {
                if (kullaniciDao.profilGuncelle(musteri.getId(), yeniEmail, yeniTel)) {
                    UIHelper.bilgiGoster("Güncellendi", "Profil bilgileriniz güncellendi.");
                }
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });
        profilSatir.getChildren().addAll(new Label("E-posta:"), emailF, new Label("Telefon:"), telF, profilGuncelleBtn);
        profilKart.getChildren().add(profilSatir);

        ana.getChildren().addAll(aracFormKart, aracTablo, profilKart);
        return ana;
    }

    private void aracFormDogrula(String plaka, String marka, String model, String yilStr, String kmStr) {
        String p = plaka.trim();
        if (p.length() < 5 || p.length() > 12) {
            throw new IllegalArgumentException("Plaka 5 ile 12 karakter arasında olmalıdır.");
        }
        if (marka.isBlank() || model.isBlank()) {
            throw new IllegalArgumentException("Marka ve model alanları boş bırakılamaz.");
        }
        int yil;
        int km;
        try {
            yil = Integer.parseInt(yilStr.trim());
            km = Integer.parseInt(kmStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Model yılı ve kilometre sayısal olmalıdır.");
        }
        int maksYil = LocalDate.now().getYear() + 1;
        if (yil < 1950 || yil > maksYil) {
            throw new IllegalArgumentException("Model yılı 1950 ile " + maksYil + " arasında olmalıdır.");
        }
        if (km < 0) {
            throw new IllegalArgumentException("Kilometre değeri negatif olamaz.");
        }
    }

    private Node randevuAlEkrani() {
        VBox ana = new VBox(15);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Yeni Servis Randevusu Oluştur"));

        VBox kart = UIHelper.kartOlustur();
        ComboBox<Arac> aracBox = new ComboBox<>();
        aracBox.setPromptText("Araç Seçin");
        aracBox.setPrefWidth(360);

        ComboBox<ServisTuru> servisBox = new ComboBox<>();
        servisBox.setPromptText("Servis Türü Seçin");
        servisBox.setPrefWidth(360);

        DatePicker tarihPicker = new DatePicker(LocalDate.now().plusDays(1));
        ComboBox<String> saatBox = new ComboBox<>(FXCollections.observableArrayList(
                "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30"
        ));
        saatBox.setValue("10:00");

        ComboBox<String> tarifeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Standart Bakım Tarifesi", "Ağır Bakım / Onarım Tarifesi (+%25)"
        ));
        tarifeBox.setValue("Standart Bakım Tarifesi");

        TextField aciklamaF = new TextField();
        aciklamaF.setPromptText("Şikayetiniz veya servis notunuz...");

        Label tahminiTutarLbl = new Label("Tahmini Tutar (Strategy Deseni): 0.00 TL");
        tahminiTutarLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");

        Runnable tutarHesapla = () -> {
            Arac seciliArac = aracBox.getValue();
            ServisTuru seciliServis = servisBox.getValue();
            if (seciliArac != null && seciliServis != null) {
                UcretHesaplamaStrategy strategy = tarifeBox.getValue().startsWith("Ağır")
                        ? new AgirBakimStrategy() : new StandartBakimStrategy();
                UcretHesaplayici hesaplayici = new UcretHesaplayici(strategy);
                double tutar = hesaplayici.tutarHesapla(seciliServis.getTabanUcret(), seciliArac);
                tahminiTutarLbl.setText(String.format("Tahmini Tutar (%s - %s): %.2f TL",
                        seciliArac.getAracTipiAdi(), strategy.getStratejiAdi(), tutar));
            }
        };

        aracBox.setOnAction(e -> tutarHesapla.run());
        servisBox.setOnAction(e -> tutarHesapla.run());
        tarifeBox.setOnAction(e -> tutarHesapla.run());

        try {
            aracBox.setItems(FXCollections.observableArrayList(aracDao.musteriAraclariniGetir(musteri.getId())));
            servisBox.setItems(FXCollections.observableArrayList(servisTuruDao.tumServisTurleriniGetir()));
        } catch (Exception ex) {
            UIHelper.hataGoster("Veri Yükleme Hatası", ex.getMessage());
        }

        Button randevuBtn = UIHelper.yesilButon("Randevu Oluştur");
        randevuBtn.setOnAction(e -> {
            try {
                if (aracBox.getValue() == null || servisBox.getValue() == null || tarihPicker.getValue() == null) {
                    UIHelper.hataGoster("Eksik Seçim", "Lütfen araç, servis türü ve tarih seçin.");
                    return;
                }
                randevuDao.randevuOlustur(
                        musteri.getId(),
                        aracBox.getValue().getId(),
                        servisBox.getValue().getId(),
                        tarihPicker.getValue(),
                        LocalTime.parse(saatBox.getValue()),
                        aciklamaF.getText()
                );
                aciklamaF.clear();
                UIHelper.bilgiGoster("Randevu Oluşturuldu", "Servis randevunuz başarıyla kaydedildi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Randevu Kuralı Uyarısı", ex.getMessage());
            }
        });

        kart.getChildren().addAll(
                new Label("Araç Seçimi:"), aracBox,
                new Label("Servis Türü:"), servisBox,
                new HBox(10, new Label("Tarih:"), tarihPicker, new Label("Saat:"), saatBox),
                new Label("Bakım Tarifesi (Strategy):"), tarifeBox,
                new Label("Açıklama:"), aciklamaF,
                tahminiTutarLbl,
                randevuBtn
        );
        ana.getChildren().add(kart);
        return ana;
    }

    private Node randevuVeIsEmriTakipEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Randevularım ve Canlı İş Emri Takibi"));

        TableView<Randevu> randevuTablo = new TableView<>();
        randevuTablo.setPrefHeight(160);
        TableColumn<Randevu, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<Randevu, String> c2 = new TableColumn<>("Plaka");
        c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAracPlaka()));
        TableColumn<Randevu, String> c3 = new TableColumn<>("Servis Türü");
        c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServisTuruAdi()));
        TableColumn<Randevu, String> c4 = new TableColumn<>("Tarih / Saat");
        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRandevuTarihi() + " " + d.getValue().getRandevuSaati()));
        TableColumn<Randevu, String> c5 = new TableColumn<>("Durum");
        c5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum()));
        randevuTablo.getColumns().addAll(c1, c2, c3, c4, c5);
        randevuTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableView<IsEmri> isEmriTablo = new TableView<>();
        isEmriTablo.setPrefHeight(160);
        TableColumn<IsEmri, String> ie1 = new TableColumn<>("İş Emri #");
        ie1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<IsEmri, String> ie2 = new TableColumn<>("Plaka");
        ie2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlaka()));
        TableColumn<IsEmri, String> ieUsta = new TableColumn<>("Atanan Usta (Uzmanlık)");
        ieUsta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPersonelAdSoyad()));
        TableColumn<IsEmri, String> ie3 = new TableColumn<>("Yapılan İşlemler");
        ie3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getYapilacakIslemler()));
        TableColumn<IsEmri, String> ie4 = new TableColumn<>("Tutar");
        ie4.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f TL", d.getValue().getToplamUcret())));
        TableColumn<IsEmri, String> ie5 = new TableColumn<>("Güncel Durum (State)");
        ie5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum().getGorunenAd()));
        isEmriTablo.getColumns().addAll(ie1, ie2, ieUsta, ie3, ie4, ie5);
        isEmriTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ListView<String> bildirimList = new ListView<>();
        bildirimList.setPrefHeight(100);

        Runnable yenile = () -> {
            try {
                randevuTablo.setItems(FXCollections.observableArrayList(randevuDao.randevulariGetir(musteri.getId())));
                isEmriTablo.setItems(FXCollections.observableArrayList(isEmriDao.isEmirleriniGetir(musteri.getId())));
                bildirimList.setItems(FXCollections.observableArrayList(MusteriBildirimObserver.getMusteriBildirimleri(musteri.getId())));
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        };
        yenile.run();

        Button iptalBtn = UIHelper.tehlikeButon("Seçili Randevuyu İptal Et");
        iptalBtn.setOnAction(e -> {
            Randevu secili = randevuTablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen iptal edilecek randevuyu seçin.");
                return;
            }
            if (!"BEKLEMEDE".equals(secili.getDurum()) && !"ONAYLANDI".equals(secili.getDurum())) {
                UIHelper.hataGoster("İşlem Engellendi", "İş emrine dönüşmüş veya zaten iptal edilmiş randevu iptal edilemez.");
                return;
            }
            try {
                randevuDao.randevuDurumGuncelle(secili.getId(), "IPTAL_EDILDI");
                yenile.run();
                UIHelper.bilgiGoster("İptal Edildi", "Randevunuz iptal edildi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });

        ana.getChildren().addAll(
                UIHelper.altBaslikOlustur("Randevularım"), randevuTablo, iptalBtn,
                UIHelper.altBaslikOlustur("Aktif İş Emirlerim"), isEmriTablo,
                UIHelper.altBaslikOlustur("Bana Özel Bildirimler (Kalıcı Observer Kayıtları)"), bildirimList
        );
        return ana;
    }

    private Node bakimGecmisiEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Araçlarımın Tamamlanan Bakım ve Onarım Geçmişi"));

        TableView<String[]> tablo = new TableView<>();
        String[] basliklar = {"Kayıt #", "Plaka", "Araç", "Atanan Usta (Uzmanlık)", "Yapılan İşlemler", "Ödenen Ücret", "Tamamlanma Tarihi"};
        for (int i = 0; i < basliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(basliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            tablo.getColumns().add(col);
        }
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        try {
            tablo.setItems(FXCollections.observableArrayList(isEmriDao.servisGecmisiniGetir(musteri.getId())));
        } catch (Exception ex) {
            UIHelper.hataGoster("Hata", ex.getMessage());
        }

        ana.getChildren().add(tablo);
        return ana;
    }
}
