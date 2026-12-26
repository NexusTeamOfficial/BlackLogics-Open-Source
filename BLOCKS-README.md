# Naye blocks: YouTube player + DialogFragment / BottomSheetDialogFragment

## YouTube player (YouTubePlayerView)
| Block | Kya karta hai |
|---|---|
| YTPVPlay | `ytPlayer.play()` |
| YTPVPause | `ytPlayer.pause()` |
| YTPVLoadVideo | `ytPlayer.loadVideo(videoId, 0)` |
| YTPVCueVideo | `ytPlayer.cueVideo(videoId, 0)` |
| YTPVSeekTo | `ytPlayer.seekTo((float) sec)` |

Sab `view.getYouTubePlayerWhenReady(new YouTubePlayerCallback() { ... })` ke andar chalte hain,
kyunki 12.x me player sirf callback se milta hai (view pe direct play() nahi hai).

## Dialog / BottomSheet fragment
| Block | Generated code |
|---|---|
| dialogFragmentShow (%s class name) | `new X().show(getSupportFragmentManager(), "X");` |
| bottomSheetShow (%s class name) | wahi (BottomSheetDialogFragment bhi `.show(fm, tag)` use karta hai) |
| fragmentDismiss (%m.fragment) | `x.dismiss();` |

## Kahan add hua
- `eu.java` — putBuiltin (block spec + params)
- `hb.java` — putSpec (code generation)
- `et.java` — BLACKLOGICS_BUILTIN_COLORS
- `kq.java` — BL_PROFESSIONAL_LABELS (block ka text)
- `LogicEditorPalette.java` — YouTubePlayerView hone par palette me naye blocks

## Push
```
cd ~/bl_repo && git pull && unzip -o /storage/emulated/0/Download/blocks-youtube-dialog.zip -d . && git add -A && git commit -m "feat(blocks): youtube player controls + dialog/bottomsheet fragment show/dismiss" && git push
```
