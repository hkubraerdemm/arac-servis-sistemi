package com.klu.servis;

import com.klu.servis.dao.KullaniciDao;
import com.klu.servis.model.Kullanici;
import com.klu.servis.ui.MusteriPanel;
import com.klu.servis.ui.PersonelPanel;
import com.klu.servis.ui.UIHelper;
import com.klu.servis.ui.YoneticiPanel;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {
    private final KullaniciDao kullaniciDao = new KullaniciDao();

    @Override
    public void start(Stage primaryStage) {
        Label baslik = new Label("Araç Servis ve Bakım Yönetim Sistemi");
        baslik.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label altBilgi = new Label("Kırklareli Üniversitesi | Yazılım Mimarisi ve Tasarımı");
        altBilgi.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        TextField emailField = new TextField();
        emailField.setPromptText("E-posta adresiniz");

        PasswordField sifreField = new PasswordField();
        sifreField.setPromptText("Şifreniz");

        Label mesajLabel = new Label();
        mesajLabel.setStyle("-fx-text-fill: #dc2626;");

        Button girisBtn = new Button("Giriş Yap");
        girisBtn.setMaxWidth(Double.MAX_VALUE);
        girisBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        girisBtn.setOnAction(e -> {
            try {
                Kullanici kullanici = kullaniciDao.girisYap(emailField.getText(), sifreField.getText());
                if (kullanici != null) {
                    anaPaneliAc(primaryStage, kullanici);
                } else {
                    mesajLabel.setText("Hatalı e-posta veya şifre!");
                }
            } catch (Exception ex) {
                mesajLabel.setText("Veritabanı hatası: " + ex.getMessage());
            }
        });

        Button kayitBtn = new Button("Yeni Müşteri Kaydı Oluştur");
        kayitBtn.setMaxWidth(Double.MAX_VALUE);
        kayitBtn.setOnAction(e -> kayitPenceresiAc());

        Hyperlink sifremiUnuttumLink = new Hyperlink("Şifremi Unuttum?");
        sifremiUnuttumLink.setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold;");
        sifremiUnuttumLink.setOnAction(e -> UIHelper.sifreSifirlamaPenceresiAc(kullaniciDao));

        VBox kart = new VBox(12, baslik, altBilgi, emailField, sifreField, girisBtn, kayitBtn, sifremiUnuttumLink, mesajLabel);
        kart.setPadding(new Insets(30));
        kart.setAlignment(Pos.CENTER);
        kart.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #cbd5e1; -fx-border-radius: 10;");

        StackPane root = new StackPane(kart);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f1f5f9;");

        primaryStage.setTitle("KLU Araç Servis Sistemi - Giriş");
        primaryStage.setScene(new Scene(root, 480, 410));
        primaryStage.show();
    }

    private void kayitPenceresiAc() {
        Stage dialog = new Stage();
        dialog.setTitle("Yeni Müşteri Kaydı");

        TextField adField = new TextField(); adField.setPromptText("Ad");
        TextField soyadField = new TextField(); soyadField.setPromptText("Soyad");
        TextField emailField = new TextField(); emailField.setPromptText("E-posta");
        TextField telField = new TextField(); telField.setPromptText("Telefon (05XX...)");
        PasswordField sifreField = new PasswordField(); sifreField.setPromptText("Şifre");
        Label durumLabel = new Label();
        durumLabel.setStyle("-fx-text-fill: #dc2626;");

        Button kaydetBtn = new Button("Kaydı Tamamla");
        kaydetBtn.setMaxWidth(Double.MAX_VALUE);
        kaydetBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        kaydetBtn.setOnAction(e -> {
            if (adField.getText().isBlank() || soyadField.getText().isBlank()
                    || emailField.getText().isBlank() || sifreField.getText().isBlank()) {
                durumLabel.setText("Lütfen tüm zorunlu alanları doldurun.");
                return;
            }
            try {
                if (kullaniciDao.musteriKaydet(adField.getText(), soyadField.getText(),
                        emailField.getText(), telField.getText(), sifreField.getText())) {
                    dialog.close();
                    UIHelper.bilgiGoster("Kayıt Tamamlandı", "Müşteri kaydınız oluşturuldu. E-posta ve şifrenizle giriş yapabilirsiniz.");
                }
            } catch (Exception ex) {
                durumLabel.setText("Kayıt hatası: " + ex.getMessage());
            }
        });

        VBox box = new VBox(10, adField, soyadField, emailField, telField, sifreField, kaydetBtn, durumLabel);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 360, 340));
        dialog.show();
    }

    private void anaPaneliAc(Stage stage, Kullanici kullanici) {
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: #f8fafc;");

        VBox solMenu = new VBox(10);
        solMenu.setPadding(new Insets(18));
        solMenu.setStyle("-fx-background-color: #1e293b;");
        solMenu.setPrefWidth(250);

        Label kullaniciBilgi = new Label(kullanici.getTamAd() + "\n" + kullanici.getRolBasligi());
        kullaniciBilgi.setStyle("-fx-text-fill: #f8fafc; -fx-font-weight: bold; -fx-font-size: 13px;");
        kullaniciBilgi.setWrapText(true);
        solMenu.getChildren().addAll(kullaniciBilgi, new Separator());

        MusteriPanel musteriPanel = "MUSTERI".equals(kullanici.getRol()) ? new MusteriPanel(kullanici) : null;
        PersonelPanel personelPanel = "SERVIS_PERSONELI".equals(kullanici.getRol()) ? new PersonelPanel(kullanici) : null;
        YoneticiPanel yoneticiPanel = "YONETICI".equals(kullanici.getRol()) ? new YoneticiPanel(kullanici) : null;

        for (String menuAdi : kullanici.getYetkiliMenuler()) {
            Button menuBtn = new Button(menuAdi);
            menuBtn.setMaxWidth(Double.MAX_VALUE);
            menuBtn.setAlignment(Pos.CENTER_LEFT);
            menuBtn.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 6; -fx-cursor: hand;");
            menuBtn.setOnAction(ev -> layout.setCenter(icerikOlustur(kullanici.getRol(), menuAdi, musteriPanel, personelPanel, yoneticiPanel)));
            solMenu.getChildren().add(menuBtn);
        }

        Region bosluk = new Region();
        VBox.setVgrow(bosluk, Priority.ALWAYS);

        Button cikisBtn = new Button("Çıkış Yap");
        cikisBtn.setMaxWidth(Double.MAX_VALUE);
        cikisBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;");
        cikisBtn.setOnAction(ev -> start(stage));
        solMenu.getChildren().addAll(bosluk, cikisBtn);

        layout.setLeft(solMenu);

        // İlk açılışta kullanıcının ilk yetkili menüsünü otomatik yükle
        String ilkMenu = kullanici.getYetkiliMenuler().get(0);
        layout.setCenter(icerikOlustur(kullanici.getRol(), ilkMenu, musteriPanel, personelPanel, yoneticiPanel));

        stage.setScene(new Scene(layout, 1080, 660));
        stage.setTitle(kullanici.getRolBasligi());
    }

    private Node icerikOlustur(String rol, String menuAdi, MusteriPanel mp, PersonelPanel pp, YoneticiPanel yp) {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        Node icerik = switch (rol) {
            case "MUSTERI" -> mp.ekranGetir(menuAdi);
            case "SERVIS_PERSONELI" -> pp.ekranGetir(menuAdi);
            case "YONETICI" -> yp.ekranGetir(menuAdi);
            default -> new Label("Yetkisiz erişim.");
        };
        scroll.setContent(icerik);
        return scroll;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
