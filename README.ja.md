# Quartz

[English](README.md) | **日本語**

Quartz は、Minecraft Java版 26.2 向けの [Canvas](https://github.com/CraftCanvasMC/Canvas)
（[Folia](https://github.com/PaperMC/Folia)・[Paper](https://github.com/PaperMC/Paper) がベース）の非公式な派生版です。
1tickの中で何度も実行される検索を軽くし、**混み合った1つのリージョン**のエンティティ処理を複数のスレッドに分けられます。

> 日本のサーバー **K-Craft の本番で使っています**（本番で動いているのは少し前の版で、この版の変更の一部はまだ本番で動かしていません）。
> **たぶんまだバグがあります。** ワールドをバックアップして、コピーで試してから使ってください。
> 不具合は Canvas / Folia / Paper ではなく[こちら](../../issues)へお願いします。

## 何がうれしいのか

Folia と Canvas は、1つのリージョンを1スレッドで動かします。そのため、人やモブが1か所に集まると1コアで頭打ちになります。
Quartz はそのリージョンのエンティティ処理をチャンク単位に分け、隣り合わないチャンクを同時に進めます。

追加のスレッドは必要なときだけ使います。1tickの持ち時間は50msで、エンティティ処理が約10msを超えそうにないリージョンは
1スレッドのままです。軽い場所では、CPUの使用量はほとんど増えません。

## 計測

### Folia・Canvas との比較

3つとも同じ条件です。Ryzen 7 5800X、Windows 11、Java 25、ヒープ4GB・ZGC、サーバーに使わせる論理プロセッサは12個、
activation range はオフ、simulation distance は10。Folia 26.2 build 7、Quartz の元になった Canvas 26.2、この版の初期設定を、
順番を入れ替えながら各3回測った中央値です。1tickの時間（ミリ秒、小さいほど速い）。

| 場面（それぞれ1リージョン） | Folia | Canvas | Quartz |
|---|---|---|---|
| 広く散らばった家畜とハスク2500体 | 17.5 | 16.7 | **7.7** |
| 15×15の箱に牛500頭 | 5.6 | 5.6 | **3.6** |
| 職業ブロックのある16軒に村人600人 | 28.6 | 22.2 | **6.2** |
| 15×15の箱にシュルカー300体 | 2.0 | 1.9 | **1.2** |
| プレイヤー16人とモブ700体 | 10.4 | 10.3 | **9.1** |
| チャンクを読み込んでいるだけ | **0.08** | 0.12 | 0.12 |

| サーバー全体（全部の場面を同時に） | Folia | Canvas | Quartz |
|---|---|---|---|
| CPU使用率（100%で1コア） | 117% | 131% | **102%** |
| プロセスのメモリ | **4.3GB** | 4.4GB | 4.4GB |
| 起動時間 | **7.2秒** | 7.5秒 | 7.5秒 |

狭い場所に大量のモブを置いた、わざと重くした場面です。実際のサーバーはほかの処理も多いので、**効果はこれよりずっと小さい**と考えてください。
プレイヤーは簡単な試験用ボットで、プラグインはありません。


### 並列処理のオンとオフ

Ryzen 7 5800X（8コア）、Windows 11、Java 25、ヒープ4GB・ZGC。1tickの時間と、サーバーのCPU使用率（100%で1コア）です。
平らな地形に牛・羊・豚・ハスク・鶏を置いたもので、プレイヤーもプラグインもありません。

| 場面 | オフ | オン |
|---|---|---|
| 3000体のリージョンが8個 | 17.7ms、109% | 9.8ms、205% |
| 8000体のリージョンが1個 | 40.4ms、87% | 12.7ms、110% |
| 350体のリージョンが16個 | 2.4ms、80% | 2.3ms、83% |

環境が変われば数字も変わります。よく発生するイベントを聞くプラグインがあると、イベントは1つずつ呼ぶため効果が小さくなります。

## 起動

1. Java 25 を用意し、[Releases](../../releases) の jar を新しいフォルダーに置きます。
2. `java -Xms4G -Xmx4G --add-modules=jdk.incubator.vector -jar quartz-26.2.jar --nogui`
3. `eula.txt` の内容に同意して、もう一度起動します。プラグインは Folia 対応版を使ってください。

## 設定

管理者権限は `quartz.command` です。

| コマンド | 内容 |
|---|---|
| `/quartz` | オン・オフになっている機能の一覧 |
| `/quartz toggle <機能> <true\|false>` | 機能の切り替え |
| `/quartz save` / `/quartz reload` | `config/quartz.properties` の保存・読み込み |

| 機能名 | 対象 |
|---|---|
| `chunk`, `anychunk` | 読み込み済みチャンクの参照（`anychunk` は `chunk` が必要） |
| `packetcache`, `lookahead` | チャンク送信データの再利用、移動方向を考えた読み込み順 |
| `tracker`, `slices` | エンティティの追跡、空の区画の省略 |
| `spatial`, `nearest` | エンティティの検索、最寄りのプレイヤー検索 |
| `spawn`, `spawnermobs` | 自然湧き |
| `poi`, `goal` | 村人の職業ブロックなどの検索、モブのブロック探し |
| `shulker`, `bullet`, `blockcol`, `hardcol` | シュルカーと硬い当たり判定 |
| `push`, `collide`, `inside`, `climb`, `fluid`, `biome` | エンティティの移動と周囲の判定 |
| `parallel` | 1つのリージョンを複数スレッドで処理 |

| 起動引数 | 内容 |
|---|---|
| `-Dquartz.parallel=false` | 並列処理を完全に止める |
| `-Dquartz.parallel.threads=N` | 補助スレッド数。初期値は論理CPU数の半分で、最大7 |
| `-Dquartz.parallel.targetMs=10` | この時間を超えそうなリージョンだけ補助を使う。`0` で常に使う |

## 知っておいてほしい違い

- リージョン内のエンティティを処理する順番が変わります。飛ばしたり、回数を減らしたりはしていません。
- 広い範囲に影響する処理（ブロックの変更、モブの追加・削除、テレポート、プレイヤーへの攻撃、プラグインのイベント）の間は、
  ほかのスレッドが待ちます。
- プレイヤー、エンダードラゴン、ウィザー、TNT、プラグイン独自のAIを持つモブは1スレッドで処理します。
- 1〜2チャンクに密集したモブは分けられないため、速くなりません。
- bStats への統計送信はしません。

## ビルド

JDK 25 と Git（名前とメールアドレスを設定済み）が必要です。Windows では `.\gradlew.bat` を使います。

```sh
./gradlew applyAllPatches
./gradlew createPaperclipJar
```

jar は `canvas-server/build/libs/` にできます。Quartz の変更は
`canvas-server/minecraft-patches/features/0004-*.patch` にあります。

## ライセンスとクレジット

Canvas と同じ GPL-3.0 です。[LICENSE](LICENSE) と `canvas-server/src/main/resources/META-INF/licenses/` を参照してください。
Canvas、Folia、Paper、Purpur、Leaf の各プロジェクトの成果の上に作っています。これらの団体や Mojang・Microsoft とは関係ありません。
