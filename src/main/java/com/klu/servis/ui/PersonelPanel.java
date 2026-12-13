package com.klu.servis.ui;

import com.klu.servis.dao.*;
import com.klu.servis.model.*;
import com.klu.servis.pattern.decorator.*;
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
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class PersonelPanel {
    private final Kullanici personel;
    private final AracDao aracDao = new AracDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();

    public PersonelPanel(Kullanici personel) {
        this.personel = personel;
    }

    public Node ekranGetir(String menuAdi) {
        return switch (menuAdi) {
            case "Müşteri & Araç Arama" -> musteriVeAracEkrani();
            case "Randevu Yönetimi" -> randevuYonetimEkrani();
            case "İş Emirleri" -> isEmirleriEkrani();
            case "Servis Geçmişi Sorgula" -> servisGecmisiEkrani();
            default -> randevuYonetimEkrani();
        };
    }

    private Node musteriVeAracEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Müşteri ve Araç Sorgulama / Kayıt Yönetimi"));

        HBox aramaSatir = new HBox(10);
        TextField aramaF = new TextField();
        aramaF.setPromptText("Plaka, müşteri adı, soyadı veya telefon yazın...");
        aramaF.setPrefWidth(360);
        Button araBtn = UIHelper.birincilButon("Ara");
        aramaSatir.getChildren().addAll(aramaF, araBtn);

        TableView<String[]> tablo = new TableView<>();
        tablo.setPrefHeight(210);
        String[] basliklar = {"Araç ID", "Plaka", "Araç Bilgisi", "Kilometre", "Sınıf", "Müşteri", "Telefon"};
        for (int i = 0; i < basliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(basliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            tablo.getColumns().add(col);
        }
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ComboBox<String> musteriSecimBox = new ComboBox<>();
        musteriSecimBox.setPromptText("Araç Eklenecek Müşteri");
        musteriSecimBox.setPrefWidth(240);

        Runnable listele = () -> {
            try {
                tablo.setItems(FXCollections.observableArrayList(aracDao.musteriVeAracAra(aramaF.getText())));
                musteriSecimBox.getItems().clear();
                for (String[] m : kullaniciDao.roleGoreKullanicilariGetir("MUSTERI")) {
                    musteriSecimBox.getItems().add(m[0] + " - " + m[1] + " " + m[2] + " (" + m[4] + ")");
                }
                if (!musteriSecimBox.getItems().isEmpty()) {
                    musteriSecimBox.getSelectionModel().selectFirst();
                }
            } catch (Exception ex) {
                UIHelper.hataGoster("Veri Hatası", ex.getMessage());
            }
        };
        listele.run();
        araBtn.setOnAction(e -> listele.run());

        VBox kmKart = UIHelper.kartOlustur();
        kmKart.getChildren().add(UIHelper.altBaslikOlustur("Seçili Aracın Kilometresini Güncelle"));
        HBox kmSatir = new HBox(10);
        TextField yeniKmF = new TextField();
        yeniKmF.setPromptText("Yeni Kilometre");
        Button kmBtn = UIHelper.yesilButon("Kilometreyi Güncelle");
        kmBtn.setOnAction(e -> {
            String[] secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen tablodan bir araç seçin.");
                return;
            }
            try {
                int aracId = Integer.parseInt(secili[0]);
                int km = Integer.parseInt(yeniKmF.getText().trim());
                aracDao.kilometreGuncelle(aracId, km);
                yeniKmF.clear();
                listele.run();
                UIHelper.bilgiGoster("Güncellendi", "Araç kilometresi güncellendi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });
        kmSatir.getChildren().addAll(yeniKmF, kmBtn);
        kmKart.getChildren().add(kmSatir);

        VBox yeniKayitKart = UIHelper.kartOlustur();
        yeniKayitKart.getChildren().add(UIHelper.altBaslikOlustur("Servise Gelen Yeni Müşteri veya Araç Kaydı Oluştur"));

        HBox musteriSatir = new HBox(8);
        TextField mAdF = new TextField(); mAdF.setPromptText("Müşteri Ad");
        TextField mSoyadF = new TextField(); mSoyadF.setPromptText("Soyad");
        TextField mEmailF = new TextField(); mEmailF.setPromptText("E-posta");
        TextField mTelF = new TextField(); mTelF.setPromptText("Telefon");
        PasswordField mSifreF = new PasswordField(); mSifreF.setPromptText("Geçici Şifre");
        Button mEkleBtn = UIHelper.birincilButon("Müşteri Ekle");
        mEkleBtn.setOnAction(e -> {
            try {
                if (mAdF.getText().isBlank() || mEmailF.getText().isBlank() || mSifreF.getText().isBlank()) {
                    UIHelper.hataGoster("Eksik Bilgi", "Ad, e-posta ve şifre zorunludur.");
                    return;
                }
                kullaniciDao.musteriKaydet(mAdF.getText(), mSoyadF.getText(), mEmailF.getText(), mTelF.getText(), mSifreF.getText());
                mAdF.clear(); mSoyadF.clear(); mEmailF.clear(); mTelF.clear(); mSifreF.clear();
                listele.run();
                UIHelper.bilgiGoster("Başarılı", "Yeni müşteri kaydı oluşturuldu.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Kayıt Hatası", ex.getMessage());
            }
        });
        musteriSatir.getChildren().addAll(mAdF, mSoyadF, mEmailF, mTelF, mSifreF, mEkleBtn);

        HBox aracSatir = new HBox(8);
        TextField plakaF = new TextField(); plakaF.setPromptText("Plaka"); plakaF.setPrefWidth(100);
        TextField markaF = new TextField(); markaF.setPromptText("Marka"); markaF.setPrefWidth(100);
        TextField modelF = new TextField(); modelF.setPromptText("Model"); modelF.setPrefWidth(100);
        TextField yilF = new TextField(); yilF.setPromptText("Yıl"); yilF.setPrefWidth(70);
        TextField kmF = new TextField(); kmF.setPromptText("KM"); kmF.setPrefWidth(80);
        ComboBox<String> tipBox = new ComboBox<>(FXCollections.observableArrayList("BINEK", "TICARI"));
        tipBox.setValue("BINEK");
        Button aEkleBtn = UIHelper.yesilButon("Müşteriye Araç Ekle");
        aEkleBtn.setOnAction(e -> {
            if (musteriSecimBox.getValue() == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen önce müşteri seçin.");
                return;
            }
            try {
                int musteriId = Integer.parseInt(musteriSecimBox.getValue().split(" - ")[0].trim());
                int yil = Integer.parseInt(yilF.getText().trim());
                int km = Integer.parseInt(kmF.getText().trim());
                aracDao.aracEkle(musteriId, plakaF.getText(), markaF.getText(), modelF.getText(), yil, km, tipBox.getValue());
                plakaF.clear(); markaF.clear(); modelF.clear(); yilF.clear(); kmF.clear();
                listele.run();
                UIHelper.bilgiGoster("Başarılı", "Araç seçili müşteriye tanımlandı.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Araç Kayıt Hatası", ex.getMessage());
            }
        });
        aracSatir.getChildren().addAll(musteriSecimBox, plakaF, markaF, modelF, yilF, kmF, tipBox, aEkleBtn);

        yeniKayitKart.getChildren().addAll(musteriSatir, aracSatir);
        ana.getChildren().addAll(aramaSatir, tablo, kmKart, yeniKayitKart);
        return ana;
    }

    private Node randevuYonetimEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Servis Randevuları Yönetimi ve Uzmanlığa Göre Usta Atama"));

        // Çoklu Filtreleme Çubuğu (Plaka/Müşteri + Tarih + Servis Türü)
        HBox filtreSatiri = new HBox(10);
        TextField filtreF = new TextField();
        filtreF.setPromptText("Plaka veya müşteri adı...");
        filtreF.setPrefWidth(220);

        DatePicker tarihFiltrePicker = new DatePicker();
        tarihFiltrePicker.setPromptText("Tarihe göre filtrele");
        tarihFiltrePicker.setPrefWidth(150);

        ComboBox<String> turFiltreBox = new ComboBox<>();
        turFiltreBox.getItems().add("Tüm Servis Türleri");
        try {
            for (ServisTuru st : servisTuruDao.tumServisTurleriniGetir()) {
                turFiltreBox.getItems().add(st.getAd());
            }
        } catch (Exception ignored) {}
        turFiltreBox.setValue("Tüm Servis Türleri");

        Button filtreTemizleBtn = new Button("Filtreleri Temizle");
        filtreSatiri.getChildren().addAll(filtreF, tarihFiltrePicker, turFiltreBox, filtreTemizleBtn);

        TableView<Randevu> tablo = new TableView<>();
        tablo.setPrefHeight(185);
        TableColumn<Randevu, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<Randevu, String> c2 = new TableColumn<>("Müşteri");
        c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMusteriAdSoyad()));
        TableColumn<Randevu, String> c3 = new TableColumn<>("Plaka / Araç");
        c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAracPlaka() + " - " + d.getValue().getAracBilgisi()));
        TableColumn<Randevu, String> c4 = new TableColumn<>("Servis Türü");
        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServisTuruAdi()));
        TableColumn<Randevu, String> c5 = new TableColumn<>("Tarih / Saat");
        c5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRandevuTarihi() + " " + d.getValue().getRandevuSaati()));
        TableColumn<Randevu, String> c6 = new TableColumn<>("Durum");
        c6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum()));
        tablo.getColumns().addAll(c1, c2, c3, c4, c5, c6);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Runnable yenile = () -> {
            try {
                List<Randevu> tumu = randevuDao.randevulariGetir(null);
                String q = filtreF.getText().trim().toLowerCase(Locale.forLanguageTag("tr"));
                LocalDate seciliTarih = tarihFiltrePicker.getValue();
                String seciliTur = turFiltreBox.getValue();

                tumu = tumu.stream().filter(r -> {
                    boolean metinUyumu = q.isEmpty() ||
                            r.getAracPlaka().toLowerCase(Locale.forLanguageTag("tr")).contains(q) ||
                            r.getMusteriAdSoyad().toLowerCase(Locale.forLanguageTag("tr")).contains(q);
                    boolean tarihUyumu = (seciliTarih == null) || r.getRandevuTarihi().equals(seciliTarih);
                    boolean turUyumu = (seciliTur == null || "Tüm Servis Türleri".equals(seciliTur)) ||
                            r.getServisTuruAdi().equalsIgnoreCase(seciliTur);
                    return metinUyumu && tarihUyumu && turUyumu;
                }).collect(Collectors.toList());

                tablo.setItems(FXCollections.observableArrayList(tumu));
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        };
        yenile.run();
        filtreF.textProperty().addListener((obs, oldV, newV) -> yenile.run());
        tarihFiltrePicker.setOnAction(e -> yenile.run());
        turFiltreBox.setOnAction(e -> yenile.run());
        filtreTemizleBtn.setOnAction(e -> {
            filtreF.clear();
            tarihFiltrePicker.setValue(null);
            turFiltreBox.setValue("Tüm Servis Türleri");
            yenile.run();
        });

        // Durum Kontrolü ve Tarih/Saat Güncelleme Satırı
        HBox randevuButonlar = new HBox(10);
        Button onaylaBtn = UIHelper.birincilButon("Randevuyu Onayla");
        onaylaBtn.setOnAction(e -> {
            Randevu r = tablo.getSelectionModel().getSelectedItem();
            if (r == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen bir randevu seçin."); return; }
            if (!"BEKLEMEDE".equals(r.getDurum())) {
                UIHelper.hataGoster("Durum Kuralı", "Yalnızca 'BEKLEMEDE' durumundaki randevular onaylanabilir.");
                return;
            }
            try {
                randevuDao.randevuDurumGuncelle(r.getId(), "ONAYLANDI");
                yenile.run();
                UIHelper.bilgiGoster("Onaylandı", "Randevu onaylandı.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        Button iptalBtn = UIHelper.tehlikeButon("Randevuyu İptal Et");
        iptalBtn.setOnAction(e -> {
            Randevu r = tablo.getSelectionModel().getSelectedItem();
            if (r == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen bir randevu seçin."); return; }
            if (!"BEKLEMEDE".equals(r.getDurum()) && !"ONAYLANDI".equals(r.getDurum())) {
                UIHelper.hataGoster("Durum Kuralı", "İş emrine dönüşmüş veya zaten iptal edilmiş randevu iptal edilemez.");
                return;
            }
            try {
                randevuDao.randevuDurumGuncelle(r.getId(), "IPTAL_EDILDI");
                yenile.run();
                UIHelper.bilgiGoster("İptal Edildi", "Randevu iptal edildi.");
            } catch (Exception ex) { UIHelper.hataGoster("Hata", ex.getMessage()); }
        });

        DatePicker yeniTarihPicker = new DatePicker(LocalDate.now().plusDays(1));
        yeniTarihPicker.setPrefWidth(135);
        ComboBox<String> yeniSaatBox = new ComboBox<>(FXCollections.observableArrayList(
                "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30"
        ));
        yeniSaatBox.setValue("10:00");

        Button tarihSaatGuncelleBtn = new Button("Tarih / Saat Güncelle");
        tarihSaatGuncelleBtn.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-background-radius: 6;");
        tarihSaatGuncelleBtn.setOnAction(e -> {
            Randevu r = tablo.getSelectionModel().getSelectedItem();
            if (r == null) { UIHelper.hataGoster("Seçim Yok", "Lütfen güncellenecek randevuyu seçin."); return; }
            try {
                randevuDao.randevuTarihSaatGuncelle(
                        r.getId(),
                        r.getAracId(),
                        yeniTarihPicker.getValue(),
                        LocalTime.parse(yeniSaatBox.getValue())
                );
                yenile.run();
                UIHelper.bilgiGoster("Güncellendi", "Randevu tarih ve saati güncellendi.");
            } catch (Exception ex) {
                UIHelper.hataGoster("Güncelleme Kuralı", ex.getMessage());
            }
        });

        randevuButonlar.getChildren().addAll(onaylaBtn, iptalBtn, new Separator(), yeniTarihPicker, yeniSaatBox, tarihSaatGuncelleBtn);

        VBox isEmriKart = UIHelper.kartOlustur();
        isEmriKart.getChildren().add(UIHelper.altBaslikOlustur("Seçili Randevu İçin Uzman Usta Ata ve İş Emri Aç"));

        ComboBox<String> ustaBox = new ComboBox<>();
        ustaBox.setPrefWidth(360);
        Label ustaOneriLbl = new Label("Randevu seçildiğinde servis türüne en uygun uzman usta otomatik eşleştirilir.");
        ustaOneriLbl.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");

        try {
            for (String[] p : kullaniciDao.roleGoreKullanicilariGetir("SERVIS_PERSONELI")) {
                ustaBox.getItems().add(p[0] + " - " + p[1] + " " + p[2] + " [Uzmanlık: " + p[6] + "]");
            }
            if (!ustaBox.getItems().isEmpty()) {
                ustaBox.getSelectionModel().selectFirst();
            }
        } catch (Exception ignored) {}

        tablo.getSelectionModel().selectedItemProperty().addListener((obs, oldV, secili) -> {
            if (secili != null) {
                yeniTarihPicker.setValue(secili.getRandevuTarihi());
                String saatStr = secili.getRandevuSaati().toString().substring(0, 5);
                if (yeniSaatBox.getItems().contains(saatStr)) {
                    yeniSaatBox.setValue(saatStr);
                }

                if (!ustaBox.getItems().isEmpty()) {
                    String servisAdi = secili.getServisTuruAdi().toLowerCase(Locale.forLanguageTag("tr"));
                    String ilkKelime = servisAdi.split(" ")[0];
                    String eslesen = null;
                    for (String item : ustaBox.getItems()) {
                        String lowerItem = item.toLowerCase(Locale.forLanguageTag("tr"));
                        if (lowerItem.contains(ilkKelime) ||
                                (servisAdi.contains("fren") && lowerItem.contains("fren")) ||
                                (servisAdi.contains("yağ") && lowerItem.contains("yağ")) ||
                                (servisAdi.contains("bakım") && lowerItem.contains("motor")) ||
                                (servisAdi.contains("arıza") && lowerItem.contains("elektronik"))) {
                            eslesen = item;
                            break;
                        }
                    }
                    if (eslesen != null) {
                        ustaBox.setValue(eslesen);
                        ustaOneriLbl.setText("Uzmanlık Eşleşmesi Bulundu -> Atanan Usta: " + eslesen);
                    } else {
                        ustaOneriLbl.setText("Atanacak Usta: " + ustaBox.getValue());
                    }
                }
            }
        });

        ComboBox<String> tarifeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Standart Bakım Tarifesi", "Ağır Bakım / Onarım Tarifesi (+%25)"
        ));
        tarifeBox.setValue("Standart Bakım Tarifesi");

        CheckBox yagFiltreCb = new CheckBox("Ekstra: Motor Yağı & Filtre Seti (+1.450 TL) [Decorator]");
        CheckBox frenBalataCb = new CheckBox("Ekstra: Ön/Arka Fren Balata Değişimi (+2.100 TL) [Decorator]");
        TextField personelNotF = new TextField();
        personelNotF.setPromptText("Atölye işlem açıklaması...");

        Button isEmriAcBtn = UIHelper.yesilButon("Ustayı Ata & İş Emri Oluştur");
        isEmriAcBtn.setOnAction(e -> {
            Randevu secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen iş emrine dönüştürülecek randevuyu seçin.");
                return;
            }
            if (ustaBox.getValue() == null) {
                UIHelper.hataGoster("Usta Seçilmedi", "Lütfen görevlendirilecek ustayı seçin.");
                return;
            }
            if ("IS_EMRINE_DONUSTU".equals(secili.getDurum()) || "IPTAL_EDILDI".equals(secili.getDurum())) {
                UIHelper.hataGoster("Geçersiz İşlem", "Bu randevu zaten iş emrine dönüştürülmüş veya iptal edilmiş.");
                return;
            }
            try {
                int atananUstaId = Integer.parseInt(ustaBox.getValue().split(" - ")[0].trim());
                Arac arac = aracDao.idIleAracGetir(secili.getAracId());
                UcretHesaplamaStrategy strategy = tarifeBox.getValue().startsWith("Ağır")
                        ? new AgirBakimStrategy() : new StandartBakimStrategy();
                double hesaplananTaban = new UcretHesaplayici(strategy).tutarHesapla(secili.getTabanUcret(), arac);

                BakimHizmeti hizmet = new TemelBakimHizmeti(secili.getServisTuruAdi(), hesaplananTaban);
                if (yagFiltreCb.isSelected()) {
                    hizmet = new YagFiltreDegisimiDecorator(hizmet);
                }
                if (frenBalataCb.isSelected()) {
                    hizmet = new FrenBalataDegisimiDecorator(hizmet);
                }

                isEmriDao.isEmriOlustur(
                        secili.getId(),
                        secili.getAracId(),
                        atananUstaId,
                        hizmet.getAciklama(),
                        personelNotF.getText(),
                        hizmet.getMaliyet()
                );
                personelNotF.clear();
                yagFiltreCb.setSelected(false);
                frenBalataCb.setSelected(false);
                yenile.run();
                UIHelper.bilgiGoster("İş Emri Açıldı",
                        "Atanan Usta: " + ustaBox.getValue() +
                                "\nİşlemler: " + hizmet.getAciklama() +
                                "\nToplam Tutar: " + String.format("%.2f TL", hizmet.getMaliyet()));
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });

        isEmriKart.getChildren().addAll(
                new HBox(10, new Label("Atanan Usta:"), ustaBox),
                ustaOneriLbl,
                new HBox(10, new Label("Tarife (Strategy):"), tarifeBox),
                yagFiltreCb, frenBalataCb, personelNotF, isEmriAcBtn
        );

        ana.getChildren().addAll(filtreSatiri, tablo, randevuButonlar, isEmriKart);
        return ana;
    }

    private Node isEmirleriEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Atölye İş Emirleri Yönetimi (State & Observer Desenleri)"));

        CheckBox sadeceBanaAtananCb = new CheckBox("Sadece Bana Atanan İş Emirlerini Göster (" + personel.getTamAd() + ")");

        TableView<IsEmri> tablo = new TableView<>();
        tablo.setPrefHeight(235);
        TableColumn<IsEmri, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<IsEmri, String> c2 = new TableColumn<>("Plaka");
        c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlaka()));
        TableColumn<IsEmri, String> c3 = new TableColumn<>("Atanan Usta (Uzmanlık)");
        c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPersonelAdSoyad()));
        TableColumn<IsEmri, String> c4 = new TableColumn<>("Yapılacak İşlemler");
        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getYapilacakIslemler()));
        TableColumn<IsEmri, String> c5 = new TableColumn<>("Toplam Ücret");
        c5.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f TL", d.getValue().getToplamUcret())));
        TableColumn<IsEmri, String> c6 = new TableColumn<>("Mevcut Durum (State)");
        c6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurum().getGorunenAd()));
        tablo.getColumns().addAll(c1, c2, c3, c4, c5, c6);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ListView<String> observerLog = new ListView<>();
        observerLog.setPrefHeight(115);

        Runnable yenile = () -> {
            try {
                List<IsEmri> liste = isEmriDao.isEmirleriniGetir(null);
                if (sadeceBanaAtananCb.isSelected()) {
                    liste = liste.stream()
                            .filter(ie -> ie.getPersonelAdSoyad() != null && ie.getPersonelAdSoyad().startsWith(personel.getTamAd()))
                            .collect(Collectors.toList());
                }
                tablo.setItems(FXCollections.observableArrayList(liste));
                observerLog.setItems(FXCollections.observableArrayList(MusteriBildirimObserver.getBildirimGecmisi()));
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        };
        yenile.run();
        sadeceBanaAtananCb.setOnAction(e -> yenile.run());

        HBox butonlar = new HBox(10);
        Button ilerletBtn = UIHelper.yesilButon("Sonraki Aşamaya Geçir (State İlerlet)");
        ilerletBtn.setOnAction(e -> {
            IsEmri secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen ilerletilecek iş emrini seçin.");
                return;
            }
            try {
                isEmriDao.isEmriDurumIlerlet(secili);
                yenile.run();
                if ("TAMAMLANDI".equals(secili.getDurum().getDurumKodu())) {
                    UIHelper.bilgiGoster("Bakım Tamamlandı", "Observer tetiklendi: Müşteriye kalıcı bildirim gönderildi ve araç servis geçmişine otomatik kayıt eklendi!");
                }
            } catch (IllegalStateException ise) {
                UIHelper.hataGoster("State Geçiş Kuralı", ise.getMessage());
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });

        Button iptalBtn = UIHelper.tehlikeButon("İş Emrini İptal Et");
        iptalBtn.setOnAction(e -> {
            IsEmri secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                UIHelper.hataGoster("Seçim Yok", "Lütfen iptal edilecek iş emrini seçin.");
                return;
            }
            try {
                isEmriDao.isEmriIptalEt(secili);
                yenile.run();
            } catch (IllegalStateException ise) {
                UIHelper.hataGoster("State Geçiş Kuralı", ise.getMessage());
            } catch (Exception ex) {
                UIHelper.hataGoster("Hata", ex.getMessage());
            }
        });

        butonlar.getChildren().addAll(ilerletBtn, iptalBtn);
        ana.getChildren().addAll(
                sadeceBanaAtananCb, tablo, butonlar,
                UIHelper.altBaslikOlustur("Observer Bildirim ve Geçmiş Tetikleme Kayıtları"), observerLog
        );
        return ana;
    }

    private Node servisGecmisiEkrani() {
        VBox ana = new VBox(12);
        ana.setPadding(new Insets(10));
        ana.getChildren().add(UIHelper.baslikOlustur("Araç Servis ve Bakım Geçmişi Sorgulama"));

        Label bilgiNotu = new Label("Not: İş Emirleri sekmesinde durumu 'Tamamlandı' aşamasına getirilen işlemler Observer deseni ile otomatik olarak bu tabloya eklenir.");
        bilgiNotu.setStyle("-fx-text-fill: #475569; -fx-font-style: italic;");

        HBox aramaSatir = new HBox(10);
        TextField sorguF = new TextField();
        sorguF.setPromptText("Plaka, araç, usta adı veya yapılan işleme göre sorgula...");
        sorguF.setPrefWidth(420);
        Button temizleBtn = new Button("Tümünü Göster");
        aramaSatir.getChildren().addAll(sorguF, temizleBtn);

        TableView<String[]> tablo = new TableView<>();
        String[] basliklar = {"Kayıt #", "Plaka", "Araç", "Atanan Usta (Uzmanlık)", "Yapılan İşlemler", "Toplam Ücret", "Tamamlanma Tarihi"};
        for (int i = 0; i < basliklar.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(basliklar[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            tablo.getColumns().add(col);
        }
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Runnable sorgula = () -> {
            try {
                List<String[]> tumKayitlar = isEmriDao.servisGecmisiniGetir(null);
                String q = sorguF.getText().trim().toLowerCase(Locale.forLanguageTag("tr"));
                if (!q.isEmpty()) {
                    tumKayitlar = tumKayitlar.stream().filter(satir ->
                            satir[1].toLowerCase(Locale.forLanguageTag("tr")).contains(q) ||
                                    satir[2].toLowerCase(Locale.forLanguageTag("tr")).contains(q) ||
                                    satir[3].toLowerCase(Locale.forLanguageTag("tr")).contains(q) ||
                                    satir[4].toLowerCase(Locale.forLanguageTag("tr")).contains(q)
                    ).collect(Collectors.toList());
                }
                tablo.setItems(FXCollections.observableArrayList(tumKayitlar));
            } catch (Exception ex) {
                UIHelper.hataGoster("Sorgulama Hatası", ex.getMessage());
            }
        };
        sorgula.run();

        sorguF.textProperty().addListener((obs, o, n) -> sorgula.run());
        temizleBtn.setOnAction(e -> {
            sorguF.clear();
            sorgula.run();
        });

        ana.getChildren().addAll(bilgiNotu, aramaSatir, tablo);
        return ana;
    }
}
