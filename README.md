<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Pvot Feed

Pvot Feed is an open source news reader that shows the day's news as stories and then ends. When
several outlets report the same event, you see it once, with every outlet's take one tap away.

<a href="https://play.google.com/store/apps/details?id=org.prauga.feed"><img src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>

<p>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="The feed, with one card per story" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="How each outlet reported a story" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Choosing regions and topics" width="230">
</p>

## Features

- Articles about the same event become one card
- The 50 best new stories of the last day, then "You're caught up"
- Hand-picked outlets to start with, or any site, blog, YouTube channel, subreddit, Mastodon or
  Bluesky account
- Hide an outlet or mute a word; import and export OPML
- A clean reader that keeps opened articles offline
- Public mailing lists such as lore.kernel.org, with threads, patch series and coloured diffs

Requires Android 10 or newer.

## Privacy

There is no account and no server in between: your phone fetches the news straight from each outlet.
What you read, hide or mute stays on your phone. See the [privacy policy](PrivacyPolicy.md).

## Build

```sh
git clone https://github.com/PVOT-OSS/PvotFeed
cd PvotFeed
./gradlew assembleDebug
```

You need JDK 21 and the Android SDK.

## Chat

You can chat with the community on [Discord](https://discord.gg/mkYWaJhV6U).

## Reporting bugs

Open an [issue](https://github.com/PVOT-OSS/PvotFeed/issues) with:

- Steps to reproduce it
- What you did, and what happened
- Pvot Feed version
- Device / OS information

Leave out anything private.

## Contributing

Contributions welcome! Please see the [contributing guide](https://pvot-oss.github.io/contribute/guide/), and
sign off your commits (`git commit -s`). Before you open a pull request, run:

```sh
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test lintDebug testDebugUnitTest
```

## Contact

Pvot Feed is developed and maintained by [Saalim Quadri](https://github.com/danascape).

## License

Apache-2.0, see [LICENSE.md](LICENSE.md). News content belongs to the outlets that publish it.

Google Play and the Google Play logo are trademarks of Google LLC.
