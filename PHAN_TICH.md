# Phân tích lỗi logic trong ShippingFeeCalculator

## Lỗi 1: Cân nặng số lẻ — dùng `Math.floor` thay vì `Math.ceil`

**Dòng code lỗi:**
```java
weightFee = 50000 + (Math.floor(weightKg - 1) * 10000);
```

**Quy tắc nghiệp vụ:** Mỗi kg tiếp theo (hoặc **phân số của kg**) tính thêm 10.000 VND.

**Vấn đề:** `Math.floor` làm tròn **xuống**, khiến phần lẻ kg bị bỏ qua. Cần dùng `Math.ceil` để làm tròn **lên** nhằm tính đúng phần lẻ.

**Ví dụ cụ thể:**

| Cân nặng | Công thức đúng                  | Kết quả đúng | Công thức sai (`floor`)          | Kết quả sai |
|----------|--------------------------------|-------------|----------------------------------|------------|
| 1.5 kg   | 50000 + ceil(0.5) × 10000      | 60.000      | 50000 + floor(0.5) × 10000 = 0   | 50.000     |
| 2.3 kg   | 50000 + ceil(1.3) × 10000      | 70.000      | 50000 + floor(1.3) × 10000 = 1   | 60.000     |
| 1.1 kg   | 50000 + ceil(0.1) × 10000      | 60.000      | 50000 + floor(0.1) × 10000 = 0   | 50.000     |

## Lỗi 2: Khoảng cách biên

Logic hiện tại xử lý đúng các ngưỡng khoảng cách:
- `distanceKm < 10`: phí = 0
- `10 ≤ distanceKm < 50`: phí = `distanceKm × 5000`
- `distanceKm ≥ 50`: phí = `distanceKm × 4000`

Tuy nhiên, cần kiểm thử kỹ các giá trị biên (10km, 49km, 50km, 51km) để đảm bảo không phát sinh lỗi khi tích hợp với logic tính phí cân nặng.

## Cách sửa

Thay `Math.floor(weightKg - 1)` bằng `Math.ceil(weightKg - 1)`:

```java
weightFee = 50000 + (long) (Math.ceil(weightKg - 1) * 10000);
```

## Kết quả kỳ vọng sau khi sửa

| Test Case                        | weight | distance | Expected Fee |
|----------------------------------|--------|----------|-------------|
| weight ≤ 1kg, distance < 10km    | 1      | 5        | 50.000      |
| weight > 1kg (nguyên), 10-50km   | 2      | 20       | 160.000     |
| weight lẻ (1.5kg), distance >50  | 1.5    | 60       | 300.000     |
| weight lẻ (2.3kg), distance >50  | 2.3    | 60       | 370.000     |
| Biên 10km                        | 1      | 10       | 100.000     |
| Biên 49km                        | 1      | 49       | 295.000     |
| Biên 50km                        | 1      | 50       | 250.000     |
| Biên 51km                        | 1      | 51       | 254.000     |
| Invalid weight (=0)              | 0      | 10       | IllegalArgumentException |
| Invalid distance (<0)            | 1      | -5       | IllegalArgumentException |
