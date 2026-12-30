# Valilik Talep Yönetim Sistemi

[![Java CI](https://github.com/HarunBilgeGH/valilik-talep-yonetim-sistemi/actions/workflows/java-ci.yml/badge.svg?branch=main)](https://github.com/HarunBilgeGH/valilik-talep-yonetim-sistemi/actions/workflows/java-ci.yml)
[![SonarCloud](https://sonarcloud.io/api/project_badges/measure?project=HarunBilgeGH_valilik-talep-yonetim-sistemi&metric=alert_status)](https://sonarcloud.io/dashboard?id=HarunBilgeGH_valilik-talep-yonetim-sistemi)

Bu projedeki amacım, kurum içinde açılan bir destek talebinin kime atandığını, hangi aşamada olduğunu ve nasıl sonuçlandığını tek bir yerden takip edebilmekti.

## Geliştirme süreci

Bu projeye valilikte staj yaparken başladım. İlk olarak Java ile konsol üzerinden çalışan bir talep yönetim sistemi geliştirdim. Daha sonra Spring Boot’a geçiş, PostgreSQL entegrasyonu, testler ve kod kalitesi konularında yapay zekâ desteği aldım. Web arayüzünü ise React ve TypeScript ile Codex’e hazırlattım.

## Bir talep nasıl ilerliyor?

Diyelim ki ikinci kattaki yazıcı sürekli kâğıt sıkıştırıyor. Projeyi denerken kullandığım örneklerden biri de buydu.

1. **Personel** “Yazıcı çıktı vermiyor” başlığıyla bir talep açıyor. Açıklamaya sorunu yazıp kategori ve öncelik seçiyor.
2. **Birim yöneticisi** talebi inceliyor. Önce onaylayıp daha sonra atayabiliyor ya da doğrudan kendi birimindeki bir teknisyene yönlendirebiliyor.
3. **Teknisyen** kendisine gelen bildirimi görüp işi başlatıyor. Yedek parça gerekiyorsa talebi beklemeye alıyor. Parça geldiğinde işe devam edip yaptığı işlemi yorum olarak ekliyor ve talebi tamamlıyor.
4. **Personel** aynı talep numarası üzerinden durum değişikliklerini ve teknisyenin yazdığı yorumu görebiliyor.

![Birim yöneticisinin ekranında örnek yazıcı talebi, filtreler ve atama seçenekleri](docs/images/talep-merkezi.png)

*Örnek verilerle çalışan yerel demoda birim yöneticisinin ekranı. R-0001 numaralı talep henüz bir teknisyene atanmadı.*

## Projeyi nasıl çalıştırabilirim?

İlk kurulum için **JDK 25**, **Node.js 24** ve **pnpm 11.25.0** gerekiyor. `JAVA_HOME` değişkenini JDK klasörüne ayarlayın. Maven Wrapper projeye dâhil. Bellek modunda denemek için veritabanı kurmanıza gerek yok.

### Windows’ta hızlı başlangıç

1. Proje klasöründeki [Baslat.cmd](Baslat.cmd) dosyasına çift tıklayın. İlk derleme biraz sürebilir.
2. Açılan pencereyi kapatmayın. Tarayıcı otomatik açılmazsa [giriş ekranına](http://127.0.0.1:8080/) gidin.
3. Aşağıdaki hesaplardan biriyle giriş yapın. Uygulamayı durdurmak için komut penceresinde `Ctrl+C` kullanın.

`index.html` dosyası tek başına Java sunucusunu başlatamaz. Kaynak kodda değişiklik yaptıysanız sunucuyu durdurup proje klasöründe CMD üzerinden `Baslat.cmd build` çalıştırın.

### Demo hesapları

Kullanıcı kaydı yoksa uygulama örnek hesapları oluşturur. Dört hesabın da demo parolası `1234`.

| Kullanıcı adı | Rol | Panelde yapabilecekleri |
| --- | --- | --- |
| `personel` | Personel | Kendi taleplerini açar, takip eder ve henüz işlem görmemiş talebini geri çeker. |
| `yonetici` | Birim yöneticisi | Kendi birimindeki talepleri onaylar, reddeder veya teknisyene atar. |
| `teknisyen` | Teknisyen | Kendisine atanan işleri başlatır, parça beklemeye alır ve tamamlar. |
| `admin` | Sistem yöneticisi | Tüm talepleri görür, kullanıcıları ve birimleri yönetir. |

İlk denemede `personel` hesabıyla talep açıp çıkış yapın. Sunucuyu kapatmadan sırasıyla `yonetici` ve `teknisyen` hesaplarına geçerseniz aynı talebin farklı ekranlarda nasıl göründüğünü inceleyebilirsiniz.

> **Bu sürümü yerel demo için hazırladım.** Varsayılan ayarlarda sunucu yalnızca bu bilgisayardan erişilebilir. Uygulamayı kapattığınızda bellekteki kayıtlar silinir. Demo hesaplarıyla gerçek kurum verisi kullanmayın.

## Talep takibinde nelere dikkat ettim?

- **Yetki kontrolü.** Kullanıcının hangi talepleri görebileceğini sunucuda kontrol ediyorum. Örneğin bir yönetici başka bir birime ait talebin numarasını bilse bile o talebi atayamıyor.
- **Tekrarlanan talepler.** Aynı kişi aynı başlıkla ikinci bir açık talep oluşturamıyor. Önceki talep kapandıktan sonra sorun tekrarlanırsa yeni kayıt açabiliyor.
- **Hedef süre.** Kritik taleplere 4 saat, yüksek öncelikli taleplere 1 gün, orta öncelikli taleplere 3 gün, düşük öncelikli taleplere 7 gün süre tanımladım. Süre talep açıldığı anda başlıyor ve parça beklerken de işlemeye devam ediyor.
- **Arama ve raporlama.** Talep numarası, başlık, açıklama veya talebi açan kişi üzerinden arama yapılabiliyor. Filtreler değiştiğinde sayaçlar ve birimlere göre dağılım da ekranda kalan taleplere göre güncelleniyor.

## Projede kullanılan teknolojiler

| Teknoloji | Ne için kullanılıyor? |
| --- | --- |
| Java 25 ve Spring Boot 4.1.1 | Talep işlemlerini, oturum yönetimini ve web servislerini geliştirmek için |
| React 19, TypeScript ve Vite | Kullanıcı panellerini oluşturmak ve web arayüzünü derlemek için |
| PostgreSQL 17, Spring Data JPA ve Flyway | Kayıtları saklamak ve veritabanı tablolarını kurmak için |
| BCrypt | Kullanıcı parolalarını özetleyerek saklamak için |
| JUnit ve Playwright | İş kurallarını ve tarayıcıdaki kullanıcı akışını test etmek için |
| GitHub Actions ve SonarCloud | Derleme, test ve kod kalitesi kontrollerini otomatik çalıştırmak için |

Konsol ve web arayüzü aynı [servisleri](src/main/java/com/staj/talepyonetimi/service) kullanıyor. Örneğin bir talebin hangi durumlarda teknisyene atanabileceğini [RequestService](src/main/java/com/staj/talepyonetimi/service/RequestService.java) içinde tanımladım. Böylece aynı kuralı iki farklı arayüz için tekrar yazmam gerekmedi.

### Kodları nerede bulabilirim?

- [web/src](web/src) içinde giriş ekranı, talep paneli ve sunucuya istek gönderen kodlar var.
- [web](src/main/java/com/staj/talepyonetimi/web) paketinde Java tarafındaki oturum ve talep işlemlerinin API uçları yer alıyor.
- [repository](src/main/java/com/staj/talepyonetimi/repository) altında bellek ve PostgreSQL için ayrı sınıflar var.
- [src/test](src/test) içinde iş kurallarını ve verilerin kalıcılığını kontrol eden testler var.

## Kurulum ayrıntıları

<details>
<summary>Elle derleme ve konsol modu</summary>

Proje ana klasöründe önce web arayüzünü derleyin. Maven, oluşan `web/dist` klasörünü Java paketine ekler.

```sh
pnpm --dir web install --frozen-lockfile
pnpm --dir web build
```

Windows CMD’de aşağıdaki komutları çalıştırın.

```bat
mvnw.cmd clean verify
"%JAVA_HOME%\bin\java.exe" -jar target\valilik-talep-yonetim-sistemi-1.0.0.jar --spring.main.web-application-type=servlet
```

Linux ve macOS’ta aşağıdaki komutları kullanın.

```sh
bash mvnw clean verify
java -jar target/valilik-talep-yonetim-sistemi-1.0.0.jar --spring.main.web-application-type=servlet
```

Temel talep akışını konsoldan denemek için son komuttaki `--spring.main.web-application-type=servlet` parametresini kaldırın.

</details>

<details>
<summary>PostgreSQL ile kayıtları kalıcı olarak saklama</summary>

Önce yukarıdaki adımlarla uygulamayı derleyin. Çalışan sunucuyu durdurup Docker Desktop’ı açın. İlk satırdaki örnek değeri kendi yerel parolanızla değiştirin ve proje klasöründe aynı CMD penceresinden devam edin.

```bat
set "TALEP_DB_PASSWORD=yerel_parolanizi_yazin"
docker compose up -d --wait
"%JAVA_HOME%\bin\java.exe" -jar target\valilik-talep-yonetim-sistemi-1.0.0.jar --spring.main.web-application-type=servlet --spring.profiles.active=postgres
```

[Web panelini açın](http://127.0.0.1:8080/). Flyway ilk açılışta [tabloları](src/main/resources/db/migration/V1__create_request_schema.sql) kurar. Bellekteki eski kayıtlar PostgreSQL’e otomatik aktarılmaz.

Veritabanı varsayılan olarak `127.0.0.1:55432` adresinde çalışır. Farklı bir port gerekiyorsa Docker’ı ve uygulamayı başlatmadan önce `TALEP_DB_PORT` değişkenini ayarlayın. Sonraki açılışlarda aynı veritabanı parolasını kullanın.

`docker compose down` verileri korur. **`docker compose down -v` verilerin tutulduğu birimi de siler.**

</details>

<details>
<summary>Testleri çalıştırma</summary>

Web bağımlılıklarını kurduktan sonra Windows CMD’de proje ana klasöründen çalıştırın.

```bat
pnpm --dir web lint
mvnw.cmd verify
```

PostgreSQL testi için ayrı ve boş bir test veritabanı oluşturun. `TALEP_TEST_URL` değişkenine bu veritabanının JDBC adresini, `TALEP_DB_PASSWORD` değişkenine parolasını verin. Örnek adres `jdbc:postgresql://127.0.0.1:55432/talep_test`. Test örnek veri yazar ve uygulama yeniden açıldığında kayıtların korunup korunmadığını kontrol eder. Test adresi tanımlı değilse bu test atlanır.

Tarayıcı testi için web arayüzünü içeren paketi derledikten sonra yeni bir bellek oturumu başlatın.

```bat
pnpm --dir web exec playwright install chromium
"%JAVA_HOME%\bin\java.exe" -jar target\valilik-talep-yonetim-sistemi-1.0.0.jar --spring.main.web-application-type=servlet --server.port=18081
```

Sunucu hazır olduğunda ikinci bir terminalde proje klasöründen şu komutu çalıştırın.

```sh
node web/tests/workflow.cjs
```

[Tarayıcı testi](web/tests/workflow.cjs) dört hesapla giriş yapar, örnek bir talebi tamamlar ve mobil ekran genişliğinde yatay taşma olup olmadığını kontrol eder. Bu testi yerelde çalıştırıyorum. [GitHub Actions](.github/workflows/java-ci.yml) ise web arayüzünü derleyip Java testlerini PostgreSQL 17 ile çalıştırıyor.

</details>
