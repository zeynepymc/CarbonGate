# CarbonGate

AB Sınırda Karbon Düzenleme Mekanizması (CBAM) kapsamında gömülü emisyon hesaplama, doğrulama ve raporlama REST API'si (CENG 465 Distributed Computing).

## Teknoloji Yığını

- **Java 21** + **Spring Boot 4.2.1** (Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Spring Data JPA** + **Flyway** (`V1`–`V4` migrasyonları, `ddl-auto=validate`)
- **H2** (PostgreSQL modunda, yerel geliştirme ve testlerde Docker gerekmez)
- **PostgreSQL 16** (`postgres` profili ile)
- **RFC 9457 ProblemDetail** hata yanıtları

> Not: Spring Boot 4 kullandığı için Jackson paket adı `tools.jackson.databind.*`, testlerdeki `@AutoConfigureMockMvc` paketi ise `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc` şeklindedir.

## Hızlı Başlangıç

```bash
git clone https://github.com/zeynepymc/CarbonGate.git
cd CarbonGate
```

### Testleri Çalıştırma

```powershell
# Windows (PowerShell)
.\mvnw.cmd test
```

```bash
# macOS / Linux
./mvnw test
```

Şu an **19 birim ve entegrasyon testi** (Flyway `V1`–`V4` + Hibernate şema doğrulaması dahil) bellek içi H2 üzerinde Docker gerektirmeden çalışır.

### Yerelde Çalıştırma (H2)

```powershell
.\mvnw.cmd spring-boot:run
```

- Uygulama: `http://localhost:8080`
- Sağlık kontrolü: `http://localhost:8080/actuator/health`
- H2 konsolu: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:carbongate`, kullanıcı: `sa`, şifre boş)

### PostgreSQL 16 ile Çalıştırma

```bash
SPRING_PROFILES_ACTIVE=postgres \
DB_URL=jdbc:postgresql://localhost:5432/carbongate \
DB_USERNAME=carbongate \
DB_PASSWORD=carbongate \
./mvnw spring-boot:run
```

## Proje Yapısı

```text
src/main/java/com/carbongate/
├── calculation/
│   ├── engine/        # Framework bağımsız saf Java CBAM hesaplama motoru ve karşılaştırıcı
│   ├── reference/     # Versiyonlu AB varsayılan değerleri ve yıllık mark-up sorgusu
│   ├── persistence/   # BatchCalculation entity ve repository
│   ├── service/       # BatchCalculationService
│   └── api/           # Hesaplama ve gömülü emisyon controller'ları
├── registry/          # Installation, ProductionProcess, Product, ProductionBatch CRUD
├── verification/      # Doğrulama akışı (PENDING/APPROVED/REJECTED) ve SHA-256 immutable snapshot
├── reporting/
│   ├── carbonprice/   # Menşe ülke karbon fiyatı kaydı (ör. TR-ETS)
│   ├── declaration/   # Yıllık CBAM beyannamesi (JSON ve saf JDK StAX XML)
│   └── statistics/    # Varsayılan vs. gerçek değer tasarruf istatistikleri
└── common/            # AuditableEntity, hata yönetimi, PageResponse, TenantContext
```

**Flyway Migrasyonları (`src/main/resources/db/migration/`):**

- `V1__registry_and_reference_schema.sql`: `installation`, `production_process`, `product`, `production_batch`, `default_value`, `markup_rate`
- `V2__reference_data.sql`: Örnek CN kodları, demo varsayılan değerler (`DEMO-2026.1`) ve 2026–2028 mark-up oranları (`%10 / %20 / %30`)
- `V3__calculation_and_verification_schema.sql`: `batch_calculation`, `verification_request`, `emission_snapshot`
- `V4__carbon_price_schema.sql`: `carbon_price_record`

## Mevcut Endpoint'ler

Geçici geliştirme aşamasında şirket izolasyonu `X-Company-Id` (UUID) başlığıyla sağlanır. Başka bir şirkete ait kayda erişim `404 Not Found` döner.

| Method | Endpoint | Header | Açıklama |
|---|---|---|---|
| GET | `/api/products` | — | Desteklenen 8 haneli CN kodları (7 örnek ürün) |
| GET | `/api/default-values?cnCode=&country=&year=` | — | Varsayılan emisyon değeri ve o yılın mark-up oranı |
| POST | `/api/installations` | `X-Company-Id` | Tesis kaydı (`201`) |
| GET | `/api/installations` | `X-Company-Id` | Şirketin tesisleri (sayfalı) |
| GET | `/api/installations/{id}` | `X-Company-Id` | Tesis detayı, prosesler ve ağırlıklı emisyon yoğunluğu |
| PUT | `/api/installations/{id}` | `X-Company-Id` | Tesis güncelleme |
| POST | `/api/installations/{id}/processes` | `X-Company-Id` | Üretim prosesi tanımlama (`201`) |
| GET | `/api/installations/{id}/processes` | `X-Company-Id` | Tesis proseslerini listeleme |
| POST | `/api/installations/{id}/carbon-prices` | `X-Company-Id` | Menşe ülke karbon fiyatı (TR-ETS) kaydı (`201`) |
| GET | `/api/installations/{id}/carbon-prices?year=` | `X-Company-Id` | Tesisin karbon fiyatı kayıtları |
| POST | `/api/production-batches` | `X-Company-Id` | Üretim partisi oluşturma (`201`) |
| GET | `/api/production-batches` | `X-Company-Id` | Şirketin üretim partileri (sayfalı) |
| GET | `/api/production-batches/{id}` | `X-Company-Id` | Üretim partisi detayı |
| PUT | `/api/production-batches/{id}` | `X-Company-Id` | Parti güncelleme (kilitliyse `409`) |
| POST | `/api/production-batches/{id}/calculations` | `X-Company-Id` | Emisyon hesaplama ve kaydetme (`202`, kilitliyse `409`) |
| GET | `/api/production-batches/{id}/embedded-emissions` | `X-Company-Id` | Son hesaplama ve kaynak akışı kırılımı |
| POST | `/api/verifications` | `X-Company-Id` | Doğrulama talebi oluşturma (`201`, partiyi kilitler) |
| PUT | `/api/verifications/{id}` | `X-Company-Id` | `APPROVE` (snapshot kilitler) / `REJECT` (gerekçe zorunlu) |
| GET | `/api/verifications/{id}` | `X-Company-Id` | Doğrulama detayı ve snapshot hash'i |
| GET | `/api/reports/cbam-declaration?year=&certificatePriceEur=&format=json\|xml` | `X-Company-Id` | Yıllık CBAM beyannamesi (`Accept: application/xml` destekli) |
| GET | `/api/statistics/default-vs-actual-savings?year=&verifiedOnly=&certificatePriceEur=` | `X-Company-Id` | Tesis ve CN kodu kırılımlı tasarruf istatistikleri |

## Büşra İçin Entegrasyon Notları (Person B)

1. **Authentication & Tenant İzolasyonu (`identity`):**
   - Tüm servisler şirket bilgisini `com.carbongate.common.tenant.TenantContext` arayüzünden okur.
   - Şu anki geçici `HeaderTenantContext` (`X-Company-Id`) sınıfını, Spring Security / JWT / API Key eklendiğinde gerçek `TenantContext` implementasyonu ile değiştirmen yeterli.
   - Güvenlik yapılandırmasında herkese açık kalması gereken yollar: `/api/auth/**`, `/api/products`, `/api/default-values`, `/actuator/health`.
   - `company_id` sütunları şu an `UUID` olarak tutuluyor; `company` tablosu eklendiğinde foreign key kısıtlarını yeni migrasyonla ekleyebilirsin.

2. **Flyway Migrasyonları:**
   - `V1`–`V4` dosyalarına dokunma; yeni tabloları (users, companies, api_keys, energy_readings, jobs, shipments, outbox, webhooks, audit_logs) **`V5__...`** ve sonrası olarak ekle.
   - `spring.jpa.hibernate.ddl-auto=validate` açık olduğu için entity alanları ile SQL kolon tipleri birebir eşleşmelidir.

3. **Asenkron Job Queue & Worker'lar:**
   - `EmissionCalculator` (`com.carbongate.calculation.engine`) framework bağımsızdır; worker içinde doğrudan kullanılabilir.
   - `BatchCalculationService.calculate(...)` şu an senkron çalışıp `202 Accepted` döner; PostgreSQL tabanlı job queue bağlandığında bu endpoint işi kuyruğa atıp `jobId` döndürecek şekilde sarılabilir.

4. **Sharing, Outbox ve Webhooks:**
   - Onaylanmış veriler `emission_snapshot` tablosunda append-only tutulur ve SHA-256 `content_hash` alanı taşır.
   - Sevkiyat (`shipments`) kayıtları `emission_snapshot.id` değerine referans vererek uçtan uca izlenebilirliği tamamlayabilir.
   - Doğrulama onayı (`VerificationService.decide(...)` içinde `APPROVE` dalı) transactional outbox event'ini üretmek için uygun noktadır.

5. **Demo Referans Verileri:**
   - `V2__reference_data.sql` içindeki `default_value` satırları (`DEMO-2026.1`) örnek demo değerleridir. Final teslimde resmi AB varsayılan değer tablolarıyla güncellenmesi gerekir.
