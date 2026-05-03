# Loyalty Lite API

Basit bir Spring Boot 3.x Loyalty (Sadakat) REST API uygulaması.

## Hızlı Başlangıç

### Docker ile (önerilen)

```bash
docker compose up -d --build
```

Uygulama `http://localhost:8080` adresinde, Swagger UI `http://localhost:8080/swagger-ui` adresinde çalışır.

### Yerel Geliştirme

Önce PostgreSQL başlatın:
```bash
docker compose up -d db
```

Ardından uygulamayı çalıştırın:
```bash
./mvnw spring-boot:run
```

### Testleri Çalıştır

```bash
mvn -q test
# veya
./mvnw -q -DskipTests=false test
```

## API Uçları

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/merchants` | Merchant oluştur |
| GET | `/api/merchants` | Merchant listele |
| GET | `/api/merchants/{id}` | Merchant getir |
| PATCH | `/api/merchants/{id}/status` | Aktiflik güncelle |
| POST | `/api/customers` | Müşteri oluştur |
| GET | `/api/customers/{id}` | Müşteri getir |
| POST | `/api/transactions/purchase` | Alışveriş → puan kazan |
| POST | `/api/transactions/redeem` | Puan harca |
| GET | `/api/customers/{id}/balance?merchantId=` | Puan bakiyesi |
| GET | `/api/customers/{id}/transactions?merchantId=` | İşlem geçmişi |

## Hata Formatı

```json
{
  "timestamp": "2024-01-01T12:00:00Z",
  "path": "/api/transactions/redeem",
  "status": 400,
  "code": "INSUFFICIENT_POINTS",
  "message": "Not enough points. Current balance: 3"
}
```

### Hata Kodları

| Kod | HTTP | Açıklama |
|-----|------|----------|
| `INSUFFICIENT_POINTS` | 400 | Bakiye yetersiz |
| `MERCHANT_NOT_FOUND` | 404 | Merchant bulunamadı |
| `CUSTOMER_NOT_FOUND` | 404 | Müşteri bulunamadı |
| `MERCHANT_INACTIVE` | 400 | Pasif merchant ile işlem |
| `VALIDATION_ERROR` | 400 | İstek doğrulama hatası |

## Seed Data

Uygulama ilk başladığında otomatik olarak oluşturulur:
- **Merchant**: Demo Market (id=1)
- **Customer**: Ali Yılmaz (id=1), Ayşe Kaya (id=2)
- **Transaction**: Ali için 250₺ alışveriş → 2 puan

## Kısa Mimari Notu

**Katmanlar:** `Controller → DTO/Validator → Service (iş kuralı) → Repository → Entity`

**Puan Hesabı:** `pointsDelta = floor(amount / 100)` — sabit kural, servis katmanında uygulanır. Bakiye sorgusu `SUM(points_delta)` ile anlık hesaplanır, ayrı tablo tutulmaz (ilk sürüm).

**Hata Yönetimi:** `AppException` (domain hatası) + `GlobalExceptionHandler` ile tutarlı hata gövdesi; `ErrorCode` enum ile tip güvenli hata kodları.

**Şema Yönetimi:** Flyway ile versiyonlu migration (`V1__init.sql`). `ddl-auto: validate` — Hibernate şemayı değiştirmez, yalnızca doğrular.

**Test Stratejisi:** `@ExtendWith(MockitoExtension.class)` ile hızlı servis unit testleri + `@WebMvcTest` ile slice controller testleri.

**Genişleme Noktaları:** Kampanya bazlı earnRate, merchant-bazlı çarpanlar, puan sona erme tarihi ve çoklu merchant desteği servis katmanında kolaylıkla eklenebilir.
