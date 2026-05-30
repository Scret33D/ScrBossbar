# ScrBossbar

ScrBossbar, Paper/Spigot tabanlı Minecraft sunucuları için hazırlanmış hafif bir PvP BossBar eklentisidir. Oyuncu bir başka oyuncuya hasar verdiğinde, saldıran oyuncunun ekranında hedef oyuncunun güncel canı BossBar olarak gösterilir.

## Özellikler

- Oyuncu hasarında hedef canını BossBar üzerinde gösterir.
- Ok, trident gibi projectile saldırılarında saldıran oyuncuyu doğru algılar.
- Hedef oyuncu hasar aldığında veya iyileştiğinde aktif BossBar güncellenir.
- Oyuncu ölümü, çıkışı, reload veya global kapatma durumunda aktif BossBar kayıtları temizlenir.
- Oyuncular kendi BossBar görünürlüğünü açıp kapatabilir.
- Adminler config reload ve global açma/kapatma yapabilir.
- `%target%`, `%health%`, `%max_health%` ve `%damage%` placeholder desteği vardır.
- BossBar süresi, stili, yazı formatı, ondalık gösterim ve renk eşikleri config üzerinden ayarlanabilir.

## Gereksinimler

- Java 17
- Maven
- Paper/Spigot 1.20.x

## Derleme

Proje klasöründe:

```bash
mvn clean package
```

Derlenen jar:

```text
target/ScrBossbar-1.0-SNAPSHOT.jar
```

## Kurulum

1. `target/ScrBossbar-1.0-SNAPSHOT.jar` dosyasını sunucunun `plugins` klasörüne atın.
2. Sunucuyu yeniden başlatın.
3. Oluşan config dosyasını ihtiyacınıza göre düzenleyin.
4. Config değişikliği sonrası `/adminscrbossbar reload` komutunu kullanın.

## Komutlar

| Komut | Açıklama |
| --- | --- |
| `/scrbossbar on` | Oyuncu için BossBar gösterimini açar. |
| `/scrbossbar off` | Oyuncu için BossBar gösterimini kapatır. |
| `/scrbossbar toggle` | Oyuncunun BossBar durumunu tersine çevirir. |
| `/scrbossbar status` | Oyuncunun kişisel BossBar durumunu gösterir. |
| `/adminscrbossbar reload` | Config dosyasını yeniden yükler ve aktif BossBar kayıtlarını temizler. |
| `/adminscrbossbar on` | BossBar özelliğini tüm sunucu için açar. |
| `/adminscrbossbar off` | BossBar özelliğini tüm sunucu için kapatır. |
| `/adminscrbossbar status` | Global BossBar durumunu gösterir. |

Türkçe kullanım için `/scrbossbar aç`, `/scrbossbar kapat` ve `/scrbossbar durum` da desteklenir.

Geçiş aliasları:

```text
/scrbar
/scrutils
/adminscrbar
/adminscrutils
```

## Yetkiler

| Yetki | Açıklama | Varsayılan |
| --- | --- | --- |
| `scrbossbar.admin` | Admin komutlarını kullanma yetkisi. | OP |
| `scrutils.admin` | Eski ScrUtils kurulumları için legacy admin yetkisi. | OP |

## Config

Varsayılan config:

```yml
global-status: true

bossbar:
  duration: 5
  style: SOLID
  format: "%target% %health%/%max_health%"
  decimal-format: true

colors:
  high:
    threshold: 15.0
    color: GREEN
  medium:
    threshold: 5.0
    color: YELLOW
  low:
    color: RED
```

Desteklenen BossBar renkleri:

```text
BLUE, GREEN, PINK, PURPLE, RED, WHITE, YELLOW
```

Desteklenen BossBar stilleri:

```text
SOLID, SEGMENTED_6, SEGMENTED_10, SEGMENTED_12, SEGMENTED_20
```

Format değişkenleri:

| Değişken | Açıklama |
| --- | --- |
| `%target%` | Hedef oyuncunun adı. |
| `%health%` | Hedef oyuncunun güncel canı. |
| `%max_health%` | Hedef oyuncunun maksimum canı. |
| `%damage%` | Son oyuncu saldırısında verilen hasar. |

Örnek format:

```yml
bossbar:
  format: "&c%target% &7%health%/%max_health% &8(-%damage%)"
```
