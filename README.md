# Valilik Talep Yönetim Sistemi

Valilik stajı sırasında geliştirilen Java konsol uygulaması. Personel talep açar, yönetici teknisyene atar, teknisyen talebi işleme alır ve tamamlar.

## Teknolojiler

- Java 25 LTS; derleme için JDK 25 veya üzeri gerekir.
- Maven 3.9.16; Maven Wrapper 3.3.4 ile sürüm sabitlenmiştir.
- JUnit Jupiter 6.1.3 ve Surefire 3.6.0.
- GitHub Actions: Java 25 üzerinde `verify`.
- Spring Boot 4.1.1 servisleri, bellek depolarını ve konsol menülerini yönetir.
- Çalıştırılabilir JAR tüm bağımlılıkları içerir. Web sunucusu açılmaz.
- Varsayılan modda kayıtlar bellekte tutulur. Kalıcı kayıt için PostgreSQL profilini seçin.

## Derleme ve çalıştırma

JDK kurulum klasörünü `JAVA_HOME` olarak ayarlayın. Wrapper ilk kullanımda Maven'i, derleme de bağımlılıkları indirir; internet erişimi gerekir. Global Maven kurulumu gerekmez.

Windows CMD (JDK 25 için JAVA_HOME ayarlıysa):

```bat
mvnw.cmd verify
"%JAVA_HOME%\bin\java.exe" -jar target\valilik-talep-yonetim-sistemi-0.1.0.jar
```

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

## PostgreSQL ile kalıcı demo

Docker Desktop çalışırken proje klasöründe Windows CMD ile aşağıdaki komutları kullanın.
İlk satırdaki değeri yerel bir parola ile değiştirin. Sonraki oturumlarda aynı parolayı kullanın.

```bat
set "TALEP_DB_PASSWORD=yerel_parolanizi_yazin"
docker compose up -d --wait
mvnw.cmd verify
"%JAVA_HOME%\bin\java.exe" -jar target\valilik-talep-yonetim-sistemi-0.1.0.jar --spring.profiles.active=postgres
```

Flyway ilk açılışta tabloları kurar. Spring Data JPA şemayı doğrular.
PostgreSQL yalnızca yerel makinede 55432 portunu kullanır. Gerekirse her iki komuttan önce
`TALEP_DB_PORT` ayarlayın. `docker compose down` verileri korur. `down -v` veri birimini siler.
Bellek modundaki geçici kayıtlar PostgreSQL'e aktarılmaz.

Entegrasyon testi için ayrı, boş bir test veritabanı kullanın. Test örnek veri yazar.
`TALEP_TEST_URL` (örneğin `jdbc:postgresql://127.0.0.1:55432/talep_test`) ve
`TALEP_DB_PASSWORD` ayarlandığında `mvnw.cmd verify` yeniden açılış testini de çalıştırır.
CI bu amaçla ayrı bir PostgreSQL 17 servisi oluşturur.

## Demo hesapları

`personel`, `teknisyen`, `yonetici`, `admin` kullanıcılarının demo şifresi `1234`.
Bu hesaplar boş kullanıcı deposunda oluşturulur. Parolalar BCrypt ile özetlenir.
Her iki mod da bilinen demo hesapları içerir ve yerel geliştirme içindir.

## Mevcut işlevler

- Aktif kullanıcı doğrulama ve role göre konsol menüsü.
- Başlık, açıklama, kategori ve öncelikle talep oluşturma.
- Aynı kişinin aynı başlıklı aktif talebini tekrar açmasını engelleme.
- Oluşturan kişiye ve atanan teknisyene göre listeleme.
- Yönetici/admin tarafından aynı talep birimindeki aktif teknisyene atama.
- İşleme alma, tamamlama ve servis seviyesinde parça bekleme/iptal geçişleri.
- Önceliğe göre son tarih, durum değişikliği geçmişi ve tamamlanma zamanı.
