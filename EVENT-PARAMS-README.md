# Event spec params: `_view` jaisa raw naam -> valid `%x.name` token

## Problem
Logic editor root block (Define ...) me params **sirf `%b.x` / `%d.x` / `%s.x` / `%m.x` token** ke
roop me socket bante hain — `LogicEditorActivity` `kx.d()` se text todta hai aur
`charAt(1)` (`b` / `d` / `s` / `m`) dekh ke arg slot banata hai.

`eu.java` ke `putRootSpecParamsPart8()` me 14 events ke params raw naam (`_view`, `_group`,
`_checkedIds`, ...) the. Isliye block me "Define inputchip1 onCloseIconClick _view" dikhta tha
aur `_view` pe koi socket nahi banta tha.

## Fix (eu.java only)
Wo saare params valid token format me:

| Event | Pehle | Ab |
|---|---|---|
| onChipChecked | `_group`, `_checkedIds` | `%m.group`, `%m.checkedIds` |
| onButtonChecked | `_group`, `_checkedId`, `_isChecked` | `%m.group`, `%d.checkedId`, `%b.isChecked` |
| onRadioCheckedChanged | `_group`, `_checkedId` | `%m.group`, `%d.checkedId` |
| onRangeSliderValueChange | `_slider`, `_value`, `_fromUser` | `%m.slider`, `%d.value`, `%b.fromUser` |
| onCloseIconClick | `_view` | `%m.view` |
| onEndIconClick | `_view` | `%m.view` |
| onNavigationClick | `_view` | `%m.view` |
| onMenuItemClick | `_item` | `%m.item` |
| onReceivedError | `_view`, `_errorCode`, `_description`, `_failingUrl` | `%m.view`, `%d.errorCode`, `%s.description`, `%s.failingUrl` |
| onReceivedTitle | `_view`, `_title` | `%m.view`, `%s.title` |
| onWebProgressChanged | `_view`, `_newProgress` | `%m.view`, `%d.newProgress` |
| onVideoError | `_mp`, `_what`, `_extra` | `%m.mp`, `%d.what`, `%d.extra` |
| onPlaybackQualityChange | `_youTubePlayer`, `_playbackQuality` | `%m.youTubePlayer`, `%s.playbackQuality` |
| onYouTubeError | `_youTubePlayer`, `_error` | `%m.youTubePlayer`, `%s.error` |

Naam wahi rakhe hain jo generated `@Override` me hain (`_view`, `_group`, ...) — sirf type prefix
(`%m.` / `%d.` / `%b.` / `%s.`) add hua, isliye block ke andar arg ka naam wahi rehta hai.

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/fix-event-params.zip -d . && git add -A && git commit -m "fix: event spec params to valid %x.name tokens" && git push
```
