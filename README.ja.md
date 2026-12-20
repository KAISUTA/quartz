# Quartz

[English](README.md) | **日本語**

Minecraft Java版 26.2 向けのサーバーソフトです。Folia 系の [Canvas](https://github.com/CraftCanvasMC/Canvas) をもとに、
全体の処理を軽くし、**人やモブが1か所に集まった場所も複数のCPUコアで処理できる**ようにしました。

日本のサーバー K-Craft で実際に使っています（本番は少し前の版です）。
開発中のため不具合が残っている可能性があります。導入前にワールドをバックアップしてください。
不具合の報告は [Issues](../../issues) へお願いします。

## 特徴

- Folia や Canvas は1つのリージョンを1コアで処理しますが、Quartz は重くなったリージョンだけ複数コアに分けます。
- 軽いときは1コアのままなので、余分なCPUをほとんど使いません。
- 村人、家畜、シュルカーなどが多いときの検索処理を軽くしています。
- モブの数や動く回数を減らす方式ではありません。

## 性能

1tickあたりの処理時間（ミリ秒、小さいほど速い）

| 場面 | Folia | Canvas | Quartz |
|---|---|---|---|
| 家畜とハスク2500体 | 17.5 | 16.7 | **7.7** |
| 村人600人 | 28.6 | 22.2 | **6.2** |
| 牛500頭を密集 | 5.6 | 5.6 | **3.6** |
| シュルカー300体を密集 | 2.0 | 1.9 | **1.2** |
| プレイヤー16人とモブ700体 | 10.4 | 10.3 | **9.1** |

わざと重くした環境での結果で、実際のサーバーでは差はもっと小さくなります。
何もない状態の処理時間と起動時間は、Folia のほうがわずかに速いです。

<details>
<summary>測定条件</summary>

Ryzen 7 5800X / Windows 11 / Java 25 / ヒープ4GB（ZGC）/ 論理プロセッサ12 / activation range オフ /
simulation distance 10。Folia 26.2 build 7、もとにした Canvas 26.2、Quartz 初期設定を各3回測った中央値。
プレイヤーは試験用ボットで、プラグインなし。

</details>

## 使い方

1. Java 25 を用意し、[Releases](../../releases) の jar を新しいフォルダーに置きます。
2. `java -Xms4G -Xmx4G --add-modules=jdk.incubator.vector -jar quartz-26.2.jar --nogui`
3. `eula.txt` に同意して、もう一度起動します。

プラグインは Folia 対応のものを使ってください。

## 設定

そのままで使えます。変えたいときは `/quartz`（権限 `quartz.command`）で機能を1つずつオン・オフできます。
複数コア処理は起動引数 `-Dquartz.parallel=false` で止められます。

## 注意

- 同じリージョン内のエンティティが処理される順番は、通常と変わります。
- 1〜2チャンクに詰め込んだモブは分けられないため、複数コアの効果はありません。
- 頻繁に起きるイベントを使うプラグインが多いと、効果は小さくなります。

## ビルド

JDK 25 と Git が必要です（Windows は `.\gradlew.bat`）。

```sh
./gradlew applyAllPatches
./gradlew createPaperclipJar
```

jar は `canvas-server/build/libs/` にできます。

## ライセンス

GPL-3.0（[LICENSE](LICENSE)）。Canvas、Folia、Paper、Purpur、Leaf の成果をもとにした非公式版で、
各プロジェクトや Mojang・Microsoft とは関係ありません。
