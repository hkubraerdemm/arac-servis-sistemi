package com.klu.servis.ui;

import com.klu.servis.dao.KullaniciDao;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Random;

public class UIHelper {

    public static Label baslikOlustur(String metin) {
        Label lbl = new Label(metin);
        lbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return lbl;
    }

    public static Label altBaslikOlustur(String metin) {
        Label lbl = new Label(metin);
        lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        return lbl;
    }

    public static VBox kartOlustur() {
        VBox kart = new VBox(10);
        kart.setPadding(new Insets(14));
        kart.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        return kart;
    }

    public static Button birincilButon(String metin) {
        Button btn = new Button(metin);
        btn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    public static Button yesilButon(String metin) {
        Button btn = new Button(metin);
        btn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    public static Button tehlikeButon(String metin) {
        Button btn = new Button(metin);
        btn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    public static void hataGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    public static void bilgiGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    public static void sifreSifirlamaPenceresiAc(KullaniciDao kullaniciDao) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Şifre Sıfırlama (Tüm Kullanıcılar)");

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label baslik = altBaslikOlustur("Hesap Doğrulama ve Yeni Şifre Belirleme");
        Label aciklama = new Label(
                "Sistemde kayıtlı e-posta adresinizi ve telefon numaranızı girerek doğrulama kodu alın."
        );
        aciklama.setWrapText(true);

        TextField emailF = new TextField();
        emailF.setPromptText("Kayıtlı E-posta Adresiniz");

        TextField telF = new TextField();
        telF.setPromptText("Kayıtlı Telefon Numaranız (Örn: 0555...)");

        Button kodGonderBtn = birincilButon("Doğrulama Kodu Gönder");

        TextField kodF = new TextField();
        kodF.setPromptText("6 Haneli Doğrulama Kodu");
        kodF.setDisable(true);

        PasswordField yeniSifreF = new PasswordField();
        yeniSifreF.setPromptText("Yeni Şifre (En az 4 karakter)");
        yeniSifreF.setDisable(true);

        PasswordField yeniSifreTekrarF = new PasswordField();
        yeniSifreTekrarF.setPromptText("Yeni Şifre (Tekrar)");
        yeniSifreTekrarF.setDisable(true);

        Button guncelleBtn = yesilButon("Şifremi Güncelle");
        guncelleBtn.setDisable(true);

        final String[] uretilenKod = {null};

        kodGonderBtn.setOnAction(e -> {
            String email = emailF.getText().trim();
            String tel = telF.getText().trim();
            if (email.isEmpty() || tel.isEmpty()) {
                hataGoster("Eksik Bilgi", "Lütfen e-posta ve telefon numaranızı girin.");
                return;
            }
            try {
                if (!kullaniciDao.emailVeTelefonDogrula(email, tel)) {
                    hataGoster("Eşleşme Bulunamadı", "Girilen e-posta ve telefon numarasına ait aktif bir kullanıcı bulunamadı.");
                    return;
                }
                int rastgele = 100000 + new Random().nextInt(900000);
                uretilenKod[0] = String.valueOf(rastgele);

                emailF.setDisable(true);
                telF.setDisable(true);
                kodGonderBtn.setDisable(true);
                kodF.setDisable(false);
                yeniSifreF.setDisable(false);
                yeniSifreTekrarF.setDisable(false);
                guncelleBtn.setDisable(false);

                bilgiGoster("Doğrulama Kodu Gönderildi",
                        tel + " numaralı telefonunuza doğrulama kodu gönderildi.\n\n[Simülasyon SMS Kodu: " + uretilenKod[0] + "]");
            } catch (Exception ex) {
                hataGoster("Veritabanı Hatası", ex.getMessage());
            }
        });

        guncelleBtn.setOnAction(e -> {
            if (uretilenKod[0] == null || !uretilenKod[0].equals(kodF.getText().trim())) {
                hataGoster("Hatalı Kod", "Girdiğiniz 6 haneli doğrulama kodu eşleşmiyor.");
                return;
            }
            String s1 = yeniSifreF.getText();
            String s2 = yeniSifreTekrarF.getText();
            if (s1.length() < 4) {
                hataGoster("Zayıf Şifre", "Yeni şifreniz en az 4 karakter olmalıdır.");
                return;
            }
            if (!s1.equals(s2)) {
                hataGoster("Şifre Uyuşmazlığı", "Girdiğiniz yeni şifreler birbiriyle eşleşmiyor.");
                return;
            }
            try {
                if (kullaniciDao.sifreSifirla(emailF.getText(), telF.getText(), s1)) {
                    bilgiGoster("Başarılı", "Şifreniz güncellendi. Yeni şifrenizle giriş yapabilirsiniz.");
                    dialog.close();
                } else {
                    hataGoster("Hata", "Şifre güncellenemedi, bilgileri kontrol edin.");
                }
            } catch (Exception ex) {
                hataGoster("Veritabanı Hatası", ex.getMessage());
            }
        });

        root.getChildren().addAll(
                baslik, aciklama,
                emailF, telF, kodGonderBtn,
                new Separator(),
                kodF, yeniSifreF, yeniSifreTekrarF, guncelleBtn
        );

        dialog.setScene(new Scene(root, 400, 420));
        dialog.showAndWait();
    }
}
