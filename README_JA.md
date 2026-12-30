<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-logo-dark.svg">
    <img src="./docs/assets/spark-logo-light.svg" width="640" alt="XIAO Robot Lab">
  </picture>
</p>

<h1 align="center">引き出しに眠っていたスマホが、机の上の相棒に。</h1>

<p align="center">
  <strong>Spark（スパーク）</strong>は、使わなくなった Android スマホで遊べる卓上ロボットです。<br>
  画面をタップすると表情が変わり、<strong>ESP32-S3</strong> 搭載のキットにつなぐと手を振ります。<br>
  スマホのカメラやマイクを活かし、会話や動作のプランニングには <strong>LLM</strong> も使えます。
</p>

<p align="center">
  <a href="./README.md">English</a> · <a href="./README_ZH.md">中文</a> · <strong>日本語</strong>
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0"><img src="https://img.shields.io/badge/APK-v1.2.0-ff824c" alt="APK v1.2.0"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-57d7b9" alt="Android 8.0 以上">
  <a href="#hardware"><img src="https://img.shields.io/badge/ESP32--S3-BLE-81bdff" alt="ESP32-S3 BLE"></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/AYproject/XIAO-Robot-Lab?color=b5a3ff" alt="Apache 2.0"></a>
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/XIAO-Robot-Lab-v1.2.0.apk"><strong>Android 版をダウンロード</strong></a>　·　
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4"><strong>38 秒のデモを見る</strong></a>
</p>

<p align="center">
  <img src="./docs/images/tap-to-pet-en.png" width="20%" alt="画面をタップすると変わる表情">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4"><img src="./docs/images/spark-demo.gif" width="25%" alt="机の上で動く Spark。タップすると音声付きの動画が開きます"></a>
  <img src="./docs/images/remote-dpad-en.png" width="20%" alt="車輪と腕の操作画面（英語版）">
</p>

<p align="center">
  <a href="#start">スマホだけで試す</a> · <a href="#hardware">腕と車輪を付ける</a> · <a href="#architecture">仕組み</a> · <a href="#build">ビルド</a> · <a href="#contact">お問い合わせ</a>
</p>

<a id="start"></a>

## まずはスマホだけで試す

**Android 8.0 以降のスマホが 1 台あれば始められます。** 表情や時計を試すだけなら、ロボットキットも API キーも必要ありません。

> **旧バージョンをお使いの方へ**　v1.2.0 からアプリの署名が変わりました。v1.0.0〜v1.1.1 から更新する場合は、旧版を一度アンインストールしてください。端末内の設定が消えるので、API キーなどの秘密情報を除き、必要な設定を事前に控えてください。

1. [リリースページ](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0)から `XIAO-Robot-Lab-v1.2.0.apk` をダウンロードし、インストールします。照合用の SHA-256 も同じページにあります。
2. **XIAO Robot Lab** を開き、Spark の顔をタップしてみてください。目の形が変われば成功です。
3. 表示言語を変えるには、英語なら **AI & Settings → Language**、中国語なら **对话与模型 → 系统语言** で **日本語** を選び、**設定を保存** をタップします。
4. 机に置いて **時計** にしたり、**ポモドーロ** で 25 分の作業と 5 分の休憩を繰り返したりできます。

### 日本語で自己紹介してもらう

ロボットを接続せずに、**AI・設定 → 対話エンジン → オフライン** を選び、音声は **システム** にして **設定を保存** をタップします。入力欄に **「自己紹介して」** と入力して送信してください。自己紹介の判定と返答はアプリ内で完結します。

| やってみたいこと | 設定と動作 |
| --- | --- |
| 声で呼びかける | マイクの使用を許可し、**知覚・コンパニオン** で待機ウェイクワードを有効にします。アプリを前面に表示したまま「スパーク」と呼んでみてください。 |
| 自由に会話する | **クラウドLLM** で接続先、モデル名、必要な API キーを設定します。[HTTPS 経由で Ollama に接続する方法](./docs/OLLAMA_HTTPS.md)もあります。 |
| 顔を目で追ってもらう | カメラの使用を許可し、**視線追従** を有効にします。顔の検出はスマホ上で行います。 |
| カメラに映ったものについて質問する | 画像入力に対応したモデルを選び、カメラのプレビューを有効にします。リモートモデルには選択された画像が送信されます。 |

**音声認識と通信について**　「オフライン」は基本コマンドを端末内で解釈する設定です。Android の音声認識は端末やサービスによって通信を伴います。配布 APK に Sherpa-ONNX のモデルは含まれていません。Web 検索は初期設定でオフです。[送信されるデータ](./docs/PRIVACY.md)と[待機時の音声認識](./docs/WAKE_WORD_KWS.md)もご確認ください。

<a id="hardware"></a>

## 腕と車輪を付ける

[Seeed Studio XIAO Robot Kit](https://jp.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)（**XIAO ESP32-S3 Plus**）、対応バッテリー、スマホを固定するホルダーを用意します。作例では走行用のエンコーダー付きモーターを 2 個、腕用のサーボを 2 個使います。

1. [日本語の組み立てガイド](https://wiki.seeedstudio.com/ja/xiao_robot_kit_getting_started/)を参考に組み立てます。ケースの 3D データは [MakerWorld](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design) と [Printables](https://www.printables.com/model/1937076-xiao-robot-kit-3d-enclosure-reference-design) にあります。
2. PC とボードを USB-C で接続し、Chrome または Edge で [Web 書き込みツール](https://ayproject.github.io/XIAO-Robot-Lab/)を開きます。対象のシリアルポートを選んで書き込みます。**ボード上の既存ファームウェアは上書きされます。**
3. スマホを固定し、**両輪が浮くように車体を安定した台に載せ、腕の可動範囲から手や物を離してください。** 接続中は自己紹介でも腕が動くことがあります。
4. スマホで **接続** をタップして Bluetooth の権限を許可し、機器を選びます。Android 11 以前ではスキャン時に位置情報の権限を求められることがあります。
5. **操作・アクション → プリセット動作 → 手を振る** をタップします。LLM の API キーは不要です。走らせる前に、車輪を浮かせた状態で **緊急停止 STOP** と切断時の停止を確認してください。

<details>
<summary><strong>自作の BLE ロボットを使う場合</strong></summary>

[BLE の仕様](./docs/BRING_YOUR_OWN_BODY.md)に合わせて GATT サービスを実装し、アプリからの `RV1` に `V|1` を返します。停止命令を優先し、対応している機能だけを通知します。ESP32、BLE 対応 Arduino、nRF52 などでも、通信仕様に対応するファームウェアが必要です。

Web 書き込みツールは[マニフェスト](./docs/manifest.json)に従ってブートローダー、パーティションテーブル、アプリを書き込みます。単体の `xiao_motor_firmware.bin` はアプリのイメージのみです。[ファームウェアの構成](./firmware/BASELINE.md)もご確認ください。

</details>

<a id="architecture"></a>

## 「手を振る」をタップしてから、腕が動き終わるまで

スマホが画面、カメラ、マイク、スピーカーを兼ねます。自由な指示には LLM で動作案を作り、Android 側で機体の機能やパラメーターの範囲を確認します。モーターやサーボの制御は ESP32-S3 が担当します。

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-architecture-en-dark.svg">
    <img src="./docs/assets/spark-architecture-en.svg" width="100%" alt="スマホが LLM の提案を確認し、BLE で指示を送ります。Seeed Studio XIAO Robot Board 上の XIAO ESP32-S3 Plus がサーボを動かし、完了を通知します（英語図解）。">
  </picture>
</p>

BLE で送るデータは 1 フレーム最大 20 バイトの ASCII 文字列です。たとえば、通し番号が 7 のときは次のようにやり取りします。

```text
Android  →  ESP32-S3    A|7|1    手を振るように指示
Android  ←  ESP32-S3    K|7      指示を受け付けた
Android  ←  ESP32-S3    F|7|0    動作が正常に完了した
```

`K` は受け付けの通知です。動作の結果は `F` で確認します。アプリの[動作プランの検証処理](./app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt)では、1 プランを最大 8 ステップに制限しています。

**停止ボタンは LLM の応答を待ちません。** 参照ファームウェアは BLE 切断時に車輪を止めます。走行中に必要な更新が途絶えた場合の有効期限は、直接操作では 450 ミリ秒、距離や角度を指定した走行・旋回では 1,200 ミリ秒です。[通信定数](./firmware/shared_protocol/robot_protocol.h)と [Android 側の実装](./app/src/main/java/com/ayproject/xiaorobotphone/robot/StickyRobotClient.kt)を参照してください。

<a id="build"></a>

## ソースからビルドする

JDK 17 と Android SDK 35 を用意するか、Android Studio でプロジェクトを開きます。

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows では `gradlew.bat :app:assembleDebug` を使います。署名が異なる APK は上書きできない場合があります。アンインストールすると端末内の設定が消えます。

| 変更したい部分 | 関連するコード |
| --- | --- |
| 表情や時計 | [RobotFace](./app/src/main/java/com/ayproject/xiaorobotphone/ui/RobotFace.kt) · [DeskPetViews](./app/src/main/java/com/ayproject/xiaorobotphone/ui/DeskPetViews.kt) |
| 日本語の表示・コマンド | [AppStrings](./app/src/main/java/com/ayproject/xiaorobotphone/agent/AppStrings.kt) · [PlanParser](./app/src/main/java/com/ayproject/xiaorobotphone/agent/PlanParser.kt) |
| カメラと空間認識 | [VisionService](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VisionService.kt) · [SpatialWorld](./app/src/main/java/com/ayproject/xiaorobotphone/agent/SpatialWorld.kt) |
| 自作の車体 | [BLE フレーム](./app/src/main/java/com/ayproject/xiaorobotphone/robot/Protocol.kt) · [ファームウェア](./firmware/robot_firmware/main/) |

<a id="contact"></a>

## お問い合わせ・コミュニティ

**どのスマホで Spark を動かしましたか？** 機種名や Android のバージョン、机に置いたときの写真などを [Discussions](https://github.com/AYproject/XIAO-Robot-Lab/discussions) や [X の @TaylorCoXUY64M](https://x.com/TaylorCoXUY64M) で教えてください。日本語表示で気になったところや、自作の車体もぜひ見せてください。

- 不具合の報告や機能の提案は [Issues](https://github.com/AYproject/XIAO-Robot-Lab/issues/new/choose) へ。変更を送る前に[コントリビューションガイド](./CONTRIBUTING.md)をご確認ください。
- 予期しない動作や停止の不具合、個人情報に関する問題は、[非公開の報告手順](./SECURITY.md)に従ってください。
- 共同開発などのご相談は AtomDev89（[yangdev89@gmail.com](mailto:yangdev89@gmail.com)）まで。

お手元のスマホに新しい使い道が見つかったら、[GitHub で Star](https://github.com/AYproject/XIAO-Robot-Lab) を付けていただけるとうれしいです。

## 謝辞とライセンス

Copyright 2026 AYproject

コードは [Apache 2.0](./LICENSE) で公開しています。[Seeed Studio の筐体の 3D モデル](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design)には別途 CC BY-NC-SA 4.0 が適用されます。ファームウェアは [XIAO Robot Kit Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky) をベースにしています。Ollama ガイドを改善してくださった [@flaviomartil](https://github.com/AYproject/XIAO-Robot-Lab/pull/6) さんに感謝します。

## 免責事項

XIAO Robot Lab は独立したオープンソースのロボットプロジェクトです。暗号資産、トークン、NFT の発行や推奨は行っていません。

本プロジェクトの名称、ロゴ、GitHub リポジトリ、開発者の名前を使用する第三者のトークンは、本プロジェクトとは無関係です。

ウォレットの接続、クリエイター手数料の受け取り、トークン関連の活動への参加をお願いすることはありません。
