# MBedwars (v5.5.9.1 Reconstructed)

> 本專案為 Minecraft Spigot / Paper 生態系插件 **MBedwars `5.5.9.1`** 之反混淆與多模組 Maven / IntelliJ IDEA 重建原始碼倉庫（原作者：Marcel Seibel / Marcely1199）。

---

## 1. 插件簡介

**MBedwars** 是一款專為 Minecraft 伺服器設計的高可客製化 Bedwars（起床戰爭）小遊戲核心插件：
- **主入口類別**：`de.marcely.bedwars.MBedwars`
- **版本相容範圍**：透過共用抽象層與多版本 NMS 適配模組，原生支援 **Minecraft 1.8.8 至 1.26.x**（涵蓋 Legacy 1.8–1.16、Modern 1.17–1.26 及 Paper 硬分叉適配）。
- **API 版本宣告**：`api-version: 1.13`（載入期與各版本伺服器相容）。

---

## 2. 原始混淆設計、強度與逆向過程

### 原始混淆設計與強度評估
- **混淆方式**：原發行 JAR 採用 **ProGuard** 混淆：
  - 將絕大多數內部實作類別扁平化至根套件（`de.marcely.bedwars.*`），並以 1–3 字元無意義名稱重命名類別、方法、欄位與內部類，部分列舉常數與成員名稱甚至與 Java 保留字（如 `do`、`if`）衝突。
  - 公開開發者 API（`de.marcely.bedwars.api.*`）、部分內嵌函式庫（`de.marcely.bedwars.libraries.*`）、部分 `SourceFile` 屬性與全數 128 個原始資源檔則未被加密或破壞。
- **混淆強度**：**中低至中等**——主要為符號與套件結構扁平化混淆，**未啟用**字串加密、控制流平坦化或 `invokedynamic` 虛擬化。

### 逆向還原與重建過程
1. **位元碼雙射重映射與資源保留**：使用 ASM 對 2,334 個原始 `.class` 進行雙射符號與套件重映射、修復與保留字衝突之成員名稱、依 `<clinit>` 順序還原列舉常數名稱，並原封不動保留 128 個原始資源檔與簽章/載入邏輯。
2. **多模組架構拆分**：依據不同 Minecraft / Spigot / NMS 相依版本拆分出 **25 個 Maven 模組**（`mbedwars-common`、`mbedwars-nms` 及其 21 個版本子模組、`mbedwars-core`），並為各版本補齊編譯期獨立 stub（`deps/*.jar`）。
3. **兩輪語意套件細分重組**：依功能領域與職責將原先扁平化與混雜的內部類別重新分層組織為語意明確的多層套件（內部實作分組控制在高內聚粒度）。
4. **AST 全專案符號反混淆**：基於 JDK `JavacTask` 編譯器級 AST 分析對整個專案進行語意重命名，還原 **3,839 個根方法**（連同覆寫與呼叫點共 21,837 處）、**2,097 個欄位**與 **261 個具名內部類**。
5. **多層等價驗證**：全量以 `javac --release 8` 與 `mvn clean package` 驗證建置通過，並針對公開/內部 ABI、列舉順序、資源 SHA-256 及核心工具執行期行為完成比對驗證。

---

## 3. 逆向成果與功能模組概覽

### Maven 多模組結構
| 模組 | 說明 |
| :--- | :--- |
| **`mbedwars-common`** | 公開開發者 API（`api.*`）、相容性註解（`annotation.*`）、NBT 資料模型（`nbt.*`）、NMS 抽象與跨版本處理器（`nms.*`）、通用工具與內嵌函式庫（`tools.*`、`libraries.*`） |
| **`mbedwars-nms/`** | 21 個 Minecraft 版本適配子模組：`legacy`（1.8–1.16）、`paper-hardfork`、`v1_17_R1`～`v1_21_R7`、`v1_26_R1_3`、`v1_26_R1` |
| **`mbedwars-core`** | 核心遊戲邏輯、指令、GUI、全息/NPC、資料儲存、設定檔系統、網路封包與 128 個插件資源檔 |

### 核心功能清單（`mbedwars-core`）
- **競技場與遊戲循環（`arena.*`）**：競技場建立與生命週期管理（`ArenaStartHandler`、`ArenaEndHandler`、`ArenaGameLoop`）、多隊平衡與自動分隊、觀戰者與重生機制、競技場投票/克隆，以及多種地形還原與世界重生引擎（`Region` / `VanillaWorld` / `CustomWorldFormat` / `ClearSafely`）。
- **商店、升級與特殊道具（`shop.*`、`specialitem.*`）**：商品商店與團隊升級系統、Hypixel / Normal 多種佈局與渲染器、陷阱系統（警報/反擊/挖掘疲勞等），以及火球、TNT 羊、救援平台、守護犬、迷你商店、搭橋蛋、傳送器與追蹤器等特殊道具。
- **全息顯示、封包 NPC 與視覺 HUD（`hologram.*`、`gui.*`）**：基於封包的 `PacketHologram` 與 `ArmorStand` / `NPC` 管理、排行雕像、動畫計分板/經驗條/LocatorBar（`gui.hud.*`）、競技場選擇器介面（`gui.arenas.*`）以及完整的圖形化遊戲內建設定編輯器與設置工具（`gui.editor.*`、`gui.setup.*`）。
- **指令與事件系統（`command.*`、`event.*`）**：完整的管理員（備份/模組/統計/遷移/工具）、競技場設定/生成點/隊伍、大廳生成與玩家指令，以及方塊/實體/背包/玩家/世界事件監聽器。
- **資料持久化與設定架構（`storage.*`、`config.*`）**：支援 Local（本機檔案）、SQL（MySQL / MariaDB / SQLite / SQL Server via HikariCP）與 MongoDB 後端，含玩家統計/成就/屬性/背包快取與舊版資料遷移。
- **網路通訊與平台相容（`network.*`、`compat.*`）**：Netty 封包注入與監聽讀寫器、BungeeCord 跨服通訊、Web 管理端通訊協定，以及 Spigot / Paper 事件與材質跨版本相容包裝層。
- **廣泛第三方插件掛鉤（`hook.*`）**：支援 **Vault / Coins / DKCoins**、**PlaceholderAPI**（含競技場/玩家/統計佔位符）、**WorldEdit**（v6/v7）、**SlimeWorldManager / AdvancedSlimePaper / ASWM / Polar**、**CloudNet v2–v4 / TimoCloud / CaveCloud / ReformCloud**、**Parties / PartyAndFriends**、**ProtocolLib / ViaVersion / ProtocolSupport**、**Geyser / Floodgate**、**TAB / FeatherBoard / NametagEdit**、**AdvancedReplay / XReplay**、**EssentialsX / CMI / Plan / OldCombatMechanics** 等。

---

## 4. 環境配置、安裝、編譯與使用教學（IDEA Ready）

### 系統與開發環境需求
- **JDK**：建議安裝 **JDK 17 或以上**（專案透過 `maven-compiler-plugin` 使用 `--release 8` 進行交叉編譯，產出的位元碼完全相容 **Java 8+** 之 Minecraft 伺服器環境）。
- **建置工具**：Maven `3.8+`（或直接使用 IntelliJ IDEA 內建捆綁的 Maven）。
- **離線可用相依**：所有 Bukkit / Spigot / NMS 與第三方編譯期依賴已打包為 stub 置於 `deps/*.jar`，開箱即可直接編譯，無需另外手動 BuildTools 或執行額外腳本。

### IntelliJ IDEA 開箱即用步驟
1. **開啟專案**：在 IntelliJ IDEA 中選擇 **Open**，直接開啟專案根目錄（含 `pom.xml` 與 `.idea/`）。
2. **載入 Maven 與指定本機 JDK**：
   - IDEA 會自動透過 `.idea/misc.xml` 與根目錄 `pom.xml` 匯入全部 25 個 Maven 模組並載入 `-Xpkginfo:always` 編譯設定（`.idea/compiler.xml`）與 UTF-8 編碼設定（`.idea/encodings.xml`）。
   - 開啟 **File → Project Structure → Project**，在 **SDK** 下拉選單選擇你本機已安裝的 **JDK 17+**（`Language level` 可維持預設與 `pom.xml` 同步之 Java 8）。
   - 若左側 Maven 視窗未自動同步，點擊 Maven 工具窗的 **Reload All Maven Projects**（重新整理圖示）。
3. **編譯打包**：
   - **IDE 操作**：展開右側 Maven 面板中的 `mbedwars-parent` → `Lifecycle` → 雙擊執行 **`package`**（建議先執行 `clean` 再執行 `package`）。
   - **終端機指令**：於專案根目錄執行：
     ```bash
     mvn clean package
     ```

### 產出檔與伺服器安裝
- 編譯打包成功後，完整插件 JAR 位於：
  `mbedwars-core/target/mbedwars-core-5.5.9.1.jar`
- `maven-shade-plugin` 已設定將 `mbedwars-common`、`mbedwars-nms-*` 合併打包，並**自動排除** `deps/*.jar` 編譯期 stub 及多餘的 `META-INF/maven/**` 中繼檔案，同時保留原始 `MANIFEST.MF` 與插件資源檔。
- **安裝方式**：將 `mbedwars-core/target/mbedwars-core-5.5.9.1.jar` 複製到 Minecraft（Spigot / Paper）伺服器的 `plugins/` 目錄後重啟伺服器即可使用。
