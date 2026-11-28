# Selfmade Fly

自作ツールサーバー用のツール（NeoForge・Minecraft 1.21.1、ゲームに入れる mod）。

サバイバルでも、クリエイティブと同じように飛べるようにします（スペースを2回）。
外部ツールの「飛行」（https://github.com/orarange/selfmade-flight ）と同じことを、mod でするものです。
中継（relay）を使わないので、サーバーがオンラインモード（Microsoft のログイン）になっても飛べます。

## 使い方

1. ランチャーのツール一覧で「Selfmade Fly」を選んで遊ぶ
2. ゲームの中で **G** を押すと、飛行がオンになります（画面の下に「飛行：オン」と出ます）
   - オンのあいだ、スペースを2回押すと飛べます。もう2回でやめます（クリエイティブと同じ）
   - もう一度 G を押すとオフになります
   - **空中でオフにすると落ちます。** 地面に降りてからオフにしてください
3. キーは「設定 → 操作 → キー割り当て」の「Selfmade Fly」で変えられます

- はじめはオフです。オン・オフは覚えておかないので、ゲームを起動するたびにオフから始まります（ワールドやサーバーを移っても、ゲームを閉じるまではそのままです）
- クリエイティブとスペクテイターでは何もしません（もともと飛べるため）

## していること

ゲームの中の自分のプレイヤーについて、次の2つだけをします。

| どこ | していること |
| --- | --- |
| `SelfmadeFly.java` | オンのあいだ、自分のプレイヤーに「飛んでよい」の印（`abilities.mayfly`）を付ける。サーバーが印を外して送り直してきたら（ゲームモードの切り替えなど）、次の tick で付け直す。オフにしたら、この mod が付けた印だけを外し、飛ぶのをやめる |
| `mixin/LocalPlayerMixin.java` | サーバーに位置を送るとき、この mod の印で飛んでいるあいだだけ「地面にいる」にする（サーバーは飛んでいることを知らないので、そのままだと降りたときに落下のダメージを受けるため）。位置・向き・速さは変えません |

- 飛ぶ速さは変えません。バニラのクリエイティブの飛行と同じです（速さはサーバーが送ってくる値のまま）
- 飛ぶ・やめるの操作（スペース2回）は、バニラのクリエイティブの仕組みをそのまま使っています
- 通信・ファイルの読み書きはしません。サーバーへの独自のパケットも送りません（送るのは、バニラがいつも送る位置と、飛ぶのをやめたときの知らせだけです）
- ゲームの機能（capabilities）としては **flight（飛行）** と **no_fall（落下のダメージの無効化）** にあたります（外部ツールの「飛行」と同じ）
- サーバーに入れても何もしません（`dist = CLIENT`。mixin も `client` だけ）

## できないこと

- サーバーの `allow-flight` が `false` だと、浮いているとサーバーに外されます（自作ツールサーバーは `true`）
- サーバーから見ると、飛んでいるあいだは「地面にいる」になります。サーバーの挙動の検知（飛行・空中での速さ）は、
  flight を持つ承認済みツールを使っている人の飛行は問題にしません
- Minecraft 1.21.1・NeoForge 専用です

## 中身

- `src/main/java/io/github/orarange/selfmadefly/SelfmadeFly.java`：キーと、毎 tick の印の付け外し
- `src/main/java/io/github/orarange/selfmadefly/FlightState.java`：オン・オフと、印をどうするかの決めごと（Minecraft のクラスを使わない）
- `src/main/java/io/github/orarange/selfmadefly/mixin/LocalPlayerMixin.java`：サーバーに送る「地面にいる」
- `src/test/java/...`：`FlightState` のテスト

手元で試すとき：

```
.\gradlew.bat build      # ビルドとテスト。jar は build/libs/ にできる
.\gradlew.bat runClient  # この mod を入れた Minecraft が起動する
.\gradlew.bat runServer  # この mod を入れたサーバー（何もしないことの確認用）
```

はじめての mod キット（https://github.com/orarange/selfmade-starter-mod ）から作りました。

## ライセンス

MIT
