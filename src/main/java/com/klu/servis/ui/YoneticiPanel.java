package com.klu.servis.ui;

import com.klu.servis.dao.*;
import com.klu.servis.model.*;
import com.klu.servis.pattern.decorator.*;
import com.klu.servis.pattern.strategy.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class YoneticiPanel {
    private final Kullanici yonetici;
    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final AracDao aracDao = new AracDao();

    public YoneticiPanel(Kullanici yonetici) {
        this.yonetici = yonetici;
    }

    public Node ekranGetir(String menuAdi) {
        return switch (menuAdi) {
            case "Personel Yönetimi" -> personelVeKullaniciEkrani();
            case "Servis Türleri & Fiyatlar" -> servisTurleriEkrani();
            case "Tüm Randevu ve İş Emirleri" -> tumKayitlarEkrani();
            case "Servis Yoğunluk Özeti" -> finansVeYogunlukEkrani();
            default -> personelVeKullaniciEkrani();
        };
    }

    private Node personelVeKullaniciEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Kullanıcı ve Servis Personeli Yönetimi"));

        VBox formKart = UIHelper.kartOlustur();
        formKart.getChildren().add(UIHelper.altBaslikOlustur("Kullanıcı / Personel Ekle veya Seçili Kaydı Güncelle"));

        HBox satir1 = new HBox(10);
        TextField adF = new TextField(); adF.setPromptText("Ad");
        TextField soyadF = new TextField(); soyadF.setPromptText("Soyad");
        TextField emailF = new TextField(); emailF.setPromptText("E-posta");
        ComboBox<String> rolSecimBox = new ComboBox<>(FXCollections.observableArrayList("SERVIS_PERSONELI", "YONETICI", "MUSTERI"));
        rolSecimBox.setValue("SERVIS_PERSONELI");
        satir1.getChildren().addAll(adF, soyadF, emailF, rolSecimBox);

        HBox satir2 = new HBox(10);
        TextField telF = new TextField(); telF.setPromptText("Telefon");
        PasswordField sifreF = new PasswordField(); sifreF.setPromptText("Şifre (Yeni kayıt için)");
        TextField uzmanlikF = new TextField(); uzmanlikF.setPromptText("Uzmanlık Alanı (Personel ise)");
        satir2.getChildren().addAll(telF, sifreF, uzmanlikF);

        HBox filtreSatiri = new HBox(10);
        ComboBox<String> rolFiltreBox = new ComboBox<>(FXCollections.observableArrayList("TÜMÜ", "SERVIS_PERSONELI", "MUSTERI", "YONETICI"));
        rolFiltreBox.setValue("TÜMÜ");
        filtreSatiri.getChildren().addAll(new Label("Role Göre Listele:"), rolFiltreBox);

        TableView<String[]> tablo = new TableView<>();
        tablo.setPrefHeight(230);
        String[] basliklar = {"ID", "Ad", "Soyad", "E-posta", "Telefon", "Rol", "Uzmanlık Alanı"};
        for (int i = 0; i < basliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(basliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            tablo.getColumns().add(col);
        }
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tablo.getSelectionModel().selectedItemProperty().addListener((obs, oldV, secili) -> {
            if (secili != null) {
                adF.setText(secili[1]);
                soyadF.setText(secili[2]);
                emailF.setText(secili[3]);
                telF.setText(secili[4]);
                rolSecimBox.setValue(secili[5]);
                uzmanlikF.setText("-".equals(secili[6]) ? "" : secili[6]);
            }
        });

        Runnable yenile = () -> {
            try {
                tablo.setItems(FXCollections.observableArrayList(kullaniciDao.roleGoreKullanicilariGetir(rolFiltreBox.getValue())));
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        };
        yenile.run();
        rolFiltreBox.setOnAction(e -> yenile.run());

        HBox butonSatiri = new HBox(10);
        Button ekleBtn = UIHelper.yesilButon("Yeni Kullanıcı Ekle");
        ekleBtn.setOnAction(e -> {
            try {
                if (adF.getText().isBlank() || emailF.getText().isBlank() || sifreF.getText().isBlank()) {
                    UIHelper.hataGoster("Eksik Bilgi", "Ad, e-posta ve şifre zorunludur.");
                    return;
                }
                kullaniciDao.kullaniciEkle(adF.getText(), soyadF.getText(), emailF.getText(), telF.getText(), sifreF.getText(), rolSecimBox.getValue(), uzmanlikF.getText());
                adF.clear(); soyadF.clear(); emailF.clear(); telF.clear(); sifreF.clear(); uzmanlikF.clear();
                yenile.run();
                UIHelper.bilgiGoster("Başarılı", "Yeni kullanıcı sisteme eklendi.");
            } catch (Exception ex) { UIHelper.hataGoster("Kayıt Hatası", ex.getMessage()); }
        });

        Button guncelleBtn = UIHelper.birincilButon("Seçili Kaydı Güncelle");
        guncelleBtn.setOnAction(e -> {
            String[] secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen tablodan güncellenecek kişiyi seçin."); return; }
            try {
                int id = Integer.parseInt(secili[0]);
                kullaniciDao.kullaniciDetayGuncelle(id, adF.getText(), soyadF.getText(), emailF.getText(), telF.getText(), rolSecimBox.getValue(), uzmanlikF.getText());
                yenile.run();
                UIHelper.bilgiGoster("Güncellendi", "Kullanıcı bilgileri güncellendi.");
            } catch (Exception ex) { UIHelper.hataGoster("Güncelleme Hatası", ex.getMessage()); }
        });

        Button silBtn = UIHelper.tehlikeButon("Seçili Kullanıcıyı Sil");
        silBtn.setOnAction(e -> {
            String[] secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen silinecek kişiyi seçin."); return; }
            int id = Integer.parseInt(secili[0]);
            if (id == yonetici.getId()) {
                UIHelper.hataGoster("İşlem Engellendi", "Aktif oturum açtığınız kendi yönetici hesabınızı silemezsiniz.");
                return;
            }
            try {
                kullaniciDao.kullaniciSil(id);
                yenile.run();
                UIHelper.bilgiGoster("Silindi", "Kullanıcı kaydı silindi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Silme Hatası", "Bu kullanıcıya bağlı aktif randevu veya iş emri olduğu için silinemiyor.");
            }
        });

        butonSatiri.getChildren().addAll(ekleBtn, guncelleBtn, silBtn);
        formKart.getChildren().addAll(satir1, satir2, butonSatiri);
        ana.getChildren().addAll(formKart, filtreSatiri, tablo);
        return ana;
    }

    private Node servisTurleriEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Servis Türleri ve Taban Ücret Yönetimi"));

        VBox formKart = UIHelper.kartOlustur();
        HBox satir = new HBox(10);
        TextField adF = new TextField(); adF.setPromptText("Servis Türü Adı");
        TextField aciklamaF = new TextField(); aciklamaF.setPromptText("Açıklama");
        aciklamaF.setPrefWidth(250);
        TextField ucretF = new TextField(); ucretF.setPromptText("Taban Ücret (TL)");
        satir.getChildren().addAll(adF, aciklamaF, ucretF);

        TableView<ServisTuru> tablo = new TableView<>();
        TableColumn<ServisTuru, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<ServisTuru, String> c2 = new TableColumn<>("Servis Türü");
        c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAd()));
        TableColumn<ServisTuru, String> c3 = new TableColumn<>("Açıklama");
        c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAciklama()));
        TableColumn<ServisTuru, String> c4 = new TableColumn<>("Taban Ücret");
        c4.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f TL", d.getValue().getTabanUcret())));
        tablo.getColumns().addAll(c1, c2, c3, c4);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tablo.getSelectionModel().selectedItemProperty().addListener((obs, o, secili) -> {
            if (secili != null) {
                adF.setText(secili.getAd());
                aciklamaF.setText(secili.getAciklama());
                ucretF.setText(String.valueOf(secili.getTabanUcret()));
            }
        });

        Runnable yenile = () -> {
            try {
                tablo.setItems(FXCollections.observableArrayList(servisTuruDao.tumServisTurleriniGetir()));
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        };
        yenile.run();

        HBox butonlar = new HBox(10);
        Button ekleBtn = UIHelper.yesilButon("Yeni Servis Türü Ekle");
        ekleBtn.setOnAction(e -> {
            try {
                double ucret = Double.parseDouble(ucretF.getText().trim());
                servisTuruDao.servisTuruEkle(adF.getText(), aciklamaF.getText(), ucret);
                adF.clear(); aciklamaF.clear(); ucretF.clear();
                yenile.run();
                UIHelper.bilgiGoster("Eklendi", "Yeni servis türü tanımlandı.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button guncelleBtn = UIHelper.birincilButon("Seçili Türü / Fiyatı Güncelle");
        guncelleBtn.setOnAction(e -> {
            ServisTuru secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen güncellenecek servis türünü seçin."); return; }
            try {
                double ucret = Double.parseDouble(ucretF.getText().trim());
                servisTuruDao.servisTuruGuncelle(secili.getId(), adF.getText(), aciklamaF.getText(), ucret);
                yenile.run();
                UIHelper.bilgiGoster("Güncellendi", "Servis türü bilgileri ve taban ücreti güncellendi.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button silBtn = UIHelper.tehlikeButon("Seçili Türü Sil");
        silBtn.setOnAction(e -> {
            ServisTuru secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen silinecek servis türünü seçin."); return; }
            try {
                servisTuruDao.servisTuruSil(secili.getId());
                adF.clear(); aciklamaF.clear(); ucretF.clear();
                yenile.run();
                UIHelper.bilgiGoster("Silindi", "Servis türü silindi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Silme Hatası", "Bu servis türüne bağlı randevular olduğu için silinemiyor.");
            }
        });

        butonlar.getChildren().addAll(ekleBtn, guncelleBtn, silBtn);
        formKart.getChildren().addAll(satir, butonlar);
        ana.getChildren().addAll(formKart, tablo);
        return ana;
    }

    private Node tumKayitlarEkrani() {
        VBox ana = new VBox(14);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Sistemdeki Tüm Randevular ve İş Emirleri (Yönetici Kontrolü)"));

        VBox randevuKart = UIHelper.kartOlustur();
        randevuKart.getChildren().add(UIHelper.altBaslikOlustur("Tüm Randevular"));

        TextField randevuAraF = new TextField();
        randevuAraF.setPromptText("Plaka, müşteri veya duruma göre randevu ara...");

        TableView<Randevu> rTablo = new TableView<>();
        rTablo.setPrefHeight(165);
        TableColumn<Randevu, String> r1 = new TableColumn<>("ID");
        r1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<Randevu, String> r2 = new TableColumn<>("Müşteri");
        r2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMusteriAdSoyad()));
        TableColumn<Randevu, String> r3 = new TableColumn<>("Plaka");
        r3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAracPlaka()));
        TableColumn<Randevu, String> r4 = new TableColumn<>("Servis Türü");
        r4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServisTuruAdi()));
        TableColumn<Randevu, String> r5 = new TableColumn<>("Tarih / Saat");
        r5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRandevuTarihi() + " " + d.getValue().getRandevuSaati()));
        TableColumn<Randevu, String> r6 = new TableColumn<>("Durum");
        r6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum()));
        rTablo.getColumns().addAll(r1, r2, r3, r4, r5, r6);
        rTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox isEmriKart = UIHelper.kartOlustur();
        isEmriKart.getChildren().add(UIHelper.altBaslikOlustur("Tüm İş Emirleri"));

        TableView<IsEmri> ieTablo = new TableView<>();
        ieTablo.setPrefHeight(165);
        TableColumn<IsEmri, String> i1 = new TableColumn<>("İş Emri #");
        i1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<IsEmri, String> i2 = new TableColumn<>("Plaka");
        i2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlaka()));
        TableColumn<IsEmri, String> i3 = new TableColumn<>("Atanan Usta (Uzmanlık)");
        i3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPersonelAdSoyad()));
        TableColumn<IsEmri, String> i4 = new TableColumn<>("İşlemler");
        i4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getYapilacakIslemler()));
        TableColumn<IsEmri, String> i5 = new TableColumn<>("Nihai Ücret");
        i5.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f TL", d.getValue().getToplamUcret())));
        TableColumn<IsEmri, String> i6 = new TableColumn<>("Durum (State)");
        i6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum().getGorunenAd()));
        ieTablo.getColumns().addAll(i1, i2, i3, i4, i5, i6);
        ieTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TextField ieYeniUcretF = new TextField();
        ieYeniUcretF.setPromptText("Güncel Ücret (TL)");
        ieYeniUcretF.setPrefWidth(130);
        TextField ieYeniAciklamaF = new TextField();
        ieYeniAciklamaF.setPromptText("Yönetici Notu / Açıklama");
        ieYeniAciklamaF.setPrefWidth(220);

        ieTablo.getSelectionModel().selectedItemProperty().addListener((obs, o, secili) -> {
            if (secili != null) {
                ieYeniUcretF.setText(String.valueOf(secili.getToplamUcret()));
                ieYeniAciklamaF.setText(secili.getAciklama() != null ? secili.getAciklama() : "");
            }
        });

        Runnable tumunuYenile = () -> {
            try {
                List<Randevu> randevular = randevuDao.randevulariGetir(null);
                String q = randevuAraF.getText().trim().toLowerCase();
                if (!q.isEmpty()) {
                    randevular = randevular.stream().filter(r ->
                            r.getAracPlaka().toLowerCase().contains(q) ||
                                    r.getMusteriAdSoyad().toLowerCase().contains(q) ||
                                    r.getDurum().toLowerCase().contains(q)
                    ).collect(Collectors.toList());
                }
                rTablo.setItems(FXCollections.observableArrayList(randevular));
                ieTablo.setItems(FXCollections.observableArrayList(isEmriDao.isEmirleriniGetir(null)));
            } catch (Exception ex) {
                UIHelper.hataGoster("Veri Yenileme Hatası", ex.getMessage());
            }
        };
        tumunuYenile.run();
        randevuAraF.textProperty().addListener((obs, o, n) -> tumunuYenile.run());

        HBox randevuIslemSatiri = new HBox(10);
        Button rOnaylaBtn = UIHelper.birincilButon("Randevuyu Onayla");
        rOnaylaBtn.setOnAction(e -> {
            Randevu secili = rTablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen bir randevu seçin."); return; }
            try {
                randevuDao.randevuDurumGuncelle(secili.getId(), "ONAYLANDI");
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button rIptalBtn = UIHelper.tehlikeButon("Randevuyu İptal Et");
        rIptalBtn.setOnAction(e -> {
            Randevu secili = rTablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen iptal edilecek randevuyu seçin."); return; }
            try {
                randevuDao.randevuDurumGuncelle(secili.getId(), "IPTAL_EDILDI");
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button rSilBtn = new Button("Randevuyu Sil");
        rSilBtn.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6;");
        rSilBtn.setOnAction(e -> {
            Randevu secili = rTablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen silinecek randevuyu seçin."); return; }
            try {
                randevuDao.randevuSil(secili.getId());
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("Silme Hatası", "Önce bağlı iş emrini silmelisiniz."); }
        });
        randevuIslemSatiri.getChildren().addAll(rOnaylaBtn, rIptalBtn, rSilBtn);

        HBox atamaSatiri = new HBox(10);
        ComboBox<String> personelBox = new ComboBox<>();
        personelBox.setPromptText("Atanacak Usta");
        try {
            for (String[] p : kullaniciDao.roleGoreKullanicilariGetir("SERVIS_PERSONELI")) {
                personelBox.getItems().add(p[0] + " - " + p[1] + " " + p[2] + " [" + p[6] + "]");
            }
            if (!personelBox.getItems().isEmpty()) personelBox.getSelectionModel().selectFirst();
        } catch (Exception ignored) {}

        CheckBox yagCb = new CheckBox("+Yağ/Filtre");
        CheckBox balataCb = new CheckBox("+Fren Balata");
        Button isEmrineDonusturBtn = UIHelper.yesilButon("Usta Ata & İş Emri Aç");
        isEmrineDonusturBtn.setOnAction(e -> {
            Randevu secili = rTablo.getSelectionModel().getSelectedItem();
            if (secili == null || personelBox.getValue() == null) {
                UIHelper.hataGoster("Eksik Seçim", "Lütfen randevu ve usta seçin.");
                return;
            }
            if ("IS_EMRINE_DONUSTU".equals(secili.getDurum()) || "IPTAL_EDILDI".equals(secili.getDurum())) {
                UIHelper.hataGoster("Geçersiz İşlem", "Bu randevu zaten iş emrine dönüşmüş veya iptal edilmiş.");
                return;
            }
            try {
                int personelId = Integer.parseInt(personelBox.getValue().split(" - ")[0].trim());
                Arac arac = aracDao.idIleAracGetir(secili.getAracId());
                double tabanTutar = new UcretHesaplayici(new StandartBakimStrategy()).tutarHesapla(secili.getTabanUcret(), arac);
                BakimHizmeti hizmet = new TemelBakimHizmeti(secili.getServisTuruAdi(), tabanTutar);
                if (yagCb.isSelected()) hizmet = new YagFiltreDegisimiDecorator(hizmet);
                if (balataCb.isSelected()) hizmet = new FrenBalataDegisimiDecorator(hizmet);

                isEmriDao.isEmriOlustur(secili.getId(), secili.getAracId(), personelId, hizmet.getAciklama(), "Yönetici ataması", hizmet.getMaliyet());
                yagCb.setSelected(false); balataCb.setSelected(false);
                tumunuYenile.run();
                UIHelper.bilgiGoster("İş Emri Açıldı", "Usta atandı ve iş emri oluşturuldu.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });
        atamaSatiri.getChildren().addAll(personelBox, yagCb, balataCb, isEmrineDonusturBtn);
        randevuKart.getChildren().addAll(randevuAraF, rTablo, randevuIslemSatiri, atamaSatiri);

        HBox ieButonSatiri = new HBox(10);
        Button ieIlerletBtn = UIHelper.yesilButon("Aşama İlerlet (State)");
        ieIlerletBtn.setOnAction(e -> {
            IsEmri secili = ieTablo.getSelectionModel().getSelectedItem();
            if (secili == null) return;
            try {
                isEmriDao.isEmriDurumIlerlet(secili);
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("State Kuralı", ex.getMessage()); }
        });

        Button ieIptalBtn = UIHelper.tehlikeButon("İş Emrini İptal Et");
        ieIptalBtn.setOnAction(e -> {
            IsEmri secili = ieTablo.getSelectionModel().getSelectedItem();
            if (secili == null) return;
            try {
                isEmriDao.isEmriIptalEt(secili);
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("State Kuralı", ex.getMessage()); }
        });

        Button ieSilBtn = new Button("Sil");
        ieSilBtn.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6;");
        ieSilBtn.setOnAction(e -> {
            IsEmri secili = ieTablo.getSelectionModel().getSelectedItem();
            if (secili == null) return;
            try {
                isEmriDao.isEmriSil(secili.getId());
                tumunuYenile.run();
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button ieUcretGuncelleBtn = UIHelper.birincilButon("Ücret / Not Güncelle");
        ieUcretGuncelleBtn.setOnAction(e -> {
            IsEmri secili = ieTablo.getSelectionModel().getSelectedItem();
            if (secili == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen güncellenecek iş emrini seçin."); return; }
            try {
                double ucret = Double.parseDouble(ieYeniUcretF.getText().trim());
                isEmriDao.isEmriUcretVeAciklamaGuncelle(secili.getId(), ucret, ieYeniAciklamaF.getText());
                tumunuYenile.run();
                UIHelper.bilgiGoster("Güncellendi", "İş emri nihai ücreti ve notu güncellendi.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        ieButonSatiri.getChildren().addAll(ieIlerletBtn, ieIptalBtn, ieSilBtn, ieYeniUcretF, ieYeniAciklamaF, ieUcretGuncelleBtn);
        isEmriKart.getChildren().addAll(ieTablo, ieButonSatiri);

        ana.getChildren().addAll(randevuKart, isEmriKart);
        return ana;
    }

    private Node finansVeYogunlukEkrani() {
        VBox ana = new VBox(14);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Aylık / Yıllık Finansal Raporlar ve İşlem Ayrıntıları"));

        VBox filtreKart = UIHelper.kartOlustur();
        HBox filtreSatiri = new HBox(12);

        int buYil = LocalDate.now().getYear();
        ComboBox<String> yilBox = new ComboBox<>(FXCollections.observableArrayList(
                "Tümü", String.valueOf(buYil), String.valueOf(buYil - 1), String.valueOf(buYil - 2)
        ));
        yilBox.setValue("Tümü");

        ComboBox<String> ayBox = new ComboBox<>(FXCollections.observableArrayList(
                "Tümü", "01 - Ocak", "02 - Şubat", "03 - Mart", "04 - Nisan",
                "05 - Mayıs", "06 - Haziran", "07 - Temmuz", "08 - Ağustos",
                "09 - Eylül", "10 - Ekim", "11 - Kasım", "12 - Aralık"
        ));
        ayBox.setValue("Tümü");

        ComboBox<String> durumBox = new ComboBox<>(FXCollections.observableArrayList(
                "TÜMÜ", "TAMAMLANDI", "TESLIM_EDILDI", "BAKIM_DEVAM_EDIYOR", "ISLEME_ALINDI", "BEKLIYOR", "IPTAL_EDILDI"
        ));
        durumBox.setValue("TÜMÜ");

        Button raporIndirBtn = UIHelper.yesilButon("Aylık İşletme Raporu Al");

        filtreSatiri.getChildren().addAll(
                new Label("Yıl:"), yilBox,
                new Label("Ay:"), ayBox,
                new Label("İşlem Durumu:"), durumBox,
                raporIndirBtn
        );

        Label kpiLbl = new Label();
        kpiLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");
        filtreKart.getChildren().addAll(filtreSatiri, kpiLbl);

        TableView<String[]> donemTablo = new TableView<>();
        donemTablo.setPrefHeight(140);
        String[] donemBasliklar = {"Dönem (Yıl-Ay)", "Toplam İşlem", "Tamamlanan", "Kesinleşen Ciro", "Bekleyen Tutar", "Ortalama İşlem"};
        for (int i = 0; i < donemBasliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(donemBasliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            donemTablo.getColumns().add(col);
        }
        donemTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableView<String[]> detayTablo = new TableView<>();
        detayTablo.setPrefHeight(190);
        String[] detayBasliklar = {"İş #", "Tarih", "Plaka", "Araç", "Müşteri", "Telefon", "Atanan Usta (Uzmanlık)", "Yapılan İşlemler", "Durum", "Tutar"};
        for (int i = 0; i < detayBasliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(detayBasliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            detayTablo.getColumns().add(col);
        }
        detayTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox seciliDetayKart = UIHelper.kartOlustur();
        Label seciliDetayLbl = new Label("Ayrıntısını incelemek için aşağıdaki işlem dökümünden bir satır seçin.");
        seciliDetayLbl.setWrapText(true);
        seciliDetayKart.getChildren().addAll(UIHelper.altBaslikOlustur("Seçili İşlem Fatura & Kayıt Ayrıntısı"), seciliDetayLbl);

        detayTablo.getSelectionModel().selectedItemProperty().addListener((obs, o, s) -> {
            if (s != null) {
                seciliDetayLbl.setText(String.format(
                        "İş Emri #%s  |  Tarih: %s  |  Durum: %s\n" +
                                "Araç: %s - %s  |  Müşteri: %s (%s)  |  Atanan Usta: %s\n" +
                                "Uygulanan İşlemler: %s\n" +
                                "Not / Açıklama: %s  |  Toplam İşlem Tutarı: %s",
                        s[0], s[1], s[8], s[2], s[3], s[4], s[5], s[6], s[7], s[10], s[9]
                ));
            }
        });

        TableView<String[]> gecmisTablo = new TableView<>();
        gecmisTablo.setPrefHeight(150);
        String[] gecmisBasliklar = {"Kayıt #", "Plaka", "Araç", "Atanan Usta (Uzmanlık)", "Tamamlanan İşlemler", "Gelir", "Tarih"};
        for (int i = 0; i < gecmisBasliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(gecmisBasliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            gecmisTablo.getColumns().add(col);
        }
        gecmisTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Runnable raporYenile = () -> {
            try {
                Integer seciliYil = "Tümü".equals(yilBox.getValue()) ? null : Integer.parseInt(yilBox.getValue());
                Integer seciliAy = "Tümü".equals(ayBox.getValue()) ? null : Integer.parseInt(ayBox.getValue().substring(0, 2));

                double[] kpi = isEmriDao.donemKpiHesapla(seciliYil, seciliAy);
                kpiLbl.setText(String.format(
                        "Kesinleşen Ciro: %.2f TL   |   Bekleyen İş Tutarı: %.2f TL   |   Toplam İşlem: %.0f Adet   |   Ortalama Tutar: %.2f TL",
                        kpi[0], kpi[1], kpi[2], kpi[3]
                ));

                donemTablo.setItems(FXCollections.observableArrayList(isEmriDao.aylikYillikOzetGetir(seciliYil)));
                detayTablo.setItems(FXCollections.observableArrayList(isEmriDao.detayliIslemDokumuGetir(seciliYil, seciliAy, durumBox.getValue())));
                gecmisTablo.setItems(FXCollections.observableArrayList(isEmriDao.servisGecmisiniGetir(null)));
            } catch (Exception ex) {
                UIHelper.hataGoster("Rapor Hatası", ex.getMessage());
            }
        };
        raporYenile.run();

        yilBox.setOnAction(e -> raporYenile.run());
        ayBox.setOnAction(e -> raporYenile.run());
        durumBox.setOnAction(e -> raporYenile.run());

        raporIndirBtn.setOnAction(e -> {
            try {
                Integer seciliYil = "Tümü".equals(yilBox.getValue()) ? null : Integer.parseInt(yilBox.getValue());
                Integer seciliAy = "Tümü".equals(ayBox.getValue()) ? null : Integer.parseInt(ayBox.getValue().substring(0, 2));

                double[] kpi = isEmriDao.donemKpiHesapla(seciliYil, seciliAy);
                List<String[]> detayListesi = isEmriDao.detayliIslemDokumuGetir(seciliYil, seciliAy, durumBox.getValue());

                aylikIsletmeRaporuOlustur(ana, yilBox.getValue(), ayBox.getValue(), durumBox.getValue(), kpi, detayListesi);
            } catch (Exception ex) {
                UIHelper.hataGoster("Rapor Oluşturma Hatası", ex.getMessage());
            }
        });

        ana.getChildren().addAll(
                filtreKart,
                UIHelper.altBaslikOlustur("Aylık / Yıllık Dönem Özeti"), donemTablo,
                UIHelper.altBaslikOlustur("Dönem İçi Detaylı İşlem Dökümü"), detayTablo,
                seciliDetayKart,
                UIHelper.altBaslikOlustur("Tamamlanan Servis Geçmişi Kayıtları"), gecmisTablo
        );
        return ana;
    }

    private void aylikIsletmeRaporuOlustur(Node ownerNode, String yilStr, String ayStr, String durumStr,
                                           double[] kpi, List<String[]> detayListesi) throws Exception {
        String donemBaslik = ("Tümü".equals(yilStr) && "Tümü".equals(ayStr))
                ? "Tüm Dönemler Genel İşletme Raporu"
                : yilStr + " / " + ayStr + " Dönemi İşletme Raporu";

        String dosyaEki = ("Tümü".equals(yilStr) ? "TumYillar" : yilStr) + "_"
                + ("Tümü".equals(ayStr) ? "TumAylar" : ayStr.substring(0, 2));

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Aylık İşletme Raporunu Kaydet");
        fileChooser.setInitialFileName("Aylik_Isletme_Raporu_" + dosyaEki + ".html");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("HTML Rapor Dosyası (*.html)", "*.html"));

        File hedefDosya = fileChooser.showSaveDialog(ownerNode.getScene().getWindow());
        if (hedefDosya == null) {
            return;
        }

        int tamamlananAdet = 0;
        int iptalAdet = 0;
        // Usta bazlı performans özeti: [toplamIs, tamamlananIs, ciro]
        Map<String, double[]> ustaPerformans = new LinkedHashMap<>();

        StringBuilder islemSatirlari = new StringBuilder();
        for (String[] s : detayListesi) {
            String durum = s[8];
            String usta = s[6];
            double tutar = 0.0;
            try {
                tutar = Double.parseDouble(s[9].replace("TL", "").trim().replace(",", "."));
            } catch (Exception ignored) {}

            boolean tamamlandiMi = "TAMAMLANDI".equals(durum) || "TESLIM_EDILDI".equals(durum);
            if (tamamlandiMi) tamamlananAdet++;
            if ("IPTAL_EDILDI".equals(durum)) iptalAdet++;

            double[] perf = ustaPerformans.computeIfAbsent(usta, k -> new double[]{0, 0, 0});
            perf[0] += 1;
            if (tamamlandiMi) {
                perf[1] += 1;
                perf[2] += tutar;
            }

            islemSatirlari.append("<tr>")
                    .append("<td>#").append(escapeHtml(s[0])).append("</td>")
                    .append("<td>").append(escapeHtml(s[1])).append("</td>")
                    .append("<td><strong>").append(escapeHtml(s[2])).append("</strong><br><small>").append(escapeHtml(s[3])).append("</small></td>")
                    .append("<td>").append(escapeHtml(s[4])).append("<br><small>").append(escapeHtml(s[5])).append("</small></td>")
                    .append("<td>").append(escapeHtml(usta)).append("</td>")
                    .append("<td>").append(escapeHtml(s[7])).append("</td>")
                    .append("<td>").append(escapeHtml(durum)).append("</td>")
                    .append("<td style='text-align:right; font-weight:bold;'>").append(escapeHtml(s[9])).append("</td>")
                    .append("</tr>\n");
        }

        StringBuilder ustaSatirlari = new StringBuilder();
        for (Map.Entry<String, double[]> entry : ustaPerformans.entrySet()) {
            double[] p = entry.getValue();
            ustaSatirlari.append("<tr>")
                    .append("<td>").append(escapeHtml(entry.getKey())).append("</td>")
                    .append("<td style='text-align:center;'>").append((int) p[0]).append("</td>")
                    .append("<td style='text-align:center;'>").append((int) p[1]).append("</td>")
                    .append("<td style='text-align:right; font-weight:bold;'>").append(String.format("%.2f TL", p[2])).append("</td>")
                    .append("</tr>\n");
        }
        if (ustaSatirlari.isEmpty()) {
            ustaSatirlari.append("<tr><td colspan='4' style='text-align:center; color:#64748b;'>Seçili dönemde kayıt bulunamadı.</td></tr>");
        }
        if (islemSatirlari.isEmpty()) {
            islemSatirlari.append("<tr><td colspan='8' style='text-align:center; color:#64748b;'>Seçili dönemde işlem kaydı bulunamadı.</td></tr>");
        }

        String olusturmaZamani = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        String html = """
                <!DOCTYPE html>
                <html lang="tr">
                <head>
                    <meta charset="UTF-8">
                    <title>%s</title>
                    <style>
                        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; color: #1e293b; margin: 32px; background: #fff; }
                        .header { display: flex; justify-content: space-between; align-items: flex-start; border-bottom: 2px solid #1e293b; padding-bottom: 14px; margin-bottom: 22px; }
                        .header h1 { margin: 0; font-size: 22px; color: #0f172a; }
                        .header p { margin: 4px 0 0; color: #475569; font-size: 13px; }
                        .print-btn { background: #2563eb; color: #fff; border: none; padding: 10px 16px; border-radius: 6px; font-weight: bold; cursor: pointer; }
                        .kpi-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 24px; }
                        .kpi-card { border: 1px solid #cbd5e1; border-radius: 8px; padding: 14px; background: #f8fafc; }
                        .kpi-title { font-size: 12px; color: #64748b; text-transform: uppercase; }
                        .kpi-value { font-size: 18px; font-weight: bold; color: #0f766e; margin-top: 6px; }
                        h2 { font-size: 16px; margin: 22px 0 10px; color: #1e293b; border-left: 4px solid #2563eb; padding-left: 8px; }
                        table { width: 100%%; border-collapse: collapse; font-size: 12px; margin-bottom: 20px; }
                        th, td { border: 1px solid #cbd5e1; padding: 8px 10px; text-align: left; vertical-align: top; }
                        th { background: #1e293b; color: #fff; font-weight: 600; }
                        tr:nth-child(even) td { background: #f8fafc; }
                        .footer { margin-top: 28px; font-size: 11px; color: #64748b; border-top: 1px solid #e2e8f0; padding-top: 10px; }
                        @media print { .no-print { display: none; } body { margin: 12px; } }
                    </style>
                </head>
                <body>
                    <div class="header">
                        <div>
                            <h1>Araç Servis ve Bakım Yönetim Sistemi</h1>
                            <p><strong>%s</strong> | Durum Filtresi: %s</p>
                            <p>Raporu Oluşturan: %s | Oluşturma Tarihi: %s</p>
                        </div>
                        <button class="print-btn no-print" onclick="window.print()">Yazdır / PDF Kaydet</button>
                    </div>

                    <div class="kpi-grid">
                        <div class="kpi-card">
                            <div class="kpi-title">Kesinleşen Ciro</div>
                            <div class="kpi-value">%.2f TL</div>
                        </div>
                        <div class="kpi-card">
                            <div class="kpi-title">Devam Eden / Bekleyen Tutar</div>
                            <div class="kpi-value" style="color:#b45309;">%.2f TL</div>
                        </div>
                        <div class="kpi-card">
                            <div class="kpi-title">İş Emri Dağılımı</div>
                            <div class="kpi-value" style="color:#1e293b;">%.0f Toplam (%d Tamam / %d İptal)</div>
                        </div>
                        <div class="kpi-card">
                            <div class="kpi-title">Ortalama Servis Tutarı</div>
                            <div class="kpi-value" style="color:#2563eb;">%.2f TL</div>
                        </div>
                    </div>

                    <h2>Personel (Usta) Performans ve Ciro Özeti</h2>
                    <table>
                        <thead>
                            <tr>
                                <th>Servis Personeli & Uzmanlık Alanı</th>
                                <th style="text-align:center;">Atanan İş Emri</th>
                                <th style="text-align:center;">Tamamlanan İş</th>
                                <th style="text-align:right;">Kesinleşen Ciro Katkısı</th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>

                    <h2>Dönem İçi Detaylı Atölye İşlem Dökümü</h2>
                    <table>
                        <thead>
                            <tr>
                                <th>İş #</th>
                                <th>Tarih</th>
                                <th>Araç / Plaka</th>
                                <th>Müşteri</th>
                                <th>Sorumlu Usta</th>
                                <th>Uygulanan İşlemler</th>
                                <th>Durum</th>
                                <th style="text-align:right;">Tutar</th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>

                    <div class="footer">
                        Kırklareli Üniversitesi Yazılım Mühendisliği - Araç Servis ve Bakım Yönetim Sistemi Otomatik İşletme Raporu
                    </div>
                </body>
                </html>
                """.formatted(
                escapeHtml(donemBaslik),
                escapeHtml(donemBaslik),
                escapeHtml(durumStr),
                escapeHtml(yonetici.getTamAd()),
                olusturmaZamani,
                kpi[0],
                kpi[1],
                kpi[2], tamamlananAdet, iptalAdet,
                kpi[3],
                ustaSatirlari.toString(),
                islemSatirlari.toString()
        );

        Files.writeString(hedefDosya.toPath(), html, StandardCharsets.UTF_8);

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(hedefDosya.toURI());
            }
        } catch (Exception ignored) {}

        UIHelper.bilgiGoster("Rapor Oluşturuldu",
                "Aylık işletme raporu kaydedildi:\n" + hedefDosya.getAbsolutePath());
    }

    private String escapeHtml(String metin) {
        if (metin == null) return "";
        return metin.replace("&", "&" + "amp;")
                .replace("<", "&" + "lt;")
                .replace(">", "&" + "gt;")
                .replace("\"", "&" + "quot;");
    }
}
