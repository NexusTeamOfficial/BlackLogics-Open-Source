package com.nexusteam.internal;

import android.util.Pair;
import com.nexusteam.internal.beans.BlockBean;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import android.util.Log;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.utils.BlackLogicsUtil;

public class hb {
	private static final java.util.HashSet<String> SWP_RAW_INPUT_OPS = new java.util.HashSet<>(java.util.Arrays.asList("asdBoolean", "asdNumber", "asdString", "repeatKnownNum", "RepeatKnownNumDescending"));
	private String[] a = new String[]{"repeat", "+", "-", "*", "/", "%", ">", "=", "<", "&&", "||", "not"};
	private String[] b = new String[]{"+", "-", "*", "/", "%", ">", "=", "<", "&&", "||"};
	private String c;
	private String d;
	private es e;
	private ArrayList<BlockBean> f;
	private Map<String, BlockBean> g = null;
	private Map<String, String> customBlockSpecs = new HashMap<>();
	private String BLOCK_PATH = "/storage/emulated/0/.blacklogics/resources/block/My Block/block.json";
	
	public hb(String var1, es var2, String var3, ArrayList<BlockBean> var4) {
		this.c = var1;
		this.e = var2;
		this.d = var3;
		this.f = var4;
		this.loadCustomBlockSpecs();
	}
	
	private String a(BlockBean var1, String var2) {
		ArrayList var10 = new ArrayList();
		int var4 = 0;
		
		while(true) {
			int var5 = var1.parameters.size();
			byte var3 = 3;
			String var7;
			if (var4 >= var5) {
				short var13;
				String var16;
				var16 = var1.opCode;
				var13 = resolveOpIndex(var16);
				
				
				var16 = generateOpCode(var1, var10, var13, var16);
				
				var7 = var16;
				StringBuilder var12;
				if (this.b(var1.opCode, var2)) {
					var12 = new StringBuilder();
					var12.append("(");
					var12.append(var16);
					var12.append(")");
					var7 = var12.toString();
				}
				
				var2 = var7;
				if (var1.nextBlock >= 0) {
					var12 = new StringBuilder();
					var12.append(var7);
					var12.append("\r\n");
					var12.append(this.a(String.valueOf(var1.nextBlock), ""));
					var2 = var12.toString();
				}
				
				return var2;
			}
			
			var7 = (String)var1.parameters.get(var4);
			hc var6 = (hc)var1.getParamClassInfo().get(var4);
			if (var6.b("boolean")) {
				var3 = 0;
			} else if (var6.b("double")) {
				var3 = 1;
			} else if (var6.b("String")) {
				var3 = 2;
			}
			
			if (var3 == 2 && SWP_RAW_INPUT_OPS.contains(var1.opCode) && var7 != null && !var7.startsWith("@")) {
				var10.add(var7); // %s.inputOnly: raw text, no quotes
			} else {
				var10.add(this.a(var7, var3, var1.opCode));
			}
			++var4;
		}
	}

	private static final Map<String, Short> OPCODE_TO_INDEX = new HashMap<>();
	static {
		OPCODE_TO_INDEX.put("definedFunc", (short)0);
		OPCODE_TO_INDEX.put("getArg", (short)1);
		OPCODE_TO_INDEX.put("getVar", (short)2);
		OPCODE_TO_INDEX.put("setVarBoolean", (short)3);
		OPCODE_TO_INDEX.put("setVarInt", (short)4);
		OPCODE_TO_INDEX.put("increaseInt", (short)5);
		OPCODE_TO_INDEX.put("decreaseInt", (short)6);
		OPCODE_TO_INDEX.put("setVarString", (short)7);
		OPCODE_TO_INDEX.put("mapCreateNew", (short)8);
		OPCODE_TO_INDEX.put("mapPut", (short)9);
		OPCODE_TO_INDEX.put("mapGet", (short)10);
		OPCODE_TO_INDEX.put("mapContainKey", (short)11);
		OPCODE_TO_INDEX.put("mapRemoveKey", (short)12);
		OPCODE_TO_INDEX.put("mapSize", (short)13);
		OPCODE_TO_INDEX.put("mapClear", (short)14);
		OPCODE_TO_INDEX.put("mapIsEmpty", (short)15);
		OPCODE_TO_INDEX.put("mapGetAllKeys", (short)16);
		OPCODE_TO_INDEX.put("addListInt", (short)17);
		OPCODE_TO_INDEX.put("insertListInt", (short)18);
		OPCODE_TO_INDEX.put("getAtListInt", (short)19);
		OPCODE_TO_INDEX.put("indexListInt", (short)20);
		OPCODE_TO_INDEX.put("containListInt", (short)21);
		OPCODE_TO_INDEX.put("addListStr", (short)22);
		OPCODE_TO_INDEX.put("insertListStr", (short)23);
		OPCODE_TO_INDEX.put("getAtListStr", (short)24);
		OPCODE_TO_INDEX.put("indexListStr", (short)25);
		OPCODE_TO_INDEX.put("containListStr", (short)26);
		OPCODE_TO_INDEX.put("addListMap", (short)27);
		OPCODE_TO_INDEX.put("insertListMap", (short)28);
		OPCODE_TO_INDEX.put("getAtListMap", (short)29);
		OPCODE_TO_INDEX.put("setListMap", (short)30);
		OPCODE_TO_INDEX.put("containListMap", (short)31);
		OPCODE_TO_INDEX.put("addMapToList", (short)32);
		OPCODE_TO_INDEX.put("insertMapToList", (short)33);
		OPCODE_TO_INDEX.put("getMapInList", (short)34);
		OPCODE_TO_INDEX.put("deleteList", (short)35);
		OPCODE_TO_INDEX.put("lengthList", (short)36);
		OPCODE_TO_INDEX.put("clearList", (short)37);
		OPCODE_TO_INDEX.put("forever", (short)38);
		OPCODE_TO_INDEX.put("repeat", (short)39);
		OPCODE_TO_INDEX.put("if", (short)40);
		OPCODE_TO_INDEX.put("ifElse", (short)41);
		OPCODE_TO_INDEX.put("break", (short)42);
		OPCODE_TO_INDEX.put("true", (short)43);
		OPCODE_TO_INDEX.put("false", (short)44);
		OPCODE_TO_INDEX.put("not", (short)45);
		OPCODE_TO_INDEX.put("+", (short)46);
		OPCODE_TO_INDEX.put("-", (short)47);
		OPCODE_TO_INDEX.put("*", (short)48);
		OPCODE_TO_INDEX.put("/", (short)49);
		OPCODE_TO_INDEX.put("%", (short)50);
		OPCODE_TO_INDEX.put(">", (short)51);
		OPCODE_TO_INDEX.put("<", (short)52);
		OPCODE_TO_INDEX.put("=", (short)53);
		OPCODE_TO_INDEX.put("&&", (short)54);
		OPCODE_TO_INDEX.put("||", (short)55);
		OPCODE_TO_INDEX.put("random", (short)56);
		OPCODE_TO_INDEX.put("stringLength", (short)57);
		OPCODE_TO_INDEX.put("stringJoin", (short)58);
		OPCODE_TO_INDEX.put("stringIndex", (short)59);
		OPCODE_TO_INDEX.put("stringLastIndex", (short)60);
		OPCODE_TO_INDEX.put("stringSub", (short)61);
		OPCODE_TO_INDEX.put("stringEquals", (short)62);
		OPCODE_TO_INDEX.put("stringContains", (short)63);
		OPCODE_TO_INDEX.put("stringReplace", (short)64);
		OPCODE_TO_INDEX.put("stringReplaceFirst", (short)65);
		OPCODE_TO_INDEX.put("stringReplaceAll", (short)66);
		OPCODE_TO_INDEX.put("toNumber", (short)67);
		OPCODE_TO_INDEX.put("currentTime", (short)68);
		OPCODE_TO_INDEX.put("trim", (short)69);
		OPCODE_TO_INDEX.put("toUpperCase", (short)70);
		OPCODE_TO_INDEX.put("toLowerCase", (short)71);
		OPCODE_TO_INDEX.put("toString", (short)72);
		OPCODE_TO_INDEX.put("toStringWithDecimal", (short)73);
		OPCODE_TO_INDEX.put("toStringFormat", (short)74);
		OPCODE_TO_INDEX.put("addSourceDirectly", (short)75);
		OPCODE_TO_INDEX.put("strToMap", (short)76);
		OPCODE_TO_INDEX.put("mapToStr", (short)77);
		OPCODE_TO_INDEX.put("strToListMap", (short)78);
		OPCODE_TO_INDEX.put("listMapToStr", (short)79);
		OPCODE_TO_INDEX.put("mathGetDip", (short)80);
		OPCODE_TO_INDEX.put("mathGetDisplayWidth", (short)81);
		OPCODE_TO_INDEX.put("mathGetDisplayHeight", (short)82);
		OPCODE_TO_INDEX.put("mathPi", (short)83);
		OPCODE_TO_INDEX.put("mathE", (short)84);
		OPCODE_TO_INDEX.put("mathPow", (short)85);
		OPCODE_TO_INDEX.put("mathMin", (short)86);
		OPCODE_TO_INDEX.put("mathMax", (short)87);
		OPCODE_TO_INDEX.put("mathSqrt", (short)88);
		OPCODE_TO_INDEX.put("mathAbs", (short)89);
		OPCODE_TO_INDEX.put("mathRound", (short)90);
		OPCODE_TO_INDEX.put("mathCeil", (short)91);
		OPCODE_TO_INDEX.put("mathFloor", (short)92);
		OPCODE_TO_INDEX.put("mathSin", (short)93);
		OPCODE_TO_INDEX.put("mathCos", (short)94);
		OPCODE_TO_INDEX.put("mathTan", (short)95);
		OPCODE_TO_INDEX.put("mathAsin", (short)96);
		OPCODE_TO_INDEX.put("mathAcos", (short)97);
		OPCODE_TO_INDEX.put("mathAtan", (short)98);
		OPCODE_TO_INDEX.put("mathExp", (short)99);
		OPCODE_TO_INDEX.put("mathLog", (short)100);
		OPCODE_TO_INDEX.put("mathLog10", (short)101);
		OPCODE_TO_INDEX.put("mathToRadian", (short)102);
		OPCODE_TO_INDEX.put("mathToDegree", (short)103);
		OPCODE_TO_INDEX.put("viewOnClick", (short)104);
		OPCODE_TO_INDEX.put("isDrawerOpen", (short)105);
		OPCODE_TO_INDEX.put("openDrawer", (short)106);
		OPCODE_TO_INDEX.put("closeDrawer", (short)107);
		OPCODE_TO_INDEX.put("setEnable", (short)108);
		OPCODE_TO_INDEX.put("getEnable", (short)109);
		OPCODE_TO_INDEX.put("setText", (short)110);
		OPCODE_TO_INDEX.put("setTypeface", (short)111);
		OPCODE_TO_INDEX.put("getText", (short)112);
		OPCODE_TO_INDEX.put("setBgColor", (short)113);
		OPCODE_TO_INDEX.put("setBgResource", (short)114);
		OPCODE_TO_INDEX.put("setTextColor", (short)115);
		OPCODE_TO_INDEX.put("setImage", (short)116);
		OPCODE_TO_INDEX.put("setColorFilter", (short)117);
		OPCODE_TO_INDEX.put("requestFocus", (short)118);
		OPCODE_TO_INDEX.put("doToast", (short)119);
		OPCODE_TO_INDEX.put("copyToClipboard", (short)120);
		OPCODE_TO_INDEX.put("setTitle", (short)121);
		OPCODE_TO_INDEX.put("intentSetAction", (short)122);
		OPCODE_TO_INDEX.put("intentSetData", (short)123);
		OPCODE_TO_INDEX.put("intentSetScreen", (short)124);
		OPCODE_TO_INDEX.put("intentPutExtra", (short)125);
		OPCODE_TO_INDEX.put("intentSetFlags", (short)126);
		OPCODE_TO_INDEX.put("intentGetString", (short)127);
		OPCODE_TO_INDEX.put("startActivity", (short)128);
		OPCODE_TO_INDEX.put("finishActivity", (short)129);
		OPCODE_TO_INDEX.put("fileSetFileName", (short)130);
		OPCODE_TO_INDEX.put("fileGetData", (short)131);
		OPCODE_TO_INDEX.put("fileSetData", (short)132);
		OPCODE_TO_INDEX.put("fileRemoveData", (short)133);
		OPCODE_TO_INDEX.put("calendarGetNow", (short)134);
		OPCODE_TO_INDEX.put("calendarAdd", (short)135);
		OPCODE_TO_INDEX.put("calendarSet", (short)136);
		OPCODE_TO_INDEX.put("calendarFormat", (short)137);
		OPCODE_TO_INDEX.put("calendarDiff", (short)138);
		OPCODE_TO_INDEX.put("calendarGetTime", (short)139);
		OPCODE_TO_INDEX.put("calendarSetTime", (short)140);
		OPCODE_TO_INDEX.put("setVisible", (short)141);
		OPCODE_TO_INDEX.put("setClickable", (short)142);
		OPCODE_TO_INDEX.put("setRotate", (short)143);
		OPCODE_TO_INDEX.put("getRotate", (short)144);
		OPCODE_TO_INDEX.put("setAlpha", (short)145);
		OPCODE_TO_INDEX.put("getAlpha", (short)146);
		OPCODE_TO_INDEX.put("setTranslationX", (short)147);
		OPCODE_TO_INDEX.put("getTranslationX", (short)148);
		OPCODE_TO_INDEX.put("setTranslationY", (short)149);
		OPCODE_TO_INDEX.put("getTranslationY", (short)150);
		OPCODE_TO_INDEX.put("setScaleX", (short)151);
		OPCODE_TO_INDEX.put("getScaleX", (short)152);
		OPCODE_TO_INDEX.put("setScaleY", (short)153);
		OPCODE_TO_INDEX.put("getScaleY", (short)154);
		OPCODE_TO_INDEX.put("getLocationX", (short)155);
		OPCODE_TO_INDEX.put("getLocationY", (short)156);
		OPCODE_TO_INDEX.put("setChecked", (short)157);
		OPCODE_TO_INDEX.put("getChecked", (short)158);
		OPCODE_TO_INDEX.put("listSetData", (short)159);
		OPCODE_TO_INDEX.put("listSetCustomViewData", (short)160);
		OPCODE_TO_INDEX.put("listRefresh", (short)161);
		OPCODE_TO_INDEX.put("listSetItemChecked", (short)162);
		OPCODE_TO_INDEX.put("listGetCheckedPosition", (short)163);
		OPCODE_TO_INDEX.put("listGetCheckedPositions", (short)164);
		OPCODE_TO_INDEX.put("listGetCheckedCount", (short)165);
		OPCODE_TO_INDEX.put("listSmoothScrollTo", (short)166);
		OPCODE_TO_INDEX.put("spnSetData", (short)167);
		OPCODE_TO_INDEX.put("spnRefresh", (short)168);
		OPCODE_TO_INDEX.put("spnSetSelection", (short)169);
		OPCODE_TO_INDEX.put("spnGetSelection", (short)170);
		OPCODE_TO_INDEX.put("webViewLoadUrl", (short)171);
		OPCODE_TO_INDEX.put("webViewGetUrl", (short)172);
		OPCODE_TO_INDEX.put("webViewSetCacheMode", (short)173);
		OPCODE_TO_INDEX.put("webViewCanGoBack", (short)174);
		OPCODE_TO_INDEX.put("webViewCanGoForward", (short)175);
		OPCODE_TO_INDEX.put("webViewGoBack", (short)176);
		OPCODE_TO_INDEX.put("webViewGoForward", (short)177);
		OPCODE_TO_INDEX.put("webViewClearCache", (short)178);
		OPCODE_TO_INDEX.put("webViewClearHistory", (short)179);
		OPCODE_TO_INDEX.put("webViewStopLoading", (short)180);
		OPCODE_TO_INDEX.put("webViewZoomIn", (short)181);
		OPCODE_TO_INDEX.put("webViewZoomOut", (short)182);
		OPCODE_TO_INDEX.put("calendarViewGetDate", (short)183);
		OPCODE_TO_INDEX.put("calendarViewSetDate", (short)184);
		OPCODE_TO_INDEX.put("calendarViewSetMinDate", (short)185);
		OPCODE_TO_INDEX.put("calnedarViewSetMaxDate", (short)186);
		OPCODE_TO_INDEX.put("adViewLoadAd", (short)187);
		OPCODE_TO_INDEX.put("mapViewSetMapType", (short)188);
		OPCODE_TO_INDEX.put("mapViewMoveCamera", (short)189);
		OPCODE_TO_INDEX.put("mapViewZoomTo", (short)190);
		OPCODE_TO_INDEX.put("mapViewZoomIn", (short)191);
		OPCODE_TO_INDEX.put("mapViewZoomOut", (short)192);
		OPCODE_TO_INDEX.put("mapViewAddMarker", (short)193);
		OPCODE_TO_INDEX.put("mapViewSetMarkerInfo", (short)194);
		OPCODE_TO_INDEX.put("mapViewSetMarkerPosition", (short)195);
		OPCODE_TO_INDEX.put("mapViewSetMarkerColor", (short)196);
		OPCODE_TO_INDEX.put("mapViewSetMarkerIcon", (short)197);
		OPCODE_TO_INDEX.put("mapViewSetMarkerVisible", (short)198);
		OPCODE_TO_INDEX.put("vibratorAction", (short)199);
		OPCODE_TO_INDEX.put("timerAfter", (short)200);
		OPCODE_TO_INDEX.put("timerEvery", (short)201);
		OPCODE_TO_INDEX.put("timerCancel", (short)202);
		OPCODE_TO_INDEX.put("firebaseAdd", (short)203);
		OPCODE_TO_INDEX.put("firebasePush", (short)204);
		OPCODE_TO_INDEX.put("firebaseGetPushKey", (short)205);
		OPCODE_TO_INDEX.put("firebaseDelete", (short)206);
		OPCODE_TO_INDEX.put("firebaseGetChildren", (short)207);
		OPCODE_TO_INDEX.put("firebaseauthCreateUser", (short)208);
		OPCODE_TO_INDEX.put("firebaseauthSignInUser", (short)209);
		OPCODE_TO_INDEX.put("firebaseauthSignInAnonymously", (short)210);
		OPCODE_TO_INDEX.put("firebaseauthIsLoggedIn", (short)211);
		OPCODE_TO_INDEX.put("firebaseauthGetCurrentUser", (short)212);
		OPCODE_TO_INDEX.put("firebaseauthGetUid", (short)213);
		OPCODE_TO_INDEX.put("firebaseauthResetPassword", (short)214);
		OPCODE_TO_INDEX.put("firebaseauthSignOutUser", (short)215);
		OPCODE_TO_INDEX.put("firebaseStartListen", (short)216);
		OPCODE_TO_INDEX.put("firebaseStopListen", (short)217);
		OPCODE_TO_INDEX.put("gyroscopeStartListen", (short)218);
		OPCODE_TO_INDEX.put("gyroscopeStopListen", (short)219);
		OPCODE_TO_INDEX.put("dialogSetTitle", (short)220);
		OPCODE_TO_INDEX.put("dialogSetMessage", (short)221);
		OPCODE_TO_INDEX.put("dialogShow", (short)222);
		OPCODE_TO_INDEX.put("dialogOkButton", (short)223);
		OPCODE_TO_INDEX.put("dialogCancelButton", (short)224);
		OPCODE_TO_INDEX.put("dialogNeutralButton", (short)225);
		OPCODE_TO_INDEX.put("mediaplayerCreate", (short)226);
		OPCODE_TO_INDEX.put("mediaplayerStart", (short)227);
		OPCODE_TO_INDEX.put("mediaplayerPause", (short)228);
		OPCODE_TO_INDEX.put("mediaplayerSeek", (short)229);
		OPCODE_TO_INDEX.put("mediaplayerGetCurrent", (short)230);
		OPCODE_TO_INDEX.put("mediaplayerGetDuration", (short)231);
		OPCODE_TO_INDEX.put("mediaplayerReset", (short)232);
		OPCODE_TO_INDEX.put("mediaplayerRelease", (short)233);
		OPCODE_TO_INDEX.put("mediaplayerIsPlaying", (short)234);
		OPCODE_TO_INDEX.put("mediaplayerSetLooping", (short)235);
		OPCODE_TO_INDEX.put("mediaplayerIsLooping", (short)236);
		OPCODE_TO_INDEX.put("soundpoolCreate", (short)237);
		OPCODE_TO_INDEX.put("soundpoolLoad", (short)238);
		OPCODE_TO_INDEX.put("soundpoolStreamPlay", (short)239);
		OPCODE_TO_INDEX.put("soundpoolStreamStop", (short)240);
		OPCODE_TO_INDEX.put("setThumbResource", (short)241);
		OPCODE_TO_INDEX.put("setTrackResource", (short)242);
		OPCODE_TO_INDEX.put("seekBarSetProgress", (short)243);
		OPCODE_TO_INDEX.put("seekBarGetProgress", (short)244);
		OPCODE_TO_INDEX.put("seekBarSetMax", (short)245);
		OPCODE_TO_INDEX.put("seekBarGetMax", (short)246);
		OPCODE_TO_INDEX.put("objectanimatorSetTarget", (short)247);
		OPCODE_TO_INDEX.put("objectanimatorSetProperty", (short)248);
		OPCODE_TO_INDEX.put("objectanimatorSetValue", (short)249);
		OPCODE_TO_INDEX.put("objectanimatorSetFromTo", (short)250);
		OPCODE_TO_INDEX.put("objectanimatorSetDuration", (short)251);
		OPCODE_TO_INDEX.put("objectanimatorSetRepeatMode", (short)252);
		OPCODE_TO_INDEX.put("objectanimatorSetRepeatCount", (short)253);
		OPCODE_TO_INDEX.put("objectanimatorSetInterpolator", (short)254);
		OPCODE_TO_INDEX.put("objectanimatorStart", (short)255);
		OPCODE_TO_INDEX.put("objectanimatorCancel", (short)256);
		OPCODE_TO_INDEX.put("objectanimatorIsRunning", (short)257);
		OPCODE_TO_INDEX.put("interstitialadCreate", (short)258);
		OPCODE_TO_INDEX.put("interstitialadLoadAd", (short)259);
		OPCODE_TO_INDEX.put("interstitialadShow", (short)260);
		OPCODE_TO_INDEX.put("firebasestorageUploadFile", (short)261);
		OPCODE_TO_INDEX.put("firebasestorageDownloadFile", (short)262);
		OPCODE_TO_INDEX.put("firebasestorageDelete", (short)263);
		OPCODE_TO_INDEX.put("fileutilread", (short)264);
		OPCODE_TO_INDEX.put("fileutilwrite", (short)265);
		OPCODE_TO_INDEX.put("fileutilcopy", (short)266);
		OPCODE_TO_INDEX.put("fileutilmove", (short)267);
		OPCODE_TO_INDEX.put("fileutildelete", (short)268);
		OPCODE_TO_INDEX.put("fileutilisexist", (short)269);
		OPCODE_TO_INDEX.put("fileutilmakedir", (short)270);
		OPCODE_TO_INDEX.put("fileutillistdir", (short)271);
		OPCODE_TO_INDEX.put("fileutilisdir", (short)272);
		OPCODE_TO_INDEX.put("fileutilisfile", (short)273);
		OPCODE_TO_INDEX.put("fileutillength", (short)274);
		OPCODE_TO_INDEX.put("fileutilStartsWith", (short)275);
		OPCODE_TO_INDEX.put("fileutilEndsWith", (short)276);
		OPCODE_TO_INDEX.put("fileutilGetLastSegmentPath", (short)277);
		OPCODE_TO_INDEX.put("getExternalStorageDir", (short)278);
		OPCODE_TO_INDEX.put("getPackageDataDir", (short)279);
		OPCODE_TO_INDEX.put("getPublicDir", (short)280);
		OPCODE_TO_INDEX.put("resizeBitmapFileRetainRatio", (short)281);
		OPCODE_TO_INDEX.put("resizeBitmapFileToSquare", (short)282);
		OPCODE_TO_INDEX.put("resizeBitmapFileToCircle", (short)283);
		OPCODE_TO_INDEX.put("resizeBitmapFileWithRoundedBorder", (short)284);
		OPCODE_TO_INDEX.put("cropBitmapFileFromCenter", (short)285);
		OPCODE_TO_INDEX.put("rotateBitmapFile", (short)286);
		OPCODE_TO_INDEX.put("scaleBitmapFile", (short)287);
		OPCODE_TO_INDEX.put("skewBitmapFile", (short)288);
		OPCODE_TO_INDEX.put("setBitmapFileColorFilter", (short)289);
		OPCODE_TO_INDEX.put("setBitmapFileBrightness", (short)290);
		OPCODE_TO_INDEX.put("setBitmapFileContrast", (short)291);
		OPCODE_TO_INDEX.put("getJpegRotate", (short)292);
		OPCODE_TO_INDEX.put("filepickerstartpickfiles", (short)293);
		OPCODE_TO_INDEX.put("camerastarttakepicture", (short)294);
		OPCODE_TO_INDEX.put("setImageFilePath", (short)295);
		OPCODE_TO_INDEX.put("setImageUrl", (short)296);
		OPCODE_TO_INDEX.put("setHint", (short)297);
		OPCODE_TO_INDEX.put("setHintTextColor", (short)298);
		OPCODE_TO_INDEX.put("requestnetworkSetParams", (short)299);
		OPCODE_TO_INDEX.put("requestnetworkSetHeaders", (short)300);
		OPCODE_TO_INDEX.put("requestnetworkStartRequestNetwork", (short)301);
		OPCODE_TO_INDEX.put("progressBarSetIndeterminate", (short)302);
		OPCODE_TO_INDEX.put("textToSpeechSetPitch", (short)303);
		OPCODE_TO_INDEX.put("textToSpeechSetSpeechRate", (short)304);
		OPCODE_TO_INDEX.put("textToSpeechSpeak", (short)305);
		OPCODE_TO_INDEX.put("textToSpeechIsSpeaking", (short)306);
		OPCODE_TO_INDEX.put("textToSpeechStop", (short)307);
		OPCODE_TO_INDEX.put("textToSpeechShutdown", (short)308);
		OPCODE_TO_INDEX.put("speechToTextStartListening", (short)309);
		OPCODE_TO_INDEX.put("speechToTextStopListening", (short)310);
		OPCODE_TO_INDEX.put("speechToTextShutdown", (short)311);
		OPCODE_TO_INDEX.put("bluetoothConnectReadyConnection", (short)312);
		OPCODE_TO_INDEX.put("bluetoothConnectReadyConnectionToUuid", (short)313);
		OPCODE_TO_INDEX.put("bluetoothConnectStartConnection", (short)314);
		OPCODE_TO_INDEX.put("bluetoothConnectStartConnectionToUuid", (short)315);
		OPCODE_TO_INDEX.put("bluetoothConnectStopConnection", (short)316);
		OPCODE_TO_INDEX.put("bluetoothConnectSendData", (short)317);
		OPCODE_TO_INDEX.put("bluetoothConnectIsBluetoothEnabled", (short)318);
		OPCODE_TO_INDEX.put("bluetoothConnectIsBluetoothActivated", (short)319);
		OPCODE_TO_INDEX.put("bluetoothConnectActivateBluetooth", (short)320);
		OPCODE_TO_INDEX.put("bluetoothConnectGetPairedDevices", (short)321);
		OPCODE_TO_INDEX.put("bluetoothConnectGetRandomUuid", (short)322);
		OPCODE_TO_INDEX.put("locationManagerRequestLocationUpdates", (short)323);
		OPCODE_TO_INDEX.put("locationManagerRemoveUpdates", (short)324);
		OPCODE_TO_INDEX.put("stringReverse", (short)325);
		OPCODE_TO_INDEX.put("faReturnFragment", (short)326);
		OPCODE_TO_INDEX.put("faReturnTitle", (short)327);
		OPCODE_TO_INDEX.put("faReturnCount", (short)328);
	}

	/** Every built-in opcode the generator can write. */
	public static java.util.Set<String> knownOpcodes() {
		return new java.util.LinkedHashSet<String>(OPCODE_TO_INDEX.keySet());
	}

	private short resolveOpIndex(String opcode) {
		Short idx = OPCODE_TO_INDEX.get(opcode);
		return idx != null ? idx : -1;
	}

	private String generateOpCode(BlockBean var1, ArrayList var10, short var13, String opcode) {
		if (var13 < 0) return genCode_S27(var1, var10, var13, opcode);
		if (var13 <= 11) return genCode_S0(var1, var10, var13, opcode);
		if (var13 <= 23) return genCode_S1(var1, var10, var13, opcode);
		if (var13 <= 35) return genCode_S2(var1, var10, var13, opcode);
		if (var13 <= 47) return genCode_S3(var1, var10, var13, opcode);
		if (var13 <= 59) return genCode_S4(var1, var10, var13, opcode);
		if (var13 <= 71) return genCode_S5(var1, var10, var13, opcode);
		if (var13 <= 83) return genCode_S6(var1, var10, var13, opcode);
		if (var13 <= 95) return genCode_S7(var1, var10, var13, opcode);
		if (var13 <= 107) return genCode_S8(var1, var10, var13, opcode);
		if (var13 <= 119) return genCode_S9(var1, var10, var13, opcode);
		if (var13 <= 131) return genCode_S10(var1, var10, var13, opcode);
		if (var13 <= 143) return genCode_S11(var1, var10, var13, opcode);
		if (var13 <= 155) return genCode_S12(var1, var10, var13, opcode);
		if (var13 <= 167) return genCode_S13(var1, var10, var13, opcode);
		if (var13 <= 179) return genCode_S14(var1, var10, var13, opcode);
		if (var13 <= 191) return genCode_S15(var1, var10, var13, opcode);
		if (var13 <= 203) return genCode_S16(var1, var10, var13, opcode);
		if (var13 <= 215) return genCode_S17(var1, var10, var13, opcode);
		if (var13 <= 227) return genCode_S18(var1, var10, var13, opcode);
		if (var13 <= 239) return genCode_S19(var1, var10, var13, opcode);
		if (var13 <= 251) return genCode_S20(var1, var10, var13, opcode);
		if (var13 <= 263) return genCode_S21(var1, var10, var13, opcode);
		if (var13 <= 275) return genCode_S22(var1, var10, var13, opcode);
		if (var13 <= 287) return genCode_S23(var1, var10, var13, opcode);
		if (var13 <= 299) return genCode_S24(var1, var10, var13, opcode);
		if (var13 <= 311) return genCode_S25(var1, var10, var13, opcode);
		if (var13 <= 323) return genCode_S26(var1, var10, var13, opcode);
		if (var13 <= 328) return genCode_S27(var1, var10, var13, opcode);
		return genCode_S27(var1, var10, var13, opcode);
	}

	private String genCode_S0(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 0:
					if (var1.parameters.size() <= 0) {
						var27 = var1.spec.indexOf(" ");
						if (var27 < 0) {
							var28 = new StringBuilder();
							var28.append("_");
							var28.append(var1.spec);
							var28.append("();");
							var16 = var28.toString();
						} else {
							var28 = new StringBuilder();
							var28.append("_");
							var28.append(var1.spec.substring(0, var27));
							var28.append("();");
							var16 = var28.toString();
						}
					} else {
						var27 = var1.spec.indexOf(" ");
						var7 = var1.spec.substring(0, var27);
						var28 = new StringBuilder();
						var28.append("_");
						var28.append(var7);
						var28.append("(");
						var16 = var28.toString();
						var27 = 0;
						boolean var14 = true;
						
						boolean var15;
						for(var15 = false; var27 < var10.size(); var14 = false) {
							var7 = var16;
							if (!var14) {
								var24 = new StringBuilder();
								var24.append(var16);
								var24.append(", ");
								var7 = var24.toString();
							}
							
							var16 = (String)var10.get(var27);
							if (var16.length() <= 0) {
								hc var26 = (hc)var1.getParamClassInfo().get(var27);
								if (var26.b("boolean")) {
									var28 = new StringBuilder();
									var28.append(var7);
									var28.append("true");
									var16 = var28.toString();
								} else if (var26.b("double")) {
									var28 = new StringBuilder();
									var28.append(var7);
									var28.append("0");
									var16 = var28.toString();
								} else {
									var16 = var7;
									if (var26.b("String")) {
										var15 = true;
										var16 = var7;
									}
								}
							} else {
								var23 = new StringBuilder();
								var23.append(var7);
								var23.append(var16);
								var16 = var23.toString();
							}
							
							++var27;
						}
						
						var24 = new StringBuilder();
						var24.append(var16);
						var24.append(");");
						var16 = var24.toString();
						if (var15) {
							var16 = "";
						}
					}
					break;
					case 1:
					var16 = var1.spec;
					var24 = new StringBuilder();
					var24.append("_");
					var24.append(var16);
					var16 = var24.toString();
					break;
					case 2:
					var16 = var1.spec;
					break;
					case 3:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "false";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + " = " + var16 + ";";
					}
					break;
					case 4:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + " = " + var16 + ";";
					}
					break;
					case 5:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + "++;";
					}
					break;
					case 6:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + "--;";
					}
					break;
					case 7:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + " = " + var7 + ";";
					}
					break;
					case 8:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + " = new HashMap<>();";
					}
					break;
					case 9:
					var9 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".put(" + var16 + ", " + var7 + ");";
					}
					break;
					case 10:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".get(" + var16 + ").toString()";
					}
					break;
					case 11:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".containsKey(" + var16 + ")";
					}
					break;
		}
		return var16;
	}

	private String genCode_S1(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 12:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".remove(" + var16 + ");";
					}
					break;
					case 13:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".size()";
					}
					break;
					case 14:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".clear();";
					}
					break;
					case 15:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isEmpty()";
					}
					break;
					case 16:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = "BlackLogicsUtil.getAllKeysFromMap(" + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 17:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".add(Double.valueOf(" + var16 + "));";
					} else {
						var16 = "";
					}
					break;
					case 18:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() > 0 && var7.length() > 0 && var8.length() > 0) {
						var16 = var8 + ".add((int)(" + var7 + "), Double.valueOf(" + var16 + "));";
					} else {
						var16 = "";
					}
					break;
					case 19:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".get((int)(" + var16 + ")).doubleValue()";
					} else {
						var16 = "";
					}
					break;
					case 20:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".indexOf(" + var16 + ")";
					} else {
						var16 = "";
					}
					break;
					case 21:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".contains(" + var7 + ")";
					} else {
						var16 = "";
					}
					break;
					case 22:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".add(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 23:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var7.length() > 0 && var16.length() > 0 && var8.length() > 0) {
						var16 = var8 + ".add((int)(" + var16 + "), " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S2(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 24:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".get((int)(" + var16 + "))";
					} else {
						var16 = "";
					}
					break;
					case 25:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".indexOf(" + var16 + ")";
					} else {
						var16 = "";
					}
					break;
					case 26:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".contains(" + var7 + ")";
					} else {
						var16 = "";
					}
					break;
					case 27:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var23 = new StringBuilder();
						var23.append("{\r\n");
						var23.append("HashMap<String, Object> _item = new HashMap<>();");
						var23.append("\r\n");
						var23.append("_item.put(" + var16 + ", " + var7 + ");");
						var23.append("\r\n");
						var23.append(var9 + ".add(_item);");
						var23.append("\r\n");
						var23.append("}");
						var23.append("\r\n");
						var16 = var23.toString();
					}
					break;
					case 28:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var17 = (String)var10.get(3);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					var8 = var9;
					if (var9.length() <= 0) {
						var8 = "0";
					}
					
					if (var17.length() <= 0) {
						var16 = "";
					} else {
						var22 = new StringBuilder();
						var22.append("{\r\n");
						var22.append("HashMap<String, Object> _item = new HashMap<>();");
						var22.append("\r\n");
						var22.append("_item.put(" + var16 + ", " + var7 + ");");
						var22.append("\r\n");
						var22.append(var17 + ".add((int)" + var8 + ", _item);");
						var22.append("\r\n");
						var22.append("}");
						var22.append("\r\n");
						var16 = var22.toString();
					}
					break;
					case 29:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".get((int)" + var16 + ").get(" + var7 + ").toString()";
					}
					break;
					case 30:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var17 = (String)var10.get(3);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					var8 = var9;
					if (var9.length() <= 0) {
						var8 = "0";
					}
					
					if (var17.length() <= 0) {
						var16 = "";
					} else {
						var16 = var17 + ".get((int)" + var8 + ").put(" + var16 + ", " + var7 + ");";
					}
					break;
					case 31:
					var9 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".get((int)" + var16 + ").containsKey(" + var7 + ")";
					}
					break;
					case 32:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".add(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 33:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() > 0 && var9.length() > 0) {
						var16 = var9 + ".add((int)" + var16 + ", " + var8 + ");";
					} else {
						var16 = "";
					}
					break;
					case 34:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() > 0 && var9.length() > 0) {
						var16 = var9 + " = " + var8 + ".get((int)" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 35:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + ".remove((int)(" + var16 + "));";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S3(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 36:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".size()";
					}
					break;
					case 37:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".clear();";
					}
					break;
					case 38:
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					// an empty "repeat forever" is an endless loop on the UI thread (ANR).
					// Emit a comment instead of while(true) { } when nothing is inside it.
					if (var16 == null || var16.trim().length() == 0) {
						var16 = "// repeat forever: body is empty, nothing to run";
					} else {
						var16 = "while(true) {\r\n" + var16 + "\r\n}";
					}
					break;
					case 39:
					var8 = (String)var10.get(0);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var23 = new StringBuilder();
					var23.append("_repeat");
					var23.append(var1.id);
					var8 = var23.toString();
					var16 = "for(int " + var8 + " = 0; " + var8 + " < (int)(" + var7 + "); " + var8 + "++) {\r\n" + var16 + "\r\n}";
					break;

					case 40:
					var8 = (String)var10.get(0);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "true";
					}
					
					// empty condition + empty body used to leave "if (true) { }" in the app
					if (var8.length() <= 0 && (var16 == null || var16.trim().length() == 0)) {
						var16 = "// if: condition and body are empty, nothing to run";
					} else {
						var16 = "if (" + var7 + ") {\r\n" + var16 + "\r\n}";
					}
					break;
					case 41:
					var9 = (String)var10.get(0);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					var7 = "";
					if (var1.subStack2 >= 0) {
						var7 = this.a(String.valueOf(var1.subStack2), "");
					}
					
					var8 = var9;
					if (var9.length() <= 0) {
						var8 = "true";
					}
					
					// empty condition + both branches empty used to leave "if (true) { } else { }"
					boolean _emptyThen = var16 == null || var16.trim().length() == 0;
					boolean _emptyElse = var7 == null || var7.trim().length() == 0;
					if (var9.length() <= 0 && _emptyThen && _emptyElse) {
						var16 = "// if/else: condition and both branches are empty, nothing to run";
					} else {
						var16 = "if (" + var8 + ") {\r\n" + var16 + "\r\n}\r\nelse {\r\n" + var7 + "\r\n}";
					}
					break;
					case 42:
					var16 = "break;";
					break;
					case 43:
					case 44:
					var16 = var1.opCode;
					break;
					case 45:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "!" + var16;
					}
					break;
					case 46:
					case 47:
		}
		return var16;
	}

	private String genCode_S4(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 48:
					case 49:
					case 50:
					case 51:
					case 52:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = var16 + " " + var1.opCode + " " + var7;
					break;
					case 53:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = var16 + " == " + var7;
					break;
					case 54:
					case 55:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "true";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "true";
					}
					
					var16 = var16 + " " + var1.opCode + " " + var7;
					break;
					case 56:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = "BlackLogicsUtil.getRandom((int)(" + var16 + "), (int)(" + var7 + "))";
					break;
					case 57:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".length()";
					}
					break;
					case 58:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var16 + ".concat(" + var7 + ")";
					break;
					case 59:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7 + ".indexOf(" + var16 + ")";
					break;
		}
		return var16;
	}

	private String genCode_S5(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 60:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7 + ".lastIndexOf(" + var16 + ")";
					break;
					case 61:
					var9 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = var9 + ".substring((int)(" + var16 + "), (int)(" + var7 + "))";
					break;
					case 62:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var16 + ".equals(" + var7 + ")";
					break;
					case 63:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var16 + ".contains(" + var7 + ")";
					break;
					case 64:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7 + ".replace(" + var16 + ", " + var8 + ")";
					break;
					case 65:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var16 + ".replaceFirst(" + var7 + ", " + var8 + ")";
					break;
					case 66:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7 + ".replaceAll(" + var16 + ", " + var8 + ")";
					break;
					case 67:
					label2642: {
						var7 = (String)var10.get(0);
						if (var7.length() > 0) {
							var16 = var7;
							if (!var7.equals("\"\"")) {
								break label2642;
							}
						}
						
						var16 = "\"0\"";
					}
					
					var16 = "Double.parseDouble(" + var16 + ")";
					break;
					case 68:
					var16 = "System.currentTimeMillis()";
					break;
					case 69:
					var16 = (String)var10.get(0);
					var16 = var16 + ".trim()";
					break;
					case 70:
					var16 = (String)var10.get(0);
					var16 = var16 + ".toUpperCase()";
					break;
					case 71:
					var16 = (String)var10.get(0);
					var16 = var16 + ".toLowerCase()";
					break;
		}
		return var16;
	}

	private String genCode_S6(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 72:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "String.valueOf((long)(" + var16 + "))";
					break;
					case 73:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "String.valueOf(" + var16 + ")";
					break;
					case 74:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = "new DecimalFormat(" + var16 + ").format(" + var7 + ")";
					break;
					case 75:
					var7 = (String)var1.parameters.get(0);
					if (var7 != null) {
						var16 = var7;
						if (var7.length() > 0) {
							break;
						}
					}
					
					var16 = "";
					break;
					case 76:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + " = new Gson().fromJson(" + var16 + ", new TypeToken<HashMap<String, Object>>(){}.getType());";
					} else {
						var16 = "";
					}
					break;
					case 77:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "new Gson().toJson(" + var16 + ")";
					}
					break;
					case 78:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + " = new Gson().fromJson(" + var16 + ", new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());";
					} else {
						var16 = "";
					}
					break;

					case 79:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "new Gson().toJson(" + var16 + ")";
					}
					break;
					case 80:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "BlackLogicsUtil.getDip(getApplicationContext(), (int)(" + var16 + "))";
					break;
					case 81:
					var16 = "BlackLogicsUtil.getDisplayWidthPixels(getApplicationContext())";
					break;
					case 82:
					var16 = "BlackLogicsUtil.getDisplayHeightPixels(getApplicationContext())";
					break;
					case 83:
					var16 = "Math.PI";
					break;
		}
		return var16;
	}

	private String genCode_S7(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 84:
					var16 = "Math.E";
					break;
					case 85:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = "Math.pow(" + var7 + ", " + var16 + ")";
					break;
					case 86:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = "Math.min(" + var7 + ", " + var16 + ")";
					break;
					case 87:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var16 = "Math.max(" + var7 + ", " + var16 + ")";
					break;
					case 88:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1";
					}
					
					var16 = "Math.sqrt(" + var16 + ")";
					break;
					case 89:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.abs(" + var16 + ")";
					break;
					case 90:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.round(" + var16 + ")";
					break;
					case 91:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.ceil(" + var16 + ")";
					break;
					case 92:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.floor(" + var16 + ")";
					break;
					case 93:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.sin(" + var16 + ")";
					break;
					case 94:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.cos(" + var16 + ")";
					break;
					case 95:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.tan(" + var16 + ")";
					break;
		}
		return var16;
	}

	private String genCode_S8(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 96:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.asin(" + var16 + ")";
					break;
					case 97:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.acos(" + var16 + ")";
					break;
					case 98:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.atan(" + var16 + ")";
					break;
					case 99:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.exp(" + var16 + ")";
					break;
					case 100:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.log(" + var16 + ")";
					break;
					case 101:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.log10(" + var16 + ")";
					break;
					case 102:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.toRadians(" + var16 + ")";
					break;
					case 103:
					var7 = (String)var10.get(0);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var16 = "Math.toDegrees(" + var16 + ")";
					break;
					case 104:
					var7 = (String)var10.get(0);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					if (var7.length() <= 0) {
						var16 = "";
					} else {
						var16 = var7 + ".setOnClickListener(new View.OnClickListener() {\n@Override\npublic void onClick(View _view) {\n" + var16 + "\n}\n});";
					}
					break;
					case 105:
					if (!this.e.a(this.c).f125a) {
						var16 = "false";
					} else {
						var16 = "_drawer.isDrawerOpen(GravityCompat.START)";
					}
					break;
					case 106:
					if (!this.e.a(this.c).f125a) {
						var16 = "";
					} else {
						var16 = "_drawer.openDrawer(GravityCompat.START);";
					}
					break;
					case 107:
					if (!this.e.a(this.c).f125a) {
						var16 = "";
					} else {
						var16 = "_drawer.closeDrawer(GravityCompat.START);";
					}
					break;
		}
		return var16;
	}

	private String genCode_S9(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 108:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "true";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setEnabled(" + var16 + ");";
					}
					break;
					case 109:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isEnabled()";
					}
					break;
					case 110:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".setText(" + var7 + ");";
					}
					break;
					case 111:
					var8 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var16 = (String)var10.get(2);
					if (var16.length() <= 0) {
						var7 = "0";
					} else {
						Pair[] var19 = fa.a("property_text_style");
						var4 = var19.length;
						var27 = 0;
						
						while(true) {
							var7 = var16;
							if (var27 >= var4) {
								break;
							}
							
							Pair var21 = var19[var27];
							var7 = var16;
							if (var21.second.equals(var16)) {
								var28 = new StringBuilder();
								var28.append(var21.first);
								var28.append("");
								var7 = var28.toString();
							}
							
							++var27;
							var16 = var7;
						}
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setTypeface(Typeface.createFromAsset(getAssets(),\"fonts/" + var9 + ".ttf\"), " + var7 + ");";
					}
					break;
					case 112:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getText().toString()";
					}
					break;
					case 113:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0xFF000000";
					}
					
					if (var8.length() > 0 && var16.length() > 0) {
						var16 = var8 + ".setBackgroundColor(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 114:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var8.length() > 0 && var7.length() > 0) {
						if (var7.equals("NONE")) {
							var16 = "0";
						} else {
							var22 = new StringBuilder();
							var22.append("R.drawable.");
							var16 = var7;
							if (var7.endsWith(".9")) {
								var16 = var7.replace(".9", "");
							}
							
							var22.append(var16);
							var16 = var22.toString();
						}
						
						var16 = var8 + ".setBackgroundResource(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 115:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0xFF000000";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setTextColor(" + var16 + ");";
					}
					break;
					case 116:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.endsWith(".9")) {
						var16 = var7.replace(".9", "");
					}
					
					if (var8.length() > 0 && var16.length() > 0) {
						var16 = var8 + ".setImageResource(R.drawable." + var16.toLowerCase() + ");";
					} else {
						var16 = "";
					}
					break;
					case 117:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0x00000000";
					}
					
					if (var8.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = var8 + ".setColorFilter(" + var16 + ", PorterDuff.Mode.MULTIPLY);";
					}
					break;
					case 118:
					var16 = (String)var10.get(0);
					var16.equals("\"\"");
					var16 = var16 + ".requestFocus();";
					break;

					case 119:
					var16 = (String)var10.get(0);
					var16 = "BlackLogicsUtil.showMessage(getApplicationContext(), " + var16 + ");";
					break;
		}
		return var16;
	}

	private String genCode_S10(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 120:
					var16 = (String)var10.get(0);
					var16 = "((ClipboardManager) getSystemService(getApplicationContext().CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(\"clipboard\", " + var16 + "));";
					break;
					case 121:
					var16 = (String)var10.get(0);
					var16 = "setTitle(" + var16 + ");";
					break;
					case 122:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					if (var8.length() > 0 && !var8.equals("\"\"")) {
						var28 = new StringBuilder();
						var28.append("Intent.");
						var28.append(var8);
						var16 = var28.toString();
					} else {
						var16 = "\"\"";
					}
					
					if (var7.length() <= 0) {
						var16 = "";
					} else {
						var16 = var7 + ".setAction(" + var16 + ");";
					}
					break;
					case 123:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".setData(Uri.parse(" + var7 + "));";
					}
					break;
					case 124:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var7.length() > 0 && var16.length() > 0) {
						var16 = var16 + ".setClass(getApplicationContext(), " + var7 + ".class);";
					} else {
						var16 = "";
					}
					break;
					case 125:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".putExtra(" + var7 + ", " + var8 + ");";
					}
					break;
					case 126:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var28 = new StringBuilder();
						var28.append("Intent.FLAG_ACTIVITY_");
						var28.append(var8);
						var16 = var28.toString();
					}
					
					if (var7.length() > 0 && var16.length() > 0) {
						var16 = var7 + ".setFlags(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 127:
					var16 = (String)var10.get(0);
					var16 = "getIntent().getStringExtra(" + var16 + ")";
					break;
					case 128:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "startActivity(" + var16 + ");";
					}
					break;
					case 129:
					var16 = "finish();";
					break;
					case 130:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + " = getApplicationContext().getSharedPreferences(" + var7 + ", Activity.MODE_PRIVATE);";
					} else {
						var16 = "";
					}
					break;
					case 131:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getString(" + var7 + ", \"\")";
					}
					break;
		}
		return var16;
	}

	private String genCode_S11(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 132:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".edit().putString(" + var7 + ", " + var8 + ").commit();";
					}
					break;
					case 133:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".edit().remove(" + var7 + ").commit();";
					}
					break;
					case 134:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + " = Calendar.getInstance();";
					}
					break;
					case 135:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var9.length() > 0 && var8.length() > 0) {
						var16 = var9 + ".add(Calendar." + var8 + ", (int)(" + var16 + "));";
					} else {
						var16 = "";
					}
					break;
					case 136:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var9.length() > 0 && var8.length() > 0) {
						var16 = var9 + ".set(Calendar." + var8 + ", (int)(" + var16 + "));";
					} else {
						var16 = "";
					}
					break;
					case 137:
					label2553: {
						var8 = (String)var10.get(0);
						var7 = (String)var10.get(1);
						if (var7.length() > 0) {
							var16 = var7;
							if (!var7.equals("\"\"")) {
								break label2553;
							}
						}
						
						var16 = "\"yyyy/MM/dd hh:mm:ss\"";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = "new SimpleDateFormat(" + var16 + ").format(" + var8 + ".getTime())";
					}
					break;
					case 138:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = "(long)(" + var16 + ".getTimeInMillis() - " + var7 + ".getTimeInMillis())";
					} else {
						var16 = "";
					}
					break;
					case 139:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getTimeInMillis()";
					}
					break;
					case 140:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setTimeInMillis((long)(" + var7 + "));";
					} else {
						var16 = "";
					}
					break;
					case 141:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "VISIBLE";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setVisibility(View." + var16 + ");";
					}
					break;
					case 142:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "true";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setClickable(" + var16 + ");";
					}
					break;
					case 143:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setRotation((float)(" + var16 + "));";
					}
					break;
		}
		return var16;
	}

	private String genCode_S12(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 144:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getRotation()";
					}
					break;
					case 145:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setAlpha((float)(" + var16 + "));";
					}
					break;
					case 146:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getAlpha()";
					}
					break;
					case 147:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setTranslationX((float)(" + var16 + "));";
					}
					break;
					case 148:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getTranslationX()";
					}
					break;
					case 149:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setTranslationY((float)(" + var16 + "));";
					}
					break;
					case 150:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getTranslationY()";
					}
					break;
					case 151:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setScaleX((float)(" + var16 + "));";
					}
					break;
					case 152:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getScaleX()";
					}
					break;
					case 153:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setScaleY((float)(" + var16 + "));";
					}
					break;
					case 154:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getScaleY()";
					}
					break;
					case 155:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "BlackLogicsUtil.getLocationX(" + var16 + ")";
					}
					break;
		}
		return var16;
	}

	private String genCode_S13(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 156:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "BlackLogicsUtil.getLocationY(" + var16 + ")";
					}
					break;
					case 157:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "false";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setChecked(" + var16 + ");";
					}
					break;
					case 158:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isChecked()";
					}
					break;

					case 159:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setAdapter(new ArrayAdapter<String>(getBaseContext(), " + "android.R.layout.simple_list_item_1" + ", " + var7 + "));";
					} else {
						var16 = "";
					}
					break;
					case 160:
					var16 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					if (var16.length() > 0 && var9.length() > 0) {
						var8 = hg.b(var16);
												var16 = var16 + ".setAdapter(new " + var8 + "(" + var9 + "));";
					} else {
						var16 = "";
					}
					break;
					case 161:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "((BaseAdapter)" + var16 + ".getAdapter()).notifyDataSetChanged();";
					}
					break;
					case 162:
					var9 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "false";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".setItemChecked((int)(" + var16 + "), " + var7 + ");";
					}
					break;
					case 163:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getCheckedItemPosition()";
					}
					break;
					case 164:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var7 + " = BlackLogicsUtil.getCheckedItemPositionsToArray(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 165:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getCheckedItemCount()";
					}
					break;
					case 166:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					if (var7.length() <= 0) {
					}
					
					var16 = "";
					if (var8.length() > 0) {
						var16 = var7 + ".smoothScrollToPosition((int)(" + var8 + "));";
					}
					break;
					case 167:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setAdapter(new ArrayAdapter<String>(getBaseContext(), android.R.layout.simple_spinner_dropdown_item, " + var7 + "));";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S14(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 168:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "((ArrayAdapter)" + var16 + ".getAdapter()).notifyDataSetChanged();";
					}
					break;
					case 169:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setSelection((int)(" + var16 + "));";
					}
					break;
					case 170:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getSelectedItemPosition()";
					}
					break;
					case 171:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".loadUrl(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 172:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getUrl()";
					}
					break;
					case 173:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "LOAD_DEFAULT";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".getSettings().setCacheMode(WebSettings." + var16 + ");";
					}
					break;
					case 174:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".canGoBack()";
					}
					break;
					case 175:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".canGoForward()";
					}
					break;
					case 176:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".goBack();";
					}
					break;
					case 177:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".goForward();";
					}
					break;
					case 178:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".clearCache(true);";
					}
					break;
					case 179:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".clearHistory();";
					}
					break;
		}
		return var16;
	}

	private String genCode_S15(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 180:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".stopLoading();";
					}
					break;
					case 181:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".zoomIn();";
					}
					break;
					case 182:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".zoomOut();";
					}
					break;
					case 183:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getDate()";
					}
					break;
					case 184:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setDate((long)(" + var7 + "), true, true);";
					} else {
						var16 = "";
					}
					break;
					case 185:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setMinDate((long)(" + var7 + "));";
					} else {
						var16 = "";
					}
					break;
					case 186:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setMaxDate((long)(" + var7 + "));";
					} else {
						var16 = "";
					}
					break;
					case 187:
					var9 = (String)var10.get(0);
					var16 = "";
					var7 = var16;
					if (this.e.s.size() > 0) {
						Iterator var25 = this.e.s.iterator();
						
						while(true) {
							var7 = var16;
							if (!var25.hasNext()) {
								break;
							}
							
							var7 = (String)var25.next();
							StringBuilder var18 = new StringBuilder();
							var18.append(var16);
							var18.append(".addTestDevice(\"");
							var18.append(var7);
							var18.append("\")\n");
							var16 = var18.toString();
						}
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".loadAd(new AdRequest.Builder()" + var7 + ".build());";
					}
					break;
					case 188:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = fc.q[0];
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = "_" + var8 + "_controller.setMapType(GoogleMap." + var16 + ");";
					}
					break;
					case 189:
					var9 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var8 = (String)var10.get(2);
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = "_" + var9 + "_controller.moveCamera(" + var16 + ", " + var7 + ");";
					}
					break;
					case 190:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = "_" + var8 + "_controller.zoomTo(" + var16 + ");";
					}
					break;
					case 191:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "_" + var16 + "_controller.zoomIn();";
					}
					break;
		}
		return var16;
	}

	private String genCode_S16(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 192:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "_" + var16 + "_controller.zoomOut();";
					}
					break;
					case 193:
					var11 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var8 = (String)var10.get(3);
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (var11.length() > 0 && var9.length() > 0) {
						var16 = "_" + var11 + "_controller.addMarker(" + var9 + ", " + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 194:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = (String)var10.get(2);
					var9 = (String)var10.get(3);
					if (var8.length() > 0 && var7.length() > 0) {
						var16 = "_" + var8 + "_controller.setMarkerInfo(" + var7 + ", " + var16 + ", " + var9 + ");";
					} else {
						var16 = "";
					}
					break;
					case 195:
					var9 = (String)var10.get(0);
					var11 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var8 = (String)var10.get(3);
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (var9.length() > 0 && var11.length() > 0) {
						var16 = "_" + var9 + "_controller.setMarkerPosition(" + var11 + ", " + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 196:
					var9 = (String)var10.get(0);
					var11 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = fc.r[0];
					}
					
					var8 = (String)var10.get(3);
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "1";
					}
					
					if (var9.length() > 0 && var11.length() > 0) {
						var16 = "_" + var9 + "_controller.setMarkerColor(" + var11 + ", BitmapDescriptorFactory." + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 197:
					var8 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.endsWith(".9")) {
						var16 = var7.replace(".9", "");
					}
					
					if (var8.length() > 0 && var9.length() > 0 && var16.length() > 0) {
						var16 = "_" + var8 + "_controller.setMarkerIcon(" + var9 + ", R.drawable." + var16.toLowerCase() + ");";
					} else {
						var16 = "";
					}
					break;
					case 198:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "true";
					}
					
					if (var9.length() > 0 && var8.length() > 0) {
						var16 = "_" + var9 + "_controller.setMarkerVisible(" + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;

					case 199:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".vibrate((long)(" + var16 + "));";
					}
					break;
					case 200:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + " = new TimerTask() {\n@Override\npublic void run() {\nrunOnUiThread(new Runnable() {\n@Override\npublic void run() {\n" + var16 + "\n}\n});\n}\n};\n_timer.schedule(" + var9 + ", (int)(" + var7 + "));";
					}
					break;
					case 201:
					var11 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					var8 = var9;
					if (var9.length() <= 0) {
						var8 = "0";
					}
					
					if (var11.length() <= 0) {
						var16 = "";
					} else {
						var16 = var11 + " = new TimerTask() {\n@Override\npublic void run() {\nrunOnUiThread(new Runnable() {\n@Override\npublic void run() {\n" + var16 + "\n}\n});\n}\n};\n_timer.scheduleAtFixedRate(" + var11 + ", (int)(" + var8 + "), (int)(" + var7 + "));";
					}
					break;
					case 202:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".cancel();";
					}
					break;
					case 203:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var9 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					if (var8.length() > 0 && var9.length() > 0) {
						var16 = var8 + ".child(" + var16 + ").updateChildren(" + var9 + ");";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S17(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 204:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".push().updateChildren(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 205:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".push().getKey()";
					}
					break;
					case 206:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".child(" + var16 + ").removeValue();";
					}
					break;
					case 207:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					if (var8.length() > 0 && var7.length() > 0) {
						var22 = new StringBuilder();
						var22.append(var7 + ".addListenerForSingleValueEvent(new ValueEventListener() {");
						var22.append("\n@Override\npublic void onDataChange(DataSnapshot _dataSnapshot) {\n");
						var22.append(var8 + " = new ArrayList<>();");
						var22.append("\ntry {\nGenericTypeIndicator<HashMap<String, Object>> _ind = new GenericTypeIndicator<HashMap<String, Object>>() {};\nfor (DataSnapshot _data : _dataSnapshot.getChildren()) {\nHashMap<String, Object> _map = _data.getValue(_ind);\n");
						var22.append(var8 + ".add(_map);");
						var22.append("\n}\n}\ncatch (Exception _e) {\n_e.printStackTrace();\n}\n");
						var22.append(var16);
						var22.append("\n}\n@Override\npublic void onCancelled(DatabaseError _databaseError) {\n}\n});");
						var16 = var22.toString();
					} else {
						var16 = "";
					}
					break;
					case 208:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var7.length() > 0 && !var16.equals("\"\"") && !var8.equals("\"\"")) {
						var22 = new StringBuilder();
						var22.append("_");
						var22.append(var7);
						var22.append("_create_user_listener");
						var9 = var22.toString();
						var16 = var7 + ".createUserWithEmailAndPassword(" + var16 + ", " + var8 + ").addOnCompleteListener(" + this.c + ".this, " + var9 + ").addOnFailureListener(_" + var7 + "_create_user_failed_listener);";
					} else {
						var16 = "";
					}
					break;
					case 209:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() > 0 && !var7.equals("\"\"") && !var8.equals("\"\"")) {
						var22 = new StringBuilder();
						var22.append("_");
						var22.append(var16);
						var22.append("_sign_in_listener");
						var9 = var22.toString();
						var16 = var16 + ".signInWithEmailAndPassword(" + var7 + ", " + var8 + ").addOnCompleteListener(" + this.c + ".this, " + var9 + ").addOnFailureListener(_" + var16 + "_sign_in_failed_listener);";
					} else {
						var16 = "";
					}
					break;
					case 210:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var24 = new StringBuilder();
						var24.append("_");
						var24.append(var16);
						var24.append("_sign_in_listener");
						var7 = var24.toString();
						var16 = var16 + ".signInAnonymously().addOnCompleteListener(" + this.c + ".this, " + var7 + ").addOnCompleteListener(" + this.c + ".this, _" + var16 + "_anon_sign_in_listener).addOnFailureListener(_" + var16 + "_sign_in_failed_listener);";
					}
					break;
					case 211:
					if (this.e.a(this.c).b) {
						var16 = "(FirebaseAuth.getInstance().getCurrentUser() != null)";
					} else {
						var16 = "false";
					}
					break;
					case 212:
					if (this.e.a(this.c).b) {
						var16 = "FirebaseAuth.getInstance().getCurrentUser().getEmail()";
					} else {
						var16 = "";
					}
					break;
					case 213:
					if (this.e.a(this.c).b) {
						var16 = "FirebaseAuth.getInstance().getCurrentUser().getUid()";
					} else {
						var16 = "";
					}
					break;
					case 214:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var23 = new StringBuilder();
						var23.append("_");
						var23.append(var16);
						var23.append("_reset_password_listener");
						var8 = var23.toString();
						var16 = var16 + ".sendPasswordResetEmail(" + var7 + ").addOnCompleteListener(" + var8 + ").addOnFailureListener(_" + var16 + "_reset_password_failed_listener);";
					} else {
						var16 = "";
					}
					break;
					case 215:
					if (this.e.a(this.c).b) {
						var16 = "FirebaseAuth.getInstance().signOut();";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S18(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 216:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".addChildEventListener(_" + var16 + "_child_listener);";
					}
					break;
					case 217:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".removeEventListener(_" + var16 + "_child_listener);";
					}
					break;
					case 218:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".registerListener(_" + var16 + "_sensor_listener, " + var16 + ".getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR), SensorManager.SENSOR_DELAY_NORMAL);";
					}
					break;
					case 219:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".unregisterListener(_" + var16 + "_sensor_listener);";
					}
					break;
					case 220:
					label2540: {
						var8 = (String)var10.get(0);
						var7 = (String)var10.get(1);
						if (var7.length() > 0) {
							var16 = var7;
							if (!var7.equals("\"\"")) {
								break label2540;
							}
						}
						
						var16 = "\"Title\"";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setTitle(" + var16 + ");";
					}
					break;
					case 221:
					label2535: {
						var8 = (String)var10.get(0);
						var7 = (String)var10.get(1);
						if (var7.length() > 0) {
							var16 = var7;
							if (!var7.equals("\"\"")) {
								break label2535;
							}
						}
						
						var16 = "\"Message\"";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setMessage(" + var16 + ");";
					}
					break;
					case 222:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".create().show();";
					}
					break;
					case 223:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					label2529: {
						if (var8.length() > 0) {
							var7 = var8;
							if (!var8.equals("\"\"")) {
								break label2529;
							}
						}
						
						var7 = "\"OK\"";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else if (var16 == null || var16.trim().length() == 0) {
						// body khaali hai: empty onClick ki jagah null listener
						var16 = var9 + ".setPositiveButton(" + var7 + ", null);";
					} else {
						var16 = var9 + ".setPositiveButton(" + var7 + ", new DialogInterface.OnClickListener() {\n@Override\npublic void onClick(DialogInterface _dialog, int _which) {\n" + var16 + "\n}\n});";
					}
					break;
					case 224:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					label2523: {
						if (var8.length() > 0) {
							var7 = var8;
							if (!var8.equals("\"\"")) {
								break label2523;
							}
						}
						
						var7 = "\"Cancel\"";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else if (var16 == null || var16.trim().length() == 0) {
						// body khaali hai: empty onClick ki jagah null listener
						var16 = var9 + ".setNegativeButton(" + var7 + ", null);";
					} else {
						var16 = var9 + ".setNegativeButton(" + var7 + ", new DialogInterface.OnClickListener() {\n@Override\npublic void onClick(DialogInterface _dialog, int _which) {\n" + var16 + "\n}\n});";
					}
					break;
					case 225:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "";
					if (var1.subStack1 >= 0) {
						var16 = this.a(String.valueOf(var1.subStack1), "");
					}
					
					label2517: {
						if (var8.length() > 0) {
							var7 = var8;
							if (!var8.equals("\"\"")) {
								break label2517;
							}
						}
						
						var7 = "\"Neutral\"";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else if (var16 == null || var16.trim().length() == 0) {
						// body khaali hai: empty onClick ki jagah null listener
						var16 = var9 + ".setNeutralButton(" + var7 + ", null);";
					} else {
						var16 = var9 + ".setNeutralButton(" + var7 + ", new DialogInterface.OnClickListener() {\n@Override\npublic void onClick(DialogInterface _dialog, int _which) {\n" + var16 + "\n}\n});";
					}
					break;
					case 226:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + " = MediaPlayer.create(getApplicationContext(), R.raw." + var7.toLowerCase() + ");";
					} else {
						var16 = "";
					}
					break;
					case 227:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".start();";
					}
					break;
		}
		return var16;
	}

	private String genCode_S19(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 228:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".pause();";
					}
					break;
					case 229:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".seekTo((int)(" + var16 + "));";
					}
					break;
					case 230:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getCurrentPosition()";
					}
					break;
					case 231:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getDuration()";
					}
					break;
					case 232:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".reset();";
					}
					break;
					case 233:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".release();";
					}
					break;
					case 234:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isPlaying()";
					}
					break;
					case 235:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "false";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setLooping(" + var16 + ");";
					}
					break;
					case 236:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isLooping()";
					}
					break;
					case 237:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + " = new SoundPool((int)(" + var16 + "), AudioManager.STREAM_MUSIC, 0);";
					}
					break;
					case 238:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var7.length() > 0 && var16.length() > 0) {
						var16 = var16 + ".load(getApplicationContext(), R.raw." + var7 + ", 1)";
					} else {
						var16 = "";
					}
					break;

					case 239:
					var8 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var9.length() > 0 && var8.length() > 0) {
						var16 = var8 + ".play((int)(" + var9 + "), 1.0f, 1.0f, 1, (int)(" + var16 + "), 1.0f)";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S20(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 240:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var7.length() > 0 && var16.length() > 0) {
						var16 = var16 + ".stop((int)(" + var7 + "));";
					} else {
						var16 = "";
					}
					break;
					case 241:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.endsWith(".9")) {
						var16 = var7.replace(".9", "");
					}
					
					if (var8.length() > 0 && var16.length() > 0) {
						var16 = var8 + ".setThumbResource(R.drawable." + var16.toLowerCase() + ");";
					} else {
						var16 = "";
					}
					break;
					case 242:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.endsWith(".9")) {
						var16 = var7.replace(".9", "");
					}
					
					if (var8.length() > 0 && var16.length() > 0) {
						var16 = var8 + ".setTrackResource(R.drawable." + var16.toLowerCase() + ");";
					} else {
						var16 = "";
					}
					break;
					case 243:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setProgress((int)" + var16 + ");";
					}
					break;
					case 244:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getProgress()";
					}
					break;
					case 245:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setMax((int)" + var16 + ");";
					}
					break;
					case 246:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getMax()";
					}
					break;
					case 247:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setTarget(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 248:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setPropertyName(\"" + var7 + "\");";
					} else {
						var16 = "";
					}
					break;
					case 249:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setFloatValues((float)(" + var16 + "));";
					}
					break;
					case 250:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (var9.length() <= 0) {
						var16 = "";
					} else {
						var16 = var9 + ".setFloatValues((float)(" + var7 + "), (float)(" + var16 + "));";
					}
					break;
					case 251:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setDuration((int)(" + var16 + "));";
					}
					break;
		}
		return var16;
	}

	private String genCode_S21(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 252:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setRepeatMode(ValueAnimator." + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 253:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setRepeatCount((int)(" + var16 + "));";
					}
					break;
					case 254:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = "new LinearInterpolator()";
					if (var8.equals("Accelerate")) {
						var16 = "new AccelerateInterpolator()";
					}
					
					if (var8.equals("Decelerate")) {
						var16 = "new DecelerateInterpolator()";
					}
					
					if (var8.equals("AccelerateDeccelerate")) {
						var16 = "new AccelerateDecelerateInterpolator()";
					}
					
					if (var8.equals("Bounce")) {
						var16 = "new BounceInterpolator()";
					}
					
					if (var7.length() <= 0) {
						var16 = "";
					} else {
						var16 = var7 + ".setInterpolator(" + var16 + ");";
					}
					break;
					case 255:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".start();";
					}
					break;
					case 256:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".cancel();";
					}
					break;
					case 257:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isRunning()";
					}
					break;
					case 258:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + " = new InterstitialAd(getApplicationContext());\n" + var16 + ".setAdListener(_" + var16 + "_ad_listener);";
					}
					break;
					case 259:
					var8 = (String)var10.get(0);
					var16 = "";
					var7 = var16;
					if (this.e.s.size() > 0) {
						Iterator var20 = this.e.s.iterator();
						
						while(true) {
							var7 = var16;
							if (!var20.hasNext()) {
								break;
							}
							
							var17 = (String)var20.next();
							var24 = new StringBuilder();
							var24.append(var16);
							var24.append(".addTestDevice(\"");
							var24.append(var17);
							var24.append("\")\n");
							var16 = var24.toString();
						}
					}
					
					var16 = this.e.r;
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setAdUnitId(\"" + var16 + "\");\n" + var8 + ".loadAd(new AdRequest.Builder()" + var7 + ".build());";
					}
					break;
					case 260:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".show();";
					}
					break;
					case 261:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() > 0 && !var7.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = var16 + ".child(" + var8 + ").putFile(Uri.fromFile(new File(" + var7 + "))).addOnSuccessListener(_" + var16 + "_upload_success_listener).addOnFailureListener(_" + var16 + "_failure_listener).addOnFailureListener(_" + var16 + "_upload_failed_listener).addOnProgressListener(_" + var16 + "_upload_progress_listener);";
					} else {
						var16 = "";
					}
					break;
					case 262:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var7.length() > 0 && !var16.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "_firebase_storage.getReferenceFromUrl(" + var16 + ").getFile(new File(" + var8 + ")).addOnSuccessListener(_" + var7 + "_download_success_listener).addOnFailureListener(_" + var7 + "_failure_listener).addOnFailureListener(_" + var7 + "_download_failed_listener).addOnProgressListener(_" + var7 + "_download_progress_listener);";
					} else {
						var16 = "";
					}
					break;
					case 263:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var16 = "_firebase_storage.getReferenceFromUrl(" + var7 + ").delete().addOnSuccessListener(_" + var16 + "_delete_success_listener).addOnFailureListener(_" + var16 + "_failure_listener).addOnFailureListener(_" + var16 + "_delete_failed_listener);";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S22(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 264:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.readFile(" + var16 + ")";
					}
					break;
					case 265:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var7.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.writeFile(" + var7 + ", " + var16 + ");";
					}
					break;
					case 266:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && !var7.equals("\"\"")) {
						var16 = "FileUtil.copyFile(" + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 267:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && !var7.equals("\"\"")) {
						var16 = "FileUtil.moveFile(" + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 268:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.deleteFile(" + var16 + ");";
					}
					break;
					case 269:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.isExistFile(" + var16 + ")";
					}
					break;
					case 270:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.makeDir(" + var16 + ");";
					}
					break;
					case 271:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && var7.length() > 0) {
						var16 = "FileUtil.listDir(" + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 272:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.isDirectory(" + var16 + ")";
					}
					break;
					case 273:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.isFile(" + var16 + ")";
					}
					break;
					case 274:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.getFileLength(" + var16 + ")";
					}
					break;
					case 275:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && var7.length() > 0) {
						var16 = var16 + ".startsWith(" + var7 + ")";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S23(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 276:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && var7.length() > 0) {
						var16 = var16 + ".endsWith(" + var7 + ")";
					} else {
						var16 = "";
					}
					break;
					case 277:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "Uri.parse(" + var16 + ").getLastPathSegment()";
					}
					break;
					case 278:
					var16 = "FileUtil.getExternalStorageDir()";
					break;

					case 279:
					var16 = "FileUtil.getPackageDataDir(getApplicationContext())";
					break;
					case 280:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "FileUtil.getPublicDir(Environment." + var16 + ")";
					}
					break;
					case 281:
					var8 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1024";
					}
					
					if (!var8.equals("\"\"") && !var9.equals("\"\"")) {
						var16 = "FileUtil.resizeBitmapFileRetainRatio(" + var8 + ", " + var9 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 282:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1024";
					}
					
					if (!var9.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "FileUtil.resizeBitmapFileToSquare(" + var9 + ", " + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 283:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (!var16.equals("\"\"") && !var7.equals("\"\"")) {
						var16 = "FileUtil.resizeBitmapFileToCircle(" + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 284:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (!var9.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "FileUtil.resizeBitmapFileWithRoundedBorder(" + var9 + ", " + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 285:
					var9 = (String)var10.get(0);
					var11 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var8 = (String)var10.get(3);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1024";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "1024";
					}
					
					if (!var9.equals("\"\"") && !var11.equals("\"\"")) {
						var16 = "FileUtil.cropBitmapFileFromCenter(" + var9 + ", " + var11 + ", " + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 286:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (!var9.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "FileUtil.rotateBitmapFile(" + var9 + ", " + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 287:
					var11 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var8 = (String)var10.get(3);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "1";
					}
					
					if (!var11.equals("\"\"") && !var9.equals("\"\"")) {
						var16 = "FileUtil.scaleBitmapFile(" + var11 + ", " + var9 + ", " + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S24(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 288:
					var11 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var8 = (String)var10.get(3);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "0";
					}
					
					if (!var11.equals("\"\"") && !var9.equals("\"\"")) {
						var16 = "FileUtil.skewBitmapFile(" + var11 + ", " + var9 + ", " + var16 + ", " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 289:
					var8 = (String)var10.get(0);
					var9 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0x00000000";
					}
					
					if (!var8.equals("\"\"") && !var9.equals("\"\"")) {
						var16 = "FileUtil.setBitmapFileColorFilter(" + var8 + ", " + var9 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 290:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (!var9.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "FileUtil.setBitmapFileBrightness(" + var9 + ", " + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 291:
					var9 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var7 = (String)var10.get(2);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "0";
					}
					
					if (!var9.equals("\"\"") && !var8.equals("\"\"")) {
						var16 = "FileUtil.setBitmapFileContrast(" + var9 + ", " + var8 + ", " + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 292:
					var16 = (String)var10.get(0);
					if (var16.equals("\"\"")) {
						var16 = "";
					} else {
						var16 = "FileUtil.getJpegRotate(" + var16 + ")";
					}
					break;
					case 293:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "startActivityForResult(" + var16 + ", REQ_CD_" + var16.toUpperCase() + ");";
					}
					break;
					case 294:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "startActivityForResult(" + var16 + ", REQ_CD_" + var16.toUpperCase() + ");";
					}
					break;
					case 295:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var16 = var16 + ".setImageBitmap(FileUtil.decodeSampleBitmapFromPath(" + var7 + ", 1024, 1024));";
					} else {
						var16 = "";
					}
					break;
					case 296:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var16 = "Glide.with(getApplicationContext()).load(Uri.parse(" + var7 + ")).into(" + var16 + ");";
					} else {
						var16 = "";
					}
					break;
					case 297:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var16 = var16 + ".setHint(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 298:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && !var7.equals("\"\"")) {
						var16 = var16 + ".setHintTextColor(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 299:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() > 0 && var7.length() > 0 && var8.length() > 0) {
						var16 = var16 + ".setParams(" + var7 + ", RequestNetworkController." + var8 + ");";
					} else {
						var16 = "";
					}
					break;
		}
		return var16;
	}

	private String genCode_S25(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 300:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".setHeaders(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 301:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					var9 = (String)var10.get(3);
					if (var7.length() > 0 && var16.length() > 0 && !var8.equals("\"\"") && var9.length() > 0) {
						var16 = var7 + ".startRequestNetwork(RequestNetworkController." + var16 + ", " + var8 + ", " + var9 + ", _" + var7 + "_request_listener);";
					} else {
						var16 = "";
					}
					break;
					case 302:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "false";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setIndeterminate(" + var16 + ");";
					}
					break;
					case 303:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setPitch((float)" + var16 + ");";
					}
					break;
					case 304:
					var8 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = "1";
					}
					
					if (var8.length() <= 0) {
						var16 = "";
					} else {
						var16 = var8 + ".setSpeechRate((float)" + var16 + ");";
					}
					break;
					case 305:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".speak(" + var7 + ", TextToSpeech.QUEUE_ADD, null);";
					} else {
						var16 = "";
					}
					break;
					case 306:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isSpeaking()";
					}
					break;
					case 307:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".stop();";
					}
					break;
					case 308:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".shutdown();";
					}
					break;
					case 309:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = "Intent _intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);\n_intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());\n_intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);\n_intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());\n" + var16 + ".startListening(_intent);";
					}
					break;
					case 310:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".stopListening();";
					}
					break;
					case 311:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".cancel();\n" + var16 + ".destroy();";
					}
					break;
		}
		return var16;
	}

	private String genCode_S26(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 312:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".readyConnection(_" + var16 + "_bluetooth_connection_listener, " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 313:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var16.length() > 0 && var7.length() > 0 && var8.length() > 0) {
						var16 = var16 + ".readyConnection(_" + var16 + "_bluetooth_connection_listener, " + var7 + ", " + var8 + ");";
					} else {
						var16 = "";
					}
					break;
					case 314:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var7.length() > 0 && var16.length() > 0 && var8.length() > 0) {
						var16 = var7 + ".startConnection(_" + var7 + "_bluetooth_connection_listener, " + var16 + ", " + var8 + ");";
					} else {
						var16 = "";
					}
					break;
					case 315:
					var7 = (String)var10.get(0);
					var8 = (String)var10.get(1);
					var16 = (String)var10.get(2);
					var9 = (String)var10.get(3);
					if (var7.length() > 0 && var8.length() > 0 && var16.length() > 0 && var9.length() > 0) {
						var16 = var7 + ".startConnection(_" + var7 + "_bluetooth_connection_listener, " + var8 + ", " + var16 + ", " + var9 + ");";
					} else {
						var16 = "";
					}
					break;
					case 316:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".stopConnection(_" + var16 + "_bluetooth_connection_listener, " + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 317:
					var7 = (String)var10.get(0);
					var16 = (String)var10.get(1);
					var8 = (String)var10.get(2);
					if (var7.length() > 0 && var16.length() > 0 && var8.length() > 0) {
						var16 = var7 + ".sendData(_" + var7 + "_bluetooth_connection_listener, " + var16 + ", " + var8 + ");";
					} else {
						var16 = "";
					}
					break;
					case 318:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isBluetoothEnabled()";
					}
					break;

					case 319:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".isBluetoothActivated()";
					}
					break;
					case 320:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".activateBluetooth();";
					}
					break;
					case 321:
					var16 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					if (var16.length() > 0 && var7.length() > 0) {
						var16 = var16 + ".getPairedDevices(" + var7 + ");";
					} else {
						var16 = "";
					}
					break;
					case 322:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".getRandomUUID()";
					}
					break;
					case 323:
					var11 = (String)var10.get(0);
					var7 = (String)var10.get(1);
					var16 = var7;
					if (var7.length() <= 0) {
						var16 = fc.p[0];
					}
					
					var8 = (String)var10.get(2);
					var7 = var8;
					if (var8.length() <= 0) {
						var7 = "1000";
					}
					
					var9 = (String)var10.get(3);
					var8 = var9;
					if (var9.length() <= 0) {
						var8 = "0";
					}
					
					if (var11.length() <= 0) {
						var16 = "";
					} else if (this.e.k) {
						var9 = this.c;
						var16 = "if (ContextCompat.checkSelfPermission(" + var9 + ".this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {\n" + var11 + ".requestLocationUpdates(LocationManager." + var16 + ", " + var7 + ", " + var8 + ", _" + var11 + "_location_listener);\n}";
					} else {
						var16 = "if (Build.VERSION.SDK_INT >= 23) {if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {\n" + var11 + ".requestLocationUpdates(LocationManager." + var16 + ", " + var7 + ", " + var8 + ", _" + var11 + "_location_listener);\n}\n}\nelse {\n" + var11 + ".requestLocationUpdates(LocationManager." + var16 + ", " + var7 + ", " + var8 + ", _" + var11 + "_location_listener);\n}";
					}
					break;
		}
		return var16;
	}

	private String genCode_S27(BlockBean var1, ArrayList var10, short var13, String opcode) {
		String var16 = opcode;
		String var7;
		String var8;
		String var9;
		String var11;
		String var17;
		StringBuilder var22;
		StringBuilder var23;
		StringBuilder var24;
		int var27;
		StringBuilder var28;
		int var4;

		switch(var13) {
					case 324:
					var16 = (String)var10.get(0);
					if (var16.length() <= 0) {
						var16 = "";
					} else {
						var16 = var16 + ".removeUpdates(_" + var16 + "_location_listener);";
					}
					break;
					case 325:
					var16 = (String)var10.get(0);
					var16 = "new StringBuilder(" + var16 + ").reverse().toString()";
					break;
					case 326:
					var16 = (String)var10.get(0);
					if (var16 == null || var16.length() <= 0) {
						var16 = "null";
					}
					var16 = "return " + var16 + "();";
					break;
					
					case 327:
					var16 = (String)var10.get(0);
					if (var16 == null || var16.length() <= 0) {
						var16 = "\"\"";
					}
					var16 = "return " + var16 + ";";
					break;
					
					case 328:
					var16 = (String)var10.get(0);
					if (var16 == null || var16.length() <= 0) {
						var16 = "0";
					}
					var16 = "return (int)(" + var16 + ");";
					break;
					default:
					if (customBlockSpecs.containsKey(var16)) {
						try {
							String formatSpec = customBlockSpecs.get(var16);
							ArrayList<String> processedParams = new ArrayList<String>();
							boolean resKey = formatSpec != null && formatSpec.contains("R.string.");
							for (int i = 0; i < var10.size(); i++) {
								String p = String.valueOf(var10.get(i));
								if (resKey && p != null) {
									p = p.trim();
									if (p.length() >= 2 && p.charAt(0) == '"' && p.charAt(p.length() - 1) == '"') {
										p = p.substring(1, p.length() - 1);
									}
								}
								processedParams.add(p);
							}
							if (var1.subStack1 >= 0) {
								processedParams.add(this.a(String.valueOf(var1.subStack1), ""));
							} else {
								processedParams.add("");
							}
							if (var1.subStack2 >= 0) {
								processedParams.add(this.a(String.valueOf(var1.subStack2), ""));
							} else {
								processedParams.add("");
							}
							var16 = fillTemplate(formatSpec, processedParams);
							// a template with more slots than the block has would leave "%s"
							// in the generated java — log it and blank it out
							if (var16 != null && var16.indexOf("%s") >= 0) {
								Log.w("hb", "unfilled %s slot in block " + formatSpec);
								var16 = var16.replace("%s", "");
							}
						} catch (Exception e) {
							var16 = "// Error generating custom block: " + var16;
							Log.e("hb", "Error formatting block: " + var16, e);
						}
					} else {
						var16 = "// Unknown block: " + var16;
					}
					break;

		}
		return var16;
	}



	private String a(String var1) {
		StringBuilder var5 = new StringBuilder(4096);
		CharBuffer var7 = CharBuffer.wrap(var1);
		
		for(int var3 = 0; var3 < var7.length(); ++var3) {
			char var2 = var7.get(var3);
			if (var2 == '"') {
				var5.append("\\\"");
			} else if (var2 == '\\') {
				if (var3 < var7.length() - 1) {
					int var4 = var3 + 1;
					var2 = var7.get(var4);
					if (var2 != 'n' && var2 != 't') {
						var5.append("\\\\");
					} else {
						StringBuilder var6 = new StringBuilder();
						var6.append("\\");
						var6.append(var2);
						var5.append(var6.toString());
						var3 = var4;
					}
				} else {
					var5.append("\\\\");
				}
			} else if (var2 == '\n') {
				var5.append("\\n");
			} else {
				var5.append(var2);
			}
		}
		
		return var5.toString();
	}
	
	private String a(String var1, int var2, String var3) {
		if (var1.length() > 0 && var1.charAt(0) == '@') {
			var3 = this.a(var1.substring(1), var3);
			var1 = var3;
			if (var2 == 2) {
				var1 = var3;
				if (var3.length() <= 0) {
					var1 = "\"\"";
				}
			}
			
			return var1;
		} else {
			StringBuilder var6;
			if (var2 == 2) {
				var6 = new StringBuilder();
				var6.append("\"");
				var6.append(this.a(var1));
				var6.append("\"");
				return var6.toString();
			} else {
				if (var2 == 1) {
					try {
						Integer.parseInt(var1);
						return var1;
					} catch (NumberFormatException var5) {
						try {
							Double.parseDouble(var1);
							var6 = new StringBuilder();
							var6.append(var1);
							var6.append("d");
							var3 = var6.toString();
							return var3;
						} catch (NumberFormatException var4) {
						}
					}
				}
				
				return var1;
			}
		}
	}
	
	private String a(String var1, String var2) {
		if (!this.g.containsKey(var1)) {
			return "";
		} else {
			BlockBean var3 = (BlockBean)this.g.get(var1);
			return this.a(var3, var2);
		}
	}
	
	private boolean b(String var1, String var2) {
		String[] var8 = this.a;
		int var4 = var8.length;
		boolean var7 = false;
		int var3 = 0;
		
		boolean var11;
		while(true) {
			if (var3 >= var4) {
				var11 = false;
				break;
			}
			
			String var9 = var8[var3];
			if (var9.equals(var2)) {
				var11 = true;
				break;
			}
			
			++var3;
		}
		
		String[] var10 = this.b;
		int var5 = var10.length;
		var4 = 0;
		
		boolean var12;
		while(true) {
			if (var4 >= var5) {
				var12 = false;
				break;
			}
			
			String var13 = var10[var4];
			if (var13.equals(var1)) {
				var12 = true;
				break;
			}
			
			++var4;
		}
		
		boolean var6 = var7;
		if (var11) {
			var6 = var7;
			if (var12) {
				var6 = true;
			}
		}
		
		return var6;
	}
	private void loadCustomBlockSpecs() {
		// Built-in RecyclerView / extra widget codegen (opcode → Java format, %s = params)
		registerBuiltInBlockSpecs();
		try {
			BufferedReader reader = new BufferedReader(new FileReader(BLOCK_PATH));
			StringBuilder builder = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				builder.append(line);
			}
			reader.close();
			
			JSONArray blocks = new JSONArray(builder.toString());
			for (int i = 0; i < blocks.length(); i++) {
				JSONObject obj = blocks.getJSONObject(i);
				String code = obj.getString("code").trim();
				// Prefer explicit opcode field if present
				String opcode = obj.optString("opcode", "").trim();
				if (opcode.isEmpty()) {
					opcode = obj.optString("name", "").trim();
				}
				if (opcode.isEmpty()) {
					opcode = code; // legacy: code used as key
				}
				if (!customBlockSpecs.containsKey(opcode)) {
					customBlockSpecs.put(opcode, code);
				}
				// Also map raw code string for older drops
				if (!customBlockSpecs.containsKey(code)) {
					customBlockSpecs.put(code, code);
				}
			}
			
			Log.d("hb", "Loaded " + customBlockSpecs.size() + " custom/built-in blocks");
			
		} catch (Exception e) {
			Log.e("hb", "Failed to load custom blocks", e);
		}
	}
	
	/** BlackLogics built-in blocks — Command blocks (Java + XML) + BlocksHandler blocks. */
	private void registerBuiltInBlockSpecs() {

		putSpec("CommandBlockJava",
				"/*@BLCMD\n" +
				"type=java\n" +
				"cmd=%5$s\n" +
				"ref=%1$s\n" +
				"dist=%2$s\n" +
				"front=%3$s\n" +
				"back=%4$s\n" +
				"---\n" +
				"%6$s\n" +
				"@BLCMD*/");
		putSpec("CommandBlockXML",
				"/*@BLCMD\n" +
				"type=xml\n" +
				"cmd=%5$s\n" +
				"ref=%1$s\n" +
				"dist=%2$s\n" +
				"front=%3$s\n" +
				"back=%4$s\n" +
				"---\n" +
				"%6$s\n" +
				"@BLCMD*/");

		// ---- BlocksHandler blocks (code templates) ----
		putSpec("setRecyclerViewLayoutParams", "RecyclerView.LayoutParams _lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.%s, ViewGroup.LayoutParams.%s);\n_view.setLayoutParams(_lp);");
		putSpec("refreshingList", "%s.invalidateViews();");
		putSpec("ListViewAddHeader", "%s.addHeaderView(%s,%s,%s);");
		putSpec("ListViewAddFooter", "%s.addFooterView(%s,%s,%s);");
		putSpec("listViewRemoveHeader", "%s.removeHeaderView(%s);");
		putSpec("listViewRemoveFooter", "%s.removeFooterView(%s);");
		putSpec("progressdialogCreate", "%s = new ProgressDialog(%s.this);");
		putSpec("listViewSetSelection", "%s.setSelection((int)%s);");
		putSpec("EditTextdiableSuggestion", "%s.setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);");
		putSpec("EditTextLines", "%s.setLines(%s);");
		putSpec("EditTextSingleLine", "%s.setSingleLine(%2$s);");
		putSpec("EditTextShowError", "((EditText)%s).setError(%s);");
		putSpec("EditTextSelectAll", "((EditText)%s).selectAll();");
		putSpec("EditTextSetSelection", "((EditText)%s).setSelection((int)%s, (int)%s);");
		putSpec("EditTextSetMaxLines", "((EditText)%s).setMaxLines((int)%s);");
		putSpec("EdittextGetselectionStart", "%s.getSelectionStart()");
		putSpec("EdittextGetselectionEnd", "%s.getSelectionEnd()");
		putSpec("performClick", "%s.performClick();");
		putSpec("AsyncTaskExecute", "new %s().execute(%s);");
		putSpec("AsyncTaskPublishProgress", "publishProgress((int)%s);");
		putSpec("progressdialogSetCanceledOutside", "%s.setCanceledOnTouchOutside(%s);");
		putSpec("datePickerDialogShow", "DialogFragment datePicker = new DatePickerFragment();\r\ndatePicker.show(getSupportFragmentManager(), \"datePicker\");");
		putSpec("timePickerDialogShow", "%s.show();");
		putSpec("imageCrop", "BlackLogicsUtil.CropImage(this, %s, (int) %s);");
		putSpec("isConnected", "BlackLogicsUtil.isConnected(getApplicationContext())");
		putSpec("customImport", "import %s;");
		putSpec("customImport2", "import %s;");
		putSpec("customToast", "BlackLogicsUtil.CustomToast(getApplicationContext(), %s, %s, %s, %s, %s, BlackLogicsUtil.%s);");
		putSpec("customToastWithIcon", "BlackLogicsUtil.CustomToastWithIcon(getApplicationContext(), %s, %s, %s, %s, %s, BlackLogicsUtil.%s, R.drawable.%s);");
		putSpec("LightStatusBar", "getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);\r\ngetWindow().setStatusBarColor(0xFFFFFFFF);");
		putSpec("hideKeyboard", "BlackLogicsUtil.hideKeyboard(getApplicationContext());");
		putSpec("showKeyboard", "BlackLogicsUtil.showKeyboard(getApplicationContext());");
		putSpec("progressdialogSetTitle", "%s.setTitle(%s);");
		putSpec("progressdialogSetMessage", "%s.setMessage(%s);");
		putSpec("progressdialogSetMax", "%s.setMax((int)%s);");
		putSpec("progressdialogSetProgress", "%s.setProgress((int)%s);");
		putSpec("progressdialogSetCancelable", "%s.setCancelable(%s);");
		putSpec("progressdialogSetCanceled", "%s.setCanceledOnTouchOutside(%s);");
		putSpec("progressdialogSetStyle", "%s.setProgressStyle(ProgressDialog.%s);");
		putSpec("progressdialogDismiss", "%s.dismiss();");
		putSpec("progressdialogShow", "%s.show();");
		putSpec("startService", "startService(new Intent(getApplicationContext(), %s.class));");
		putSpec("stopService", "stopService(new Intent(getApplicationContext(), %s.class));");
		putSpec("sendBroadcast", "sendBroadcast(%s);");
		putSpec("startActivityWithChooser", "startActivity(Intent.createChooser(%s, %s));");
		putSpec("finishAffinity", "finishAffinity();");
		putSpec("ternaryString", "%s ? %s : %s");
		putSpec("ternaryNumber", "%s ? (int)%s : (int)%s");
		putSpec("forLoopIncrease", "for (%s = %s; %s; %s++) {\r\n%s\r\n}");
		putSpec("notifyDataSetChanged", "notifyDataSetChanged();");
		putSpec("getLastVisiblePosition", "%s.getLastVisiblePosition()");
		putSpec("listscrollparam", "ListView.%s");
		putSpec("menuInflater", "getMenuInflater().inflate(R.menu.%s, menu);");
		putSpec("menuAddItem", "menu.add(0, %s, 0, %s);");
		putSpec("menuAddMenuItem", "MenuItem %1$s = menu.add(Menu.NONE, %2$s, Menu.NONE, %3$s);\r\n%1$s.setIcon(R.drawable.%4$s);\r\n%s.setShowAsAction(MenuItem.%5$s);");
		putSpec("menuAddSubmenu", "SubMenu %s = menu.addSubMenu(%s);\r\n%s");
		putSpec("submenuAddItem", "%s.add(0, %s, 0, %s);");
		putSpec("getAssetFile", "java.io.InputStream %s = getAssets().open(%s);");
		putSpec("renameFile", "{\njava.io.File dYx4Y = new java.io.File(%1$s);\njava.io.File e5Cyk = new java.io.File(%2$s);\ndYx4Y.renameTo(e5Cyk);\n}");
		putSpec("copyAssetFile", "BlackLogicsUtil.copyFromInputStream(%s)");
		putSpec("sortListmap", "BlackLogicsUtil.sortListMap(%s, %s, %s, %s);");
		putSpec("deleteMapFromListmap", "%2$s.remove(%1$s);");
		putSpec("html", "Html.fromHtml(%s)");
		putSpec("reverse", "new StringBuilder(%s).reverse().toString()");
		putSpec("toHashCode", "%s.hashCode()");
		putSpec("stringMatches", "%s.matches(%s)");
		putSpec("stringSplitToList", "%3$s = new ArrayList<String>(Arrays.asList(%1$s.split(%2$s)));");
		putSpec("mapContainValue", "%s.containsValue(%s)");
		putSpec("getHeight", "%s.getHeight()");
		putSpec("getWidth", "%s.getWidth()");
		putSpec("removeView", "%s.removeView(%s);");
		putSpec("removeViews", "%s.removeAllViews();");
		putSpec("addView", "%s.addView(%s);");
		putSpec("addViews", "%s.addView(%s, %s);");
		putSpec("setGravity", "%s.setGravity(Gravity.%s | Gravity.%s);");
		putSpec("setImageIdentifier", "%s.setImageResource(getResources().getIdentifier(%s, \"drawable\", getPackageName()));");
		putSpec("setImageCustomRes", "%s.setImageResource(R.drawable.%s);");
		putSpec("getRating", "%s.getRating()");
		putSpec("setRating", "%s.setRating((float)%s);");
		putSpec("setNumStars", "%s.setNumStars((int)%s);");
		putSpec("setStepSize", "%s.setStepSize((float)%s);");
		putSpec("timepickerSetIs24Hour", "%s.setIs24HourView(%s);");
		putSpec("timepickerSetCurrentHour", "%s.setCurrentHour((int)%s);");
		putSpec("timepickerSetCurrentMinute", "%s.setCurrentMinute((int)%s);");
		putSpec("timepickerSetHour", "%s.setHour((int)%s);");
		putSpec("timepickerSetMinute", "%s.setMinute((int)%s);");
		putSpec("autoComSetData", "%s.setAdapter(new ArrayAdapter<String>(getBaseContext(), android.R.layout.simple_list_item_1, %s));");
		putSpec("setThreshold", "%s.setThreshold(%s);");
		putSpec("setTokenizer", "%s.setTokenizer(new MultiAutoCompleteTextView.CommaTokenizer());");
		putSpec("multiAutoComSetData", "%s.setAdapter(new ArrayAdapter<String>(getBaseContext(), android.R.layout.simple_list_item_1, %s));");
		putSpec("listSetSelector", "%s.setSelector(%s);");
		putSpec("gridSetCustomViewData", "");
		putSpec("gridSetNumColumns", "%s.setNumColumns((int)%s);");
		putSpec("gridSetColumnWidth", "%s.setColumnWidth((int)%s);");
		putSpec("gridSetVerticalSpacing", "%s.setVerticalSpacing((int)%s);");
		putSpec("gridSetHorizontalSpacing", "%s.setHorizontalSpacing((int)%s);");
		putSpec("gridSetStretchMode", "%s.setStretchMode(GridView.%s);");
		putSpec("videoviewSetVideoUri", "%s.setVideoURI(Uri.parse(%s));");
		putSpec("videoviewStart", "%s.start();");
		putSpec("videoviewPause", "%s.pause();");
		putSpec("videoviewStop", "%s.stopPlayback();");
		putSpec("videoviewIsPlaying", "%s.isPlaying()");
		putSpec("videoviewCanPause", "%s.canPause()");
		putSpec("videoviewCanSeekForward", "%s.canSeekForward()");
		putSpec("videoviewCanSeekBackward", "%s.canSeekBackward()");
		putSpec("videoviewGetDuration", "%s.getDuration()");
		putSpec("videoviewGetCurrentPosition", "%s.getCurrentPosition()");
		putSpec("listSetTranscriptMode", "%s.setTranscriptMode(ListView.%s);");
		putSpec("listSetStackFromBottom", "%s.setStackFromBottom(%s);");
		putSpec("setElevation", "%s.setElevation((float)%s);");
		putSpec("setTextSize", "%s.setTextSize((int)%s);");
		putSpec("setColorFilterView", "%s.getBackground().setColorFilter(%s, PorterDuff.Mode.%s);");
		putSpec("setCornerRadiusView", "%s.setBackground(new GradientDrawable() { public GradientDrawable getIns(int a, int b) { this.setCornerRadius(a); this.setColor(b); return this; } }.getIns((int)%s, %s));");
		putSpec("setGradientBackground", "%s.setBackground(new GradientDrawable(GradientDrawable.Orientation.BR_TL, new int[] {%s,%s}));");
		putSpec("setStrokeView", "%s.setBackground(new GradientDrawable() { public GradientDrawable getIns(int a, int b, int c) { this.setStroke(a, b); this.setColor(c); return this; } }.getIns((int)%s, %s, %s));");
		putSpec("setRadiusAndStrokeView", "%s.setBackground(new GradientDrawable() { public GradientDrawable getIns(int a, int b, int c, int d) { this.setCornerRadius(a); this.setStroke(b, c); this.setColor(d); return this; } }.getIns((int)%s, (int)%s, %s, %s));");
		putSpec("showSnackbar", "com.google.android.material.snackbar.Snackbar.make(%s, %s, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAction(%s, new View.OnClickListener(){\r\n@Override\r\npublic void onClick(View _view) {\r\n%s\r\n}\r\n}).show();");
		putSpec("addTab", "%1$s.addTab(%1$s.newTab().setText(%2$s));");
		putSpec("setupWithViewPager", "%s.setupWithViewPager(%s);");
		putSpec("setInlineLabel", "%s.setInlineLabel(%s);");
		putSpec("setTabTextColors", "%s.setTabTextColors(%s, %s);");
		putSpec("setTabRippleColor", "%s.setTabRippleColor(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_pressed}}, \r\n\r\nnew int[] {%s}));");
		putSpec("setSelectedTabIndicatorColor", "%s.setSelectedTabIndicatorColor(%s);");
		putSpec("setSelectedTabIndicatorHeight", "%s.setSelectedTabIndicatorHeight(%s);");
		putSpec("returnTitle", "return %s;");
		putSpec("returnFragment", "return new %s();");
		putSpec("bottomMenuAddItem", "%s.getMenu().add(0, %s, 0, %s).setIcon(R.drawable.%s);");
		putSpec("codeviewSetCode", "%s.setCode(%s);");
		putSpec("codeviewSetTheme", "%s.setTheme(Theme.%s);");
		putSpec("codeviewSetLanguage", "%s.setLanguage(Language.%s);");
		putSpec("codeviewApply", "%s.apply();");
		putSpec("fabIcon", "");
		putSpec("fabSize", "");
		putSpec("fabVisibility", "");
		putSpec("setBgDrawable", "%s.setBackgroundDrawable(getResources().getDrawable(R.drawable.%s));");
		putSpec("setCardBackgroundColor", "%s.setCardBackgroundColor(%s);");
		putSpec("setCardRadius", "%s.setRadius((float)%s);");
		putSpec("setCardElevation", "%s.setCardElevation((float)%s);");
		putSpec("setPreventCornerOverlap", "%s.setPreventCornerOverlap(%s);");
		putSpec("setUseCompatPadding", "%s.setUseCompatPadding(%s);");
		putSpec("spnSetCustomViewData", "");
		putSpec("lottieSetAnimationFromAsset", "%s.setAnimation(%s);");
		putSpec("lottieSetAnimationFromJson", "%s.setAnimationFromJson(%s);");
		putSpec("lottieSetAnimationFromUrl", "%s.setAnimationFromUrl(%s);");
		putSpec("lottieSetRepeatCount", "%s.setRepeatCount((int)%s);");
		putSpec("lottieSetSpeed", "%s.setSpeed((float)%s);");
		putSpec("recyclerSetCustomViewData", "");
		putSpec("recyclerSetLayoutManager", "%s.setLayoutManager(new LinearLayoutManager(this));");
		putSpec("recyclerSetLayoutManagerHorizontal", "%s.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL, false));");
		putSpec("recyclerSetHasFixedSize", "%s.setHasFixedSize(%s);");
		putSpec("recyclerSmoothScrollToPosition", "%s.smoothScrollToPosition((int)%s);");
		putSpec("recyclerScrollToPositionWithOffset", " ((LinearLayoutManager) %s.getLayoutManager()).scrollToPositionWithOffset((int)%s, (int)%s);");
		putSpec("recyclerscrollparam", "RecyclerView.%s");
		putSpec("pagerscrollparam", "ViewPager.%s");
		putSpec("pagerSetCustomViewData", "");
		putSpec("pagerSetFragmentAdapter", "%2$s.setTabCount(%3$s);\r\n%1$s.setAdapter(%2$s);");
		putSpec("pagerGetOffscreenPageLimit", "%s.getOffscreenPageLimit()");
		putSpec("pagerSetOffscreenPageLimit", "%s.setOffscreenPageLimit((int)%s);");
		putSpec("pagerGetCurrentItem", "%s.getCurrentItem()");
		putSpec("pagerSetCurrentItem", "%s.setCurrentItem((int)%s);");
		putSpec("onSwipeRefreshLayout", "%s.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {\r\n@Override\r\npublic void onRefresh() {\r\n%s\r\n}\r\n});");
		putSpec("setRefreshing", "%s.setRefreshing(%s);");
		putSpec("viewOnLongClick", "%s.setOnLongClickListener(new View.OnLongClickListener() {\r\n@Override\r\npublic boolean onLongClick(View _view) {\r\n%s\r\nreturn true;\r\n}\r\n});");
		putSpec("viewOnTouch", "%s.setOnTouchListener(new View.OnTouchListener(){\r\n@Override\r\npublic boolean onTouch(View _view, MotionEvent _motionEvent){\r\n%s\r\nreturn true;\r\n}\r\n});");
		putSpec("checkboxOnChecked", "%s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {\r\n@Override\r\npublic void onCheckedChanged(CompoundButton cb, boolean isChecked) {\r\n%s\r\n}});");
		putSpec("checkboxIsChecked", "isChecked");
		putSpec("getBadgeCount", "%s.getBadgeCount();");
		putSpec("setBadgeNumber", "%s.setBadgeCount(%s);");
		putSpec("setBadgeString", "%s.setBadgeCount(%s);");
		putSpec("setBadgeBackground", "%s.setBadgeBackground(%s);");
		putSpec("setBadgeTextColor", "%s.setTextColor(%s);");
		putSpec("setBadgeTextSize", "%s.setTextSize((int)%s);");
		putSpec("setCustomLetter", "%s.setCustomLetter(new String[]%s);");
		putSpec("setBubbleColor", "%s.setBubbleColor(%s);");
		putSpec("setBubbleStrokeColor", "%s.setStrokeColor(%s);");
		putSpec("setBubbleStrokeWidth", "%s.setStrokeWidth((float)%s);");
		putSpec("setBubbleCornerRadius", "%s.setCornersRadius((float)%s);");
		putSpec("setBubbleArrowHeight", "%s.setArrowHeight((float)%s);");
		putSpec("setBubbleArrowWidth", "%s.setArrowWidth((float)%s);");
		putSpec("setBubbleArrowPosition", "%s.setArrowPosition((float)%s);");
		putSpec("patternToString", "PatternLockUtils.patternToString(%s, %s)");
		putSpec("patternToMD5", "PatternLockUtils.patternToMD5(%s, %s)");
		putSpec("patternToSha1", "PatternLockUtils.patternToSha1(%s, %s)");
		putSpec("patternSetDotCount", "%s.setDotCount((int)%s);");
		putSpec("patternSetNormalStateColor", "%s.setNormalStateColor(%s);");
		putSpec("patternSetCorrectStateColor", "%s.setCorrectStateColor(%s);");
		putSpec("patternSetWrongStateColor", "%s.setWrongStateColor(%s);");
		putSpec("patternSetViewMode", "%s.setViewMode(PatternLockView.PatternViewMode.%s);");
		putSpec("patternLockClear", "%s.clearPattern();");
		putSpec("tilSetBoxBgColor", "%s.setBoxBackgroundColor(%s);");
		putSpec("tilSetBoxStrokeColor", "%s.setBoxStrokeColor(%s);");
		putSpec("tilSetBoxBgMode", "%s.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_%s);");
		putSpec("tilSetBoxCornerRadii", "%s.setBoxCornerRadii((float)%s, (float)%s, (float)%s, (float)%s);");
		putSpec("tilSetError", "%s.setError(%s);");
		putSpec("tilSetErrorEnabled", "%s.setErrorEnabled(%s);");
		putSpec("tilSetCounterEnabled", "%s.setCounterEnabled(%s);");
		putSpec("tilSetCounterMaxLength", "%s.setCounterMaxLength(%s);");
		putSpec("tilGetCounterMaxLength", "%s.getCounterMaxLength()");
		putSpec("YTPVPlay", "%1$s.getYouTubePlayerWhenReady(new com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback() {\r\n  @Override\r\n  public void onYouTubePlayer(com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer ytPlayer) {\r\n    ytPlayer.play();\r\n  }\r\n});");
		putSpec("YTPVPause", "%1$s.getYouTubePlayerWhenReady(new com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback() {\r\n  @Override\r\n  public void onYouTubePlayer(com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer ytPlayer) {\r\n    ytPlayer.pause();\r\n  }\r\n});");
		putSpec("YTPVLoadVideo", "%1$s.getYouTubePlayerWhenReady(new com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback() {\r\n  @Override\r\n  public void onYouTubePlayer(com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer ytPlayer) {\r\n    ytPlayer.loadVideo(%2$s, 0);\r\n  }\r\n});");
		putSpec("YTPVCueVideo", "%1$s.getYouTubePlayerWhenReady(new com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback() {\r\n  @Override\r\n  public void onYouTubePlayer(com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer ytPlayer) {\r\n    ytPlayer.cueVideo(%2$s, 0);\r\n  }\r\n});");
		putSpec("YTPVSeekTo", "%1$s.getYouTubePlayerWhenReady(new com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback() {\r\n  @Override\r\n  public void onYouTubePlayer(com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer ytPlayer) {\r\n    ytPlayer.seekTo((float)%2$s);\r\n  }\r\n});");
		putSpec("dialogFragmentShow", "new %1$s().show(getSupportFragmentManager(), \"%1$s\");");
		putSpec("bottomSheetShow", "new %1$s().show(getSupportFragmentManager(), \"%1$s\");");
		putSpec("fragmentDismiss", "%1$s.dismiss();");
		putSpec("YTPVLifecycle", "getLifecycle().addObserver(%1$s);");
		putSpec("YTPVSetListener", "%1$s.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {\r\n  @Override\r\n  public void onReady(@NonNull YouTubePlayer youTubePlayer) {\r\n    String videoId = %2$s;\r\n    youTubePlayer.cueVideo(videoId, 0);\r\n    %3$s\r\n  }\r\n});");
		putSpec("launchApp", "%s = getPackageManager().getLaunchIntentForPackage(%s);");
		putSpec("changeStatebarColour", "if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {\r\nfinal Window window = %s.this.getWindow();\r\nwindow.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);\r\nwindow.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);\r\nwindow.setStatusBarColor(%s);\r\n}");
		putSpec("Dialog SetIcon", "%s.setIcon(R.drawable.%s);");
		putSpec("ViewPagerNotifyOnDtatChange", "((PagerAdapter)%s.getAdapter()).notifyDataSetChanged();");
		putSpec("returnMap", "return %s;");
		putSpec("returnListStr", "return %s;");
		putSpec("returnListMap", "return %s;");
		putSpec("returnView", "return %s;");
		putSpec("repeatKnownNum", "for (int %2$s = 0; %2$s < (int)(%1$s); %2$s++) {\r\n%3$s\r\n}");
		putSpec("whileLoop", "while(%s) {\r\n%s\r\n}");
		putSpec("tryCatch", "try {\r\n%s\r\n} catch (Exception e) {\r\n%s\r\n}");
		putSpec("switchStr", "switch(%s) {\r\n%s\r\n}");
		putSpec("switchNum", "switch((int)%s) {\r\n%s\r\n}");
		putSpec("caseStr", "case %s: {\r\n%s\r\nbreak;\r\n}");
		putSpec("caseNum", "case ((int)%s): {\r\n%s\r\nbreak;\r\n}");
		putSpec("defaultSwitch", "default: {\r\n%s\r\nbreak;\r\n}");
		putSpec("returnString", "return (%s);");
		putSpec("returnNumber", "return (%s);");
		putSpec("returnBoolean", "return (%s);");
		putSpec("reverseList", "Collections.reverse(%s);");
		putSpec("shuffleList", "Collections.shuffle(%s);");
		putSpec("sortList", "Collections.sort(%s);");
		putSpec("sortListnum", "Collections.sort(%s);");
		putSpec("swapInList", "Collections.swap(%s, (int)(%s), (int)(%s));");
		putSpec("getMapAtPosListmap", "%2$s.get((int)(%1$s))");
		putSpec("setMapAtPosListmap", "%3$s.set((int)(%2$s), %1$s);");
		putSpec("setAtPosListstr", "%3$s.set((int)%2$s, %1$s);");
		putSpec("setAtPosListnum", "%3$s.set((int)%2$s, %1$s);");
		putSpec("GsonListTojsonString", "new Gson().toJson(%s)");
		putSpec("GsonStringToListString", "%2$s = new Gson().fromJson(%1$s, new TypeToken<ArrayList<String>>(){}.getType());");
		putSpec("GsonStringToListNumber", "%2$s = new Gson().fromJson(%1$s, new TypeToken<ArrayList<Double>>(){}.getType());");
		putSpec("hashmapGetNumber", "(double)%s.get(%s)");
		putSpec("hashmapPutNumber", "%s.put(%s, (int)(%s));");
		putSpec("hashmapPutNumber2", "%s.put(%s, (double)(%s));");
		putSpec("hashmapGetBoolean", "(boolean)%s.get(%s)");
		putSpec("hashmapPutBoolean", "%s.put(%s, %s);");
		putSpec("hashmapGetMap", "(HashMap<String,Object>)%s.get(%s)");
		putSpec("hashmapPutMap", "%s.put(%s, %s);");
		putSpec("hashmapListstr", "(ArrayList<String>)%s.get(%s)");
		putSpec("hashmapPutListstr", "%s.put(%s, %s);");
		putSpec("hashmapGetListmap", "(ArrayList<HashMap<String,Object>>)%s.get(%s)");
		putSpec("hashmapPutListmap", "%s.put(%s, %s);");
		putSpec("asdBoolean", "%s");
		putSpec("asdNumber", "%s");
		putSpec("asdString", "%s");
		putSpec("RepeatKnownNumDescending", "for (int %2$s = ((int) %1$s - 1); %2$s > -1; %2$s--) {\r\n%3$s\r\n}");
		putSpec("interstitialAdLoad", "{\r\nAdRequest adRequest = new AdRequest.Builder().build();\r\nInterstitialAd.load(%2$s.this, _ad_unit_id, adRequest, _%1$s_interstitial_ad_load_callback);\r\n}");
		putSpec("interstitialAdShow", "if (%1$s != null) {\r\n%1$s.show(%2$s.this);\r\n} else {\r\nBlackLogicsUtil.showMessage(getApplicationContext(), \"Error: InterstitialAd %1$s hasn't been loaded yet!\");\r\n}");
		putSpec("interstitialAdIsLoaded", "%1$s != null");
		putSpec("interstitialAdRegisterFullScreenContentCallback", "");
		putSpec("rewardedAdRegisterFullScreenContentCallback", "");
		putSpec("getResString", "getString(%s)");

		// extra blocks (Math / Component) — code templates live in NewBlocks
		try {
			com.nexusteam.internal.NewBlocks.registerCode(this);
		} catch (Throwable ignore) {
		}

		// --- Sketchware Pro parity blocks (templates from the Sketchware Pro repo) ---
		putSpec("listAddAll", "%1$s.addAll(%2$s);");
		putSpec("caseNumAnd", "case ((int)%s):");
		putSpec("caseStrAnd", "case %s:");
		putSpec("isEmpty", "%s.isEmpty()");
		putSpec("instanceOfOperator", "%1$s instanceof %2$s");
		putSpec("strParseInteger", "Integer.parseInt(%s)");
		putSpec("stringSubSingle", "%1$s.substring(%2$s)");
		putSpec("checkViewVisibility", "%s.getVisibility() == View.%s");
		putSpec("viewGetChildAt", "%1$s.getChildAt(%2$s)");
		putSpec("webviewGetProgress", "%1$s.getProgress()");
		putSpec("fileCanExecute", "%s.canExecute()");
		putSpec("fileCanRead", "%s.canRead()");
		putSpec("fileCanWrite", "%s.canWrite()");
		putSpec("fileContainsData", "%1$s.contains(%2$s)");
		putSpec("fileGetName", "%s.getName()");
		putSpec("fileGetParent", "%s.getParent()");
		putSpec("fileGetPath", "%s.getPath()");
		putSpec("fileIsHidden", "%s.isHidden()");
		putSpec("fileutilcopydir", "FileUtil.copyDir(%1$s, %2$s);");
		putSpec("intentHasExtra", "getIntent().hasExtra(%s)");
		putSpec("intentRemoveExtra", "%s.removeExtra(%s);");
		putSpec("intentSetType", "%s.setType(%s);");
		putSpec("bannerAdViewLoadAd", "{\r\nAdRequest adRequest = new AdRequest.Builder().build();\r\n%1$s.loadAd(adRequest);\r\n}");
		putSpec("rewardedVideoAdLoad", "RewardedAd.load(%2$s.this, _reward_ad_unit_id, new AdRequest.Builder().build(), _%1$s_rewarded_ad_load_callback);");
		putSpec("rewardedVideoAdShow", "%1$s.show(%2$s.this, _%1$s_on_user_earned_reward_listener);");
		putSpec("signInButtonSetColorScheme", "%1$s.setColorScheme(SignInButton.%2$s);");
		putSpec("signInButtonSetSize", "%1$s.setSize(SignInButton.%2$s);");
		putSpec("otpViewGetOTPText", "%1$s.getOTPText()");
		putSpec("otpViewSetFieldCount", "%1$s.setFieldCount(%2$s);");
		putSpec("otpViewSetOTPListener", "%1$s.setOTPListener(new OTPListener() {\r\npublic void onOTPEntered(String _otp) {\r\n%2$s\r\n}\r\n});");
		putSpec("otpViewSetOTPText", "%1$s.setOTPText(%2$s);");
		putSpec("getResStr", "getString(R.string.%1$s)");
		putSpec("menuFindItem", "%s");
		putSpec("menuItemSetEnabled", "%1$s.setEnabled(%2$s);");
		putSpec("menuItemSetVisible", "%1$s.setVisible(%2$s);");

	}

	/** Lets NewBlocks hand in its code templates. */
	public void putCustomSpec(String opcode, String format) {
		putSpec(opcode, format);
	}
	
	private void putSpec(String opcode, String format) {
		if (opcode != null && format != null && !customBlockSpecs.containsKey(opcode)) {
			customBlockSpecs.put(opcode, format);
		}
	}
	

	/**
	 * Fills a block template. Handles both styles:
	 *   %1$s positional   and   %s / %d / %b / %m.view / %v.varInt / %c.progressdialog
	 * Slot tokens are replaced left to right with the block's parameter values, so a spec token
	 * like %m.progressdialog can never leak into the generated java.
	 */
	private String fillTemplate(String template, ArrayList<String> params) {
		if (template == null) return "";
		String result = template;
		ArrayList<String> list = params == null ? new ArrayList<String>() : params;
		for (int i = 0; i < list.size(); i++) {
			String v = list.get(i) == null ? "" : list.get(i);
			result = result.replace("%" + (i + 1) + "$s", v);
		}
		StringBuilder out = new StringBuilder();
		int next = 0;
		int i = 0;
		while (i < result.length()) {
			char c = result.charAt(i);
			if (c == '%' && i + 1 < result.length()) {
				char k = result.charAt(i + 1);
				int end = -1;
				if (k == 's' || k == 'd' || k == 'b') {
					end = i + 2;
				} else if (k == 'm' || k == 'v' || k == 'c') {
					int j = i + 2;
					if (j < result.length() && result.charAt(j) == '.') {
						j++;
						while (j < result.length()
								&& (Character.isLetterOrDigit(result.charAt(j)) || result.charAt(j) == '_')) {
							j++;
						}
						end = j;
					}
				}
				if (end > 0) {
					String v = next < list.size() && list.get(next) != null ? list.get(next) : "";
					out.append(v);
					next++;
					i = end;
					continue;
				}
			}
			out.append(c);
			i++;
		}
		return out.toString();
	}

	private String formatWithPositionalParams(String template, ArrayList<String> params) {
		if (template == null) return "";
		String result = template;
		if (params == null) return result;
		for (int i = 0; i < params.size(); i++) {
			String ph = "%" + (i + 1) + "$s";
			String v = params.get(i) != null ? params.get(i) : "";
			result = result.replace(ph, v);
		}
		for (String p : params) {
			int idx = result.indexOf("%s");
			if (idx < 0) break;
			String v = p != null ? p : "";
			result = result.substring(0, idx) + v + result.substring(idx + 2);
		}
		return result;
	}
	
	public String a() {
		this.g = new HashMap();
		if (this.f != null && this.f.size() > 0) {
			Iterator var1 = this.f.iterator();
			
			while(var1.hasNext()) {
				BlockBean var2 = (BlockBean)var1.next();
				this.g.put(var2.id, var2);
			}
			
			// Generate code from first block
			String generatedCode = this.a((BlockBean)this.f.get(0), "");
			
			// Sirf spacing add karo, blocks mat hatao
			return addProperSpacing(generatedCode);
		} else {
			return "";
		}
	}
	
	// Sirf spacing add karne ka method
	private String addProperSpacing(String code) {
		if (code == null || code.isEmpty()) {
			return "";
		}
		
		String[] lines = code.split("\n");
		StringBuilder result = new StringBuilder();
		int indentLevel = 0;
		boolean inBlock = false;
		
		for (String line : lines) {
			String trimmed = line.trim();
			
			// Skip empty lines initially
			if (trimmed.isEmpty()) {
				continue;
			}
			
			// Handle closing braces first (decrease indent)
			if (trimmed.startsWith("}")) {
				indentLevel = Math.max(0, indentLevel - 1);
			}
			
			// Add proper indentation
			for (int i = 0; i < indentLevel; i++) {
				result.append("    "); // 4 spaces
			}
			result.append(trimmed).append("\n");
			
			// Handle opening braces (increase indent for next lines)
			if (trimmed.endsWith("{")) {
				indentLevel++;
			}
		}
		
		return result.toString();
	}
	
	/*
public String a() {
this.g = new HashMap();
if (this.f != null && this.f.size() > 0) {
Iterator var1 = this.f.iterator();

while(var1.hasNext()) {
BlockBean var2 = (BlockBean)var1.next();
this.g.put(var2.id, var2);
}

StringBuilder var3 = new StringBuilder(4096);
var3.append(this.a((BlockBean)this.f.get(0), ""));
return var3.toString();
} else {
return "";
}
}*/	
}

