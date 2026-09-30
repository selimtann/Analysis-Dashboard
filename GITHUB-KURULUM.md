# GitHub çalışma kopyası

Bu depo, yerel projenin kaynak kodlarını incelemek ve sürümlemek için hazırlanmıştır.
Veritabanı veri dökümleri, staj belgeleri, günlükler, derleme çıktıları ve eski Git geçmişi eklenmemiştir.
`DB/DDL.sql` yalnızca tablo tanımlarını içerir. Yerel veri dosyaları asıl klasörde korunur.

## Yerel çalıştırma

Java 17, Maven Wrapper ve PostgreSQL gerekir. PostgreSQL'de boş `analysis_dashboard` veritabanı oluşturun;
gerekirse `DB/DDL.sql` dosyasını bu boş veritabanında çalıştırın.
Aşağıdaki ortam değişkenlerini kendi yerel değerlerinizle tanımlayın:

- `DB_URL` (varsayılan: `jdbc:postgresql://localhost:5432/analysis_dashboard`)
- `DB_USERNAME`, `DB_PASSWORD`
- `INITIAL_ADMIN_USERNAME` (varsayılan: `admin`), `INITIAL_ADMIN_PASSWORD`
- `INITIAL_USER_USERNAME` (varsayılan: `demo`), `INITIAL_USER_PASSWORD`

Ardından Windows'ta `mvnw.cmd spring-boot:run` komutunu çalıştırın.
Parolalar için gömülü bir varsayılan değer yoktur. Yerel `.env` dosyası Spring Boot tarafından
kendiliğinden okunmaz; ortam değişkenlerini terminalinizde veya IDE'nizde tanımlayın.
README içindeki eski örnek parolalar gerçek giriş bilgileri değildir.

## Yerel sürümlerin arşivi

- `main`: Masaüstündeki Analysis Dashboard çalışma kopyası.
- `codex/archive-download`: İndirilenler içindeki Analysis Dashboard 5 sürümü.
- `codex/archive-phase1`: İndirilenler içindeki test altyapısı sürümü.

Arşiv dalları bağımsız anlık görüntülerdir; birleştirilmiş ürün sürümü anlamına gelmez.
