# Valilik Talep Yönetim Sistemi

Valilik stajı sırasında geliştirilen Java konsol uygulaması. Personel talep açar, yönetici teknisyene atar, teknisyen talebi işleme alır ve tamamlar.

## Teknolojiler

- Java 25 LTS; derleme için JDK 25 veya üzeri gerekir.
- Maven 3.9.16; Maven Wrapper 3.3.4 ile sürüm sabitlenmiştir.
- JUnit Jupiter 6.1.3 ve Surefire 3.6.0.
- GitHub Actions: Java 25 üzerinde `verify`.
- Çalışma zamanında harici kütüphane yok; kayıtlar bellekte tutulur.

## Derleme ve çalıştırma

JDK kurulum klasörünü `JAVA_HOME` olarak ayarlayın. Wrapper ilk kullanımda Maven'i, derleme de bağımlılıkları indirir; internet erişimi gerekir. Global Maven kurulumu gerekmez.

Windows PowerShell:

```powershell
$env:JAVA_HOME = 'C:\JDK\jdk-25' # Kendi JDK kurulum yolunuz
.\mvnw.cmd --batch-mode --no-transfer-progress verify
& "$env:JAVA_HOME/bin/java.exe" -jar target/valilik-talep-yonetim-sistemi-0.1.0.jar
```

Bu inceleme sırasında indirilen yerel araçları kullanmak için, proje kökünde:

```powershell
$env:JAVA_HOME = (Resolve-Path '.tools/jdk-25.0.4.1+1').Path
$env:MAVEN_USER_HOME = (Resolve-Path '.tools').Path
.\mvnw.cmd '-Dmaven.repo.local=.tools/m2' --batch-mode --no-transfer-progress verify
& "$env:JAVA_HOME/bin/java.exe" -jar target/valilik-talep-yonetim-sistemi-0.1.0.jar
```

`.tools/` Git'e dahil edilmez; başka bilgisayarda JDK ayrıca kurulmalıdır. Sistem PATH'inde eski Java bulunsa bile yukarıdaki komutlar seçilen JDK'yı kullanır.

Linux/macOS:

```bash
export JAVA_HOME=/path/to/jdk-25
bash mvnw --batch-mode --no-transfer-progress verify
"$JAVA_HOME/bin/java" -jar target/valilik-talep-yonetim-sistemi-0.1.0.jar
```

## Demo hesapları

`personel`, `teknisyen`, `yonetici`, `admin` kullanıcılarının demo şifresi `1234`.
Bu hesaplar her yeni uygulama oturumunda bellekte oluşturulur. Şifreler halen düz metin karşılaştırılır; gerçek kullanım öncesi değiştirilmelidir.

## Mevcut işlevler

- Aktif kullanıcı doğrulama ve role göre konsol menüsü.
- Başlık, açıklama, kategori ve öncelikle talep oluşturma.
- Aynı kişinin aynı başlıklı aktif talebini tekrar açmasını engelleme.
- Oluşturan kişiye ve atanan teknisyene göre listeleme.
- Yönetici/admin tarafından aynı talep birimindeki aktif teknisyene atama.
- İşleme alma, tamamlama ve servis seviyesinde parça bekleme/iptal geçişleri.
- Önceliğe göre son tarih, durum değişikliği geçmişi ve tamamlanma zamanı.

## Eksikler ve doğrulama

CSV depoları, kullanıcı/birim yönetimi servisleri, rapor ve bildirim servisleri henüz boş iskeletlerdir. `data/` dosyaları boştur ve uygulama bunları kullanmaz. Veriler uygulama kapanınca kaybolur. Admin için ayrı yönetim ekranı yoktur. Birim yetkilendirmesi eksiktir.

Yeni `ApplicationWorkflowTest` içinde 10 çalışan test bulunur; önceki test dosyaları boş iskelettir. Testler mevcut demo işlevlerini doğrular, tüm güvenlik ve kalıcılık ihtiyaçlarını kapsamaz. Test bulunmazsa derleme başarısız olur.

Ayrıntılı, önceliklendirilmiş iş listesi ve doğrulama kaydı: [PROJE_INCELEME.md](PROJE_INCELEME.md).
