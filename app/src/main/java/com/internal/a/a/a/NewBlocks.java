package com.nexusteam.internal;

import com.nexusteam.internal.editor.LogicEditorHelpers;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Extra palette blocks: one declaration per block (opcode, return type, code template and
 * labels in English / Hindi / Marathi / Gujarati / Khandeshi).
 *
 * <p>Adding a block = one entry in the table below. Nothing else has to change: the palette
 * listing, the labels and the code generator all read from here.
 */
public final class NewBlocks {

	public static final int CAT_MATH = 4;
	public static final int CAT_COMPONENT = 7;
	public static final int CAT_UTILS = -2;
	public static final int CAT_VIEW = 6;

	private NewBlocks() {
	}

	/** One block definition. */
	public static final class Def {
		public final String opcode;
		public final String type;
		public final String code;
		public final int colour;

		Def(String opcode, String type, String code, int colour) {
			this.opcode = opcode;
			this.type = type;
			this.code = code;
			this.colour = colour;
		}
	}

	private static Def d(String opcode, String type, String code, int colour) {
		return new Def(opcode, type, code, colour);
	}

	/** Text — 38 blocks */
	private static final Def[] G0 = new Def[] {
		d("nbTxtLength", "d", "%s.length()", 0xFF1565C0),
		d("nbTxtTrim", "s", "%s.trim()", 0xFF1565C0),
		d("nbTxtUpper", "s", "%s.toUpperCase()", 0xFF1565C0),
		d("nbTxtLower", "s", "%s.toLowerCase()", 0xFF1565C0),
		d("nbTxtReverse", "s", "new StringBuilder(String.valueOf(%s)).reverse().toString()", 0xFF1565C0),
		d("nbTxtFirstChar", "s", "String.valueOf(%s).substring(0, 1)", 0xFF1565C0),
		d("nbTxtLastChar", "s", "com.nexusteam.blacklogics.BlockRuntime.lastChar(%s)", 0xFF1565C0),
		d("nbTxtIsEmpty", "b", "android.text.TextUtils.isEmpty(%s)", 0xFF1565C0),
		d("nbTxtIsNumber", "b", "%s.matches(\"-?\\\\d+(\\\\.\\\\d+)?\")", 0xFF1565C0),
		d("nbTxtIsAlpha", "b", "%s.matches(\"[A-Za-z]+\")", 0xFF1565C0),
		d("nbTxtDigitCount", "d", "%s.replaceAll(\"[^0-9]\", \"\").length()", 0xFF1565C0),
		d("nbTxtWordCount", "d", "%s.trim().split(\"\\\\s+\").length", 0xFF1565C0),
		d("nbTxtHash", "d", "%s.hashCode()", 0xFF1565C0),
		d("nbTxtToChars", "s", "java.util.Arrays.toString(%s.toCharArray())", 0xFF1565C0),
		d("nbTxtCapitalize", "s", "com.nexusteam.blacklogics.BlockRuntime.capitalize(%s)", 0xFF1565C0),
		d("nbTxtContains", "b", "%s.contains(%s)", 0xFF1565C0),
		d("nbTxtStartsWith", "b", "%s.startsWith(%s)", 0xFF1565C0),
		d("nbTxtEndsWith", "b", "%s.endsWith(%s)", 0xFF1565C0),
		d("nbTxtIndexOf", "d", "%s.indexOf(%s)", 0xFF1565C0),
		d("nbTxtLastIndexOf", "d", "%s.lastIndexOf(%s)", 0xFF1565C0),
		d("nbTxtEquals", "b", "%s.equals(%s)", 0xFF1565C0),
		d("nbTxtEqualsIgnoreCase", "b", "%s.equalsIgnoreCase(%s)", 0xFF1565C0),
		d("nbTxtCompare", "d", "%s.compareTo(%s)", 0xFF1565C0),
		d("nbTxtReplace", "s", "%s.replace(%s, %s)", 0xFF1565C0),
		d("nbTxtReplaceAll", "s", "%s.replaceAll(%s, %s)", 0xFF1565C0),
		// Sketchware Pro's stringReplaceFirst (BL only had replace / replaceAll)
		d("nbTxtReplaceFirst", "s", "%s.replaceFirst(%s, %s)", 0xFF1565C0),
		d("nbTxtConcat", "s", "(%s + %s)", 0xFF1565C0),
		d("nbTxtSubstring", "s", "%s.substring((int)%d, (int)%d)", 0xFF1565C0),
		d("nbTxtSplitCount", "d", "%s.split(%s).length", 0xFF1565C0),
		d("nbTxtSplitAt", "s", "%s.split(%s)[(int)%d]", 0xFF1565C0),
		d("nbTxtRepeat", "s", "new String(new char[(int)%d]).replace(\"\\\\0\", %s)", 0xFF1565C0),
		d("nbTxtPadLeft", "s", "String.format(\"%1$\" + ((int)%d) + \"s\", %s).replace(' ', '0')", 0xFF1565C0),
		d("nbTxtPadRight", "s", "String.format(\"%1$-\" + ((int)%d) + \"s\", %s)", 0xFF1565C0),
		d("nbTxtRemoveSpaces", "s", "%s.replace(\" \", \"\")", 0xFF1565C0),
		d("nbTxtKeepDigits", "s", "%s.replaceAll(\"[^0-9]\", \"\")", 0xFF1565C0),
		d("nbTxtKeepLetters", "s", "%s.replaceAll(\"[^A-Za-z]\", \"\")", 0xFF1565C0),
		d("nbTxtIsEmail", "b", "%s.matches(\"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\.[A-Za-z]{2,}\")", 0xFF1565C0),
		d("nbTxtIsPhone", "b", "%s.matches(\"[6-9][0-9]{9}\")", 0xFF1565C0),
		d("nbTxtIsUrl", "b", "%s.matches(\"https?://.+\")", 0xFF1565C0),
	};

	/** Numbers — 40 blocks */
	private static final Def[] G1 = new Def[] {
		d("nbNumAbs", "d", "Math.abs(%d)", 0xFF2E7D32),
		d("nbNumRound", "d", "Math.round(%d)", 0xFF2E7D32),
		d("nbNumFloor", "d", "Math.floor(%d)", 0xFF2E7D32),
		d("nbNumCeil", "d", "Math.ceil(%d)", 0xFF2E7D32),
		d("nbNumSqrt", "d", "Math.sqrt(%d)", 0xFF2E7D32),
		d("nbNumCbrt", "d", "Math.cbrt(%d)", 0xFF2E7D32),
		d("nbNumSin", "d", "Math.sin(%d)", 0xFF2E7D32),
		d("nbNumCos", "d", "Math.cos(%d)", 0xFF2E7D32),
		d("nbNumTan", "d", "Math.tan(%d)", 0xFF2E7D32),
		d("nbNumAsin", "d", "Math.asin(%d)", 0xFF2E7D32),
		d("nbNumAcos", "d", "Math.acos(%d)", 0xFF2E7D32),
		d("nbNumAtan", "d", "Math.atan(%d)", 0xFF2E7D32),
		d("nbNumLog", "d", "Math.log(%d)", 0xFF2E7D32),
		d("nbNumLog10", "d", "Math.log10(%d)", 0xFF2E7D32),
		d("nbNumExp", "d", "Math.exp(%d)", 0xFF2E7D32),
		d("nbNumSignum", "d", "Math.signum(%d)", 0xFF2E7D32),
		d("nbNumToRadians", "d", "Math.toRadians(%d)", 0xFF2E7D32),
		d("nbNumToDegrees", "d", "Math.toDegrees(%d)", 0xFF2E7D32),
		d("nbNumIsEven", "b", "((int)%d % 2 == 0)", 0xFF2E7D32),
		d("nbNumIsOdd", "b", "((int)%d % 2 != 0)", 0xFF2E7D32),
		d("nbNumIsPositive", "b", "(%d > 0)", 0xFF2E7D32),
		d("nbNumIsNegative", "b", "(%d < 0)", 0xFF2E7D32),
		d("nbNumIsZero", "b", "(%d == 0)", 0xFF2E7D32),
		d("nbNumDigitCount", "d", "String.valueOf((int)%d).length()", 0xFF2E7D32),
		d("nbNumReverseDigits", "d", "Integer.parseInt(new StringBuilder(String.valueOf((int)%d)).reverse().toString())", 0xFF2E7D32),
		d("nbNumFactorial", "d", "com.nexusteam.blacklogics.BlockRuntime.factorial((int)%d)", 0xFF2E7D32),
		d("nbNumSumDigits", "d", "com.nexusteam.blacklogics.BlockRuntime.sumDigits((int)%d)", 0xFF2E7D32),
		d("nbNumPow", "d", "Math.pow(%d, %d)", 0xFF2E7D32),
		d("nbNumMin", "d", "Math.min(%d, %d)", 0xFF2E7D32),
		d("nbNumMax", "d", "Math.max(%d, %d)", 0xFF2E7D32),
		d("nbNumHypot", "d", "Math.hypot(%d, %d)", 0xFF2E7D32),
		d("nbNumFloorMod", "d", "Math.floorMod((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumPercentOf", "d", "((%d) * (%d) / 100.0)", 0xFF2E7D32),
		d("nbNumClamp", "d", "Math.max((double)%d, Math.min((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNumGcd", "d", "com.nexusteam.blacklogics.BlockRuntime.gcd((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumLcm", "d", "com.nexusteam.blacklogics.BlockRuntime.lcm((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumAverage", "d", "(((%d) + (%d)) / 2.0)", 0xFF2E7D32),
		d("nbNumSumOfRange", "d", "com.nexusteam.blacklogics.BlockRuntime.sumRange((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumRandomBetween", "d", "com.nexusteam.blacklogics.BlockRuntime.randomBetween((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumCompare", "d", "com.nexusteam.blacklogics.BlockRuntime.compareNum(%d, %d)", 0xFF2E7D32),
	};

	/** List & Map — 38 blocks */
	private static final Def[] G2 = new Def[] {
		d("nbListSize", "d", "%m.list.size()", 0xFF6A1B9A),
		d("nbListIsEmpty", "b", "%m.list.isEmpty()", 0xFF6A1B9A),
		d("nbListAdd", " ", "%m.list.add(%s);", 0xFF6A1B9A),
		d("nbListAddAt", " ", "%m.list.add((int)%d, %s);", 0xFF6A1B9A),
		d("nbListRemove", " ", "%m.list.remove(%s);", 0xFF6A1B9A),
		d("nbListRemoveAt", " ", "%m.list.remove((int)%d);", 0xFF6A1B9A),
		d("nbListGet", "s", "String.valueOf(%m.list.get((int)%d))", 0xFF6A1B9A),
		d("nbListSet", " ", "%m.list.set((int)%d, %s);", 0xFF6A1B9A),
		d("nbListClear", " ", "%m.list.clear();", 0xFF6A1B9A),
		d("nbListContains", "b", "%m.list.contains(%s)", 0xFF6A1B9A),
		d("nbListIndexOf", "d", "%m.list.indexOf(%s)", 0xFF6A1B9A),
		d("nbListFirst", "s", "String.valueOf(%m.list.get(0))", 0xFF6A1B9A),
		d("nbListLast", "s", "com.nexusteam.blacklogics.BlockRuntime.listLast(%m.list)", 0xFF6A1B9A),
		d("nbListSub", "s", "%m.list.subList((int)%d, (int)%d).toString()", 0xFF6A1B9A),
		d("nbListSort", " ", "java.util.Collections.sort(%m.list);", 0xFF6A1B9A),
		d("nbListReverse", " ", "java.util.Collections.reverse(%m.list);", 0xFF6A1B9A),
		d("nbListShuffle", " ", "java.util.Collections.shuffle(%m.list);", 0xFF6A1B9A),
		d("nbListMax", "d", "java.util.Collections.max(%m.list).hashCode()", 0xFF6A1B9A),
		d("nbListMin", "d", "java.util.Collections.min(%m.list).hashCode()", 0xFF6A1B9A),
		d("nbListJoin", "s", "android.text.TextUtils.join(%s, %m.list)", 0xFF6A1B9A),
		d("nbListAddAll", " ", "%m.list.addAll(%s);", 0xFF6A1B9A),
		d("nbListToArray", "s", "%m.list.toArray().toString()", 0xFF6A1B9A),
		d("nbListSum", "d", "com.nexusteam.blacklogics.BlockRuntime.listSum(%m.list)", 0xFF6A1B9A),
		d("nbListAvg", "d", "com.nexusteam.blacklogics.BlockRuntime.listAvg(%m.list)", 0xFF6A1B9A),
		d("nbListDistinct", " ", "com.nexusteam.blacklogics.BlockRuntime.listDistinct(%m.list)", 0xFF6A1B9A),
		d("nbListCountOf", "d", "java.util.Collections.frequency(%m.list, %s)", 0xFF6A1B9A),
		d("nbMapPut", " ", "%m.varMap.put(%s, %s);", 0xFF6A1B9A),
		d("nbMapGet", "s", "String.valueOf(%m.varMap.get(%s))", 0xFF6A1B9A),
		d("nbMapRemove", " ", "%m.varMap.remove(%s);", 0xFF6A1B9A),
		d("nbMapContainsKey", "b", "%m.varMap.containsKey(%s)", 0xFF6A1B9A),
		d("nbMapContainsValue", "b", "%m.varMap.containsValue(%s)", 0xFF6A1B9A),
		d("nbMapSize", "d", "%m.varMap.size()", 0xFF6A1B9A),
		d("nbMapKeys", "s", "%m.varMap.keySet().toString()", 0xFF6A1B9A),
		d("nbMapValues", "s", "%m.varMap.values().toString()", 0xFF6A1B9A),
		d("nbMapClear", " ", "%m.varMap.clear();", 0xFF6A1B9A),
		d("nbMapIsEmpty", "b", "%m.varMap.isEmpty()", 0xFF6A1B9A),
		d("nbMapGetOrDefault", "s", "com.nexusteam.blacklogics.BlockRuntime.mapGetOr(%s, %s, %s)", 0xFF6A1B9A),
		d("nbMapPutAll", " ", "%m.varMap.putAll(%s);", 0xFF6A1B9A),
	};

	/** Time & File — 30 blocks */
	private static final Def[] G3 = new Def[] {
		d("nbTimeNow", "d", "System.currentTimeMillis()", 0xFF00695C),
		d("nbTimeNowSeconds", "d", "(System.currentTimeMillis() / 1000L)", 0xFF00695C),
		d("nbTimeFormat", "s", "new java.text.SimpleDateFormat(%s).format(new java.util.Date())", 0xFF00695C),
		d("nbTimeFormatMillis", "s", "new java.text.SimpleDateFormat(%s).format(new java.util.Date((long)%d))", 0xFF00695C),
		d("nbTimeYear", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.YEAR)", 0xFF00695C),
		d("nbTimeMonth", "d", "(new java.util.GregorianCalendar().get(java.util.Calendar.MONTH) + 1)", 0xFF00695C),
		d("nbTimeDay", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.DAY_OF_MONTH)", 0xFF00695C),
		d("nbTimeHour", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.HOUR_OF_DAY)", 0xFF00695C),
		d("nbTimeMinute", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.MINUTE)", 0xFF00695C),
		d("nbTimeSecond", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.SECOND)", 0xFF00695C),
		d("nbTimeDayOfWeek", "d", "new java.util.GregorianCalendar().get(java.util.Calendar.DAY_OF_WEEK)", 0xFF00695C),
		d("nbTimeAddDays", "d", "((long)%d + ((long)%d * 24L * 60L * 60L * 1000L))", 0xFF00695C),
		d("nbTimeAddHours", "d", "((long)%d + ((long)%d * 60L * 60L * 1000L))", 0xFF00695C),
		d("nbTimeAddMinutes", "d", "((long)%d + ((long)%d * 60L * 1000L))", 0xFF00695C),
		d("nbTimeDiffDays", "d", "(((long)%d - (long)%d) / (24L * 60L * 60L * 1000L))", 0xFF00695C),
		d("nbTimeDiffHours", "d", "(((long)%d - (long)%d) / (60L * 60L * 1000L))", 0xFF00695C),
		d("nbTimeIsToday", "b", "com.nexusteam.blacklogics.BlockRuntime.isToday((long)%d)", 0xFF00695C),
		d("nbTimeFileRead", "s", "com.nexusteam.blacklogics.BlockRuntime.readText(%s)", 0xFF00695C),
		d("nbTimeFileWrite", " ", "com.nexusteam.blacklogics.BlockRuntime.writeText(%s, %s);", 0xFF00695C),
		d("nbFileExists", "b", "new java.io.File(%s).exists()", 0xFF00695C),
		d("nbFileDelete", "b", "new java.io.File(%s).delete()", 0xFF00695C),
		d("nbFileRename", "b", "new java.io.File(%s).renameTo(new java.io.File(%s))", 0xFF00695C),
		d("nbFileSize", "d", "new java.io.File(%s).length()", 0xFF00695C),
		d("nbFileMkdirs", "b", "new java.io.File(%s).mkdirs()", 0xFF00695C),
		d("nbFileList", "s", "java.util.Arrays.toString(new java.io.File(%s).list())", 0xFF00695C),
		d("nbFileName", "s", "new java.io.File(%s).getName()", 0xFF00695C),
		d("nbFilePathParent", "s", "new java.io.File(%s).getParent()", 0xFF00695C),
		d("nbFileExt", "s", "com.nexusteam.blacklogics.BlockRuntime.fileExtension(%s)", 0xFF00695C),
		d("nbFileCopy", " ", "com.nexusteam.blacklogics.BlockRuntime.copyFile(%s, %s);", 0xFF00695C),
		d("nbFileIsFolder", "b", "new java.io.File(%s).isDirectory()", 0xFF00695C),
	};

	/** Device & UI — 51 blocks */
	private static final Def[] G4 = new Def[] {
		d("nbDevToast", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_SHORT).show();", 0xFFEF6C00),
		d("nbDevCopy", " ", "((android.content.ClipboardManager) %m.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE)).setText(%s);", 0xFFEF6C00),
		d("nbDevPaste", "s", "String.valueOf(((android.content.ClipboardManager) %m.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE)).getText())", 0xFFEF6C00),
		d("nbDevVibrate", " ", "((android.os.Vibrator) %m.activity.getSystemService(android.content.Context.VIBRATOR_SERVICE)).vibrate((long)%d);", 0xFFEF6C00),
		d("nbDevShare", " ", "%m.activity.startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_SEND).setType(\"text/plain\").putExtra(android.content.Intent.EXTRA_TEXT, %s), %s));", 0xFFEF6C00),
		d("nbDevOpenUrl", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(%s)));", 0xFFEF6C00),
		d("nbDevDial", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse(\"tel:\" + %s)));", 0xFFEF6C00),
		d("nbDevScreenWidth", "d", "%m.activity.getResources().getDisplayMetrics().widthPixels", 0xFFEF6C00),
		d("nbDevScreenHeight", "d", "%m.activity.getResources().getDisplayMetrics().heightPixels", 0xFFEF6C00),
		d("nbDevDensity", "d", "%m.activity.getResources().getDisplayMetrics().density", 0xFFEF6C00),
		d("nbDevDpToPx", "d", "(int)((%d) * %m.activity.getResources().getDisplayMetrics().density)", 0xFFEF6C00),
		d("nbDevPxToDp", "d", "(int)((%d) / %m.activity.getResources().getDisplayMetrics().density)", 0xFFEF6C00),
		d("nbDevLocale", "s", "java.util.Locale.getDefault().getLanguage()", 0xFFEF6C00),
		d("nbDevSdk", "d", "android.os.Build.VERSION.SDK_INT", 0xFFEF6C00),
		d("nbDevModel", "s", "android.os.Build.MODEL", 0xFFEF6C00),
		d("nbDevBrand", "s", "android.os.Build.BRAND", 0xFFEF6C00),
		d("nbDevIsOnline", "b", "com.nexusteam.blacklogics.BlockRuntime.isOnline(%m.activity)", 0xFFEF6C00),
		d("nbDevIsWifi", "b", "com.nexusteam.blacklogics.BlockRuntime.isWifi(%m.activity)", 0xFFEF6C00),
		d("nbDevBattery", "d", "com.nexusteam.blacklogics.BlockRuntime.batteryLevel(%m.activity)", 0xFFEF6C00),
		d("nbDevUptime", "d", "android.os.SystemClock.elapsedRealtime()", 0xFFEF6C00),
		d("nbDevRandomString", "s", "java.util.UUID.randomUUID().toString()", 0xFFEF6C00),
		d("nbDevKeyboardHide", " ", "((android.view.inputmethod.InputMethodManager) %m.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(%m.activity.getWindow().getDecorView().getWindowToken(), 0);", 0xFFEF6C00),
		d("nbDevRunOnUi", " ", "%m.activity.runOnUiThread(new Runnable() { public void run() { %s } });", 0xFFEF6C00),
		d("nbDevDelay", " ", "new android.os.Handler().postDelayed(new Runnable() { public void run() { %s } }, (long)%d);", 0xFFEF6C00),
		d("nbUiVisible", " ", "%m.view.setVisibility(android.view.View.VISIBLE);", 0xFFEF6C00),
		d("nbUiGone", " ", "%m.view.setVisibility(android.view.View.GONE);", 0xFFEF6C00),
		d("nbUiToggle", " ", "com.nexusteam.blacklogics.BlockRuntime.toggleView(%m.view);", 0xFFEF6C00),
		d("nbUiEnabled", " ", "%m.view.setEnabled(%b);", 0xFFEF6C00),
		d("nbUiAlpha", " ", "%m.view.setAlpha((float)%d);", 0xFFEF6C00),
		d("nbUiBgColor", " ", "%m.view.setBackgroundColor(android.graphics.Color.parseColor(%s));", 0xFFEF6C00),
		d("nbUiTextColor", " ", "%m.textview.setTextColor(android.graphics.Color.parseColor(%s));", 0xFFEF6C00),
		d("nbUiTextSize", " ", "%m.textview.setTextSize((float)%d);", 0xFFEF6C00),
		d("nbUiPadding", " ", "com.nexusteam.blacklogics.BlockRuntime.padAll(%m.view, 0);", 0xFFEF6C00),
		d("nbUiRotation", " ", "%m.view.setRotation((float)%d);", 0xFFEF6C00),
		d("nbUiScaleX", " ", "%m.view.setScaleX((float)%d);", 0xFFEF6C00),
		d("nbUiScaleY", " ", "%m.view.setScaleY((float)%d);", 0xFFEF6C00),
		d("nbUiTranslationX", " ", "%m.view.setTranslationX((float)%d);", 0xFFEF6C00),
		d("nbUiTranslationY", " ", "%m.view.setTranslationY((float)%d);", 0xFFEF6C00),
		d("nbUiRequestFocus", " ", "%m.view.requestFocus();", 0xFFEF6C00),
		d("nbUiPerformClick", " ", "%m.view.performClick();", 0xFFEF6C00),
		d("nbUiInvalidate", " ", "%m.view.invalidate();", 0xFFEF6C00),
		d("nbUiRemove", " ", "com.nexusteam.blacklogics.BlockRuntime.removeFromParent(%m.view);", 0xFFEF6C00),
		d("nbUiIsVisible", "b", "(%m.view.getVisibility() == android.view.View.VISIBLE)", 0xFFEF6C00),
		d("nbUiGetWidth", "d", "%m.view.getWidth()", 0xFFEF6C00),
		d("nbUiGetHeight", "d", "%m.view.getHeight()", 0xFFEF6C00),
		d("nbUiSetHint", " ", "((android.widget.EditText) %m.edittext).setHint(%s);", 0xFFEF6C00),
		d("nbUiSetError", " ", "((android.widget.EditText) %m.edittext).setError(%s);", 0xFFEF6C00),
		d("nbUiClearError", " ", "((android.widget.EditText) %m.edittext).setError(null);", 0xFFEF6C00),
		d("nbUiGetText", "s", "String.valueOf(((android.widget.TextView) %m.textview).getText())", 0xFFEF6C00),
		d("nbUiSetText", " ", "((android.widget.TextView) %m.textview).setText(%s);", 0xFFEF6C00),
		d("nbUiScrollTo", " ", "((android.widget.ScrollView) %m.view).smoothScrollTo(0, (int)%d);", 0xFFEF6C00),
	};

	/** Convert & Logic — 58 blocks */
	private static final Def[] G5 = new Def[] {
		d("nbCvToInt", "d", "Integer.parseInt(String.valueOf(%s).trim())", 0xFFAD1457),
		d("nbCvToDouble", "d", "Double.parseDouble(String.valueOf(%s).trim())", 0xFFAD1457),
		d("nbCvToString", "s", "String.valueOf(%s)", 0xFFAD1457),
		d("nbCvToBool", "b", "Boolean.parseBoolean(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvToHex", "s", "Integer.toHexString((int)%d)", 0xFFAD1457),
		d("nbCvFromHex", "d", "Integer.parseInt(String.valueOf(%s), 16)", 0xFFAD1457),
		d("nbCvToBinary", "s", "Integer.toBinaryString((int)%d)", 0xFFAD1457),
		d("nbCvBase64Encode", "s", "android.util.Base64.encodeToString(String.valueOf(%s).getBytes(), android.util.Base64.NO_WRAP)", 0xFFAD1457),
		d("nbCvBase64Decode", "s", "new String(android.util.Base64.decode(String.valueOf(%s), android.util.Base64.NO_WRAP))", 0xFFAD1457),
		d("nbCvUrlEncode", "s", "java.net.URLEncoder.encode(String.valueOf(%s), \"UTF-8\")", 0xFFAD1457),
		d("nbCvUrlDecode", "s", "java.net.URLDecoder.decode(String.valueOf(%s), \"UTF-8\")", 0xFFAD1457),
		d("nbCvMd5", "s", "com.nexusteam.blacklogics.BlockRuntime.md5(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvSha1", "s", "com.nexusteam.blacklogics.BlockRuntime.sha1(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvSha256", "s", "com.nexusteam.blacklogics.BlockRuntime.sha256(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvFormatNumber", "s", "new java.text.DecimalFormat(%s).format((double)%d)", 0xFFAD1457),
		d("nbCvFormatCurrency", "s", "new java.text.DecimalFormat(\"#,##0.00\").format((double)%d)", 0xFFAD1457),
		d("nbCvRound2", "d", "(Math.round((double)%d * 100.0) / 100.0)", 0xFFAD1457),
		d("nbCvIsNull", "b", "(%s == null)", 0xFFAD1457),
		d("nbCvDefaultIfNull", "s", "com.nexusteam.blacklogics.BlockRuntime.orDefault(%s, %s)", 0xFFAD1457),
		d("nbCvJsonGet", "s", "com.nexusteam.blacklogics.BlockRuntime.jsonGet(String.valueOf(%s), %s)", 0xFFAD1457),
		d("nbCvJsonPut", "s", "com.nexusteam.blacklogics.BlockRuntime.jsonPut(String.valueOf(%s), %s, %s)", 0xFFAD1457),
		d("nbCvJsonArraySize", "d", "new org.json.JSONArray(String.valueOf(%s)).length()", 0xFFAD1457),
		d("nbCvJsonArrayItem", "s", "new org.json.JSONArray(String.valueOf(%s)).getString((int)%d)", 0xFFAD1457),
		d("nbCvRandomColor", "s", "com.nexusteam.blacklogics.BlockRuntime.randomColor()", 0xFFAD1457),
		d("nbCvColorToHex", "s", "String.format(\"#%06X\", (0xFFFFFF & (int)%d))", 0xFFAD1457),
		d("nbCvHexToColor", "d", "android.graphics.Color.parseColor(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvAlphaOfColor", "d", "android.graphics.Color.alpha((int)%d)", 0xFFAD1457),
		d("nbCvRedOfColor", "d", "android.graphics.Color.red((int)%d)", 0xFFAD1457),
		d("nbCvGreenOfColor", "d", "android.graphics.Color.green((int)%d)", 0xFFAD1457),
		d("nbCvBlueOfColor", "d", "android.graphics.Color.blue((int)%d)", 0xFFAD1457),
		d("nbCvRandomPick", "s", "com.nexusteam.blacklogics.BlockRuntime.pickRandom(new String[] { %s, %s, %s })", 0xFFAD1457),
		d("nbCvTernary", "s", "((%b) ? %s : %s)", 0xFFAD1457),
		d("nbCvCoalesce", "s", "com.nexusteam.blacklogics.BlockRuntime.firstNonNull(%s, %s, %s)", 0xFFAD1457),
		d("nbCvAnd", "b", "((%b) && (%b))", 0xFFAD1457),
		d("nbCvOr", "b", "((%b) || (%b))", 0xFFAD1457),
		d("nbCvNot", "b", "(!(%b))", 0xFFAD1457),
		d("nbCvBetween", "b", "com.nexusteam.blacklogics.BlockRuntime.between(%d, %d, %d)", 0xFFAD1457),
		d("nbCvInList", "b", "java.util.Arrays.asList(%s, %s, %s).contains(%s)", 0xFFAD1457),
		d("nbCvDefaultNumber", "d", "com.nexusteam.blacklogics.BlockRuntime.orDefaultNum(%d, %d)", 0xFFAD1457),
		d("nbCvSafeDivide", "d", "com.nexusteam.blacklogics.BlockRuntime.safeDivide(%d, %d)", 0xFFAD1457),
		d("nbCvCounter", "d", "com.nexusteam.blacklogics.BlockRuntime.counter(%s)", 0xFFAD1457),
		d("nbCvIncrementCounter", "d", "com.nexusteam.blacklogics.BlockRuntime.incrementCounter(%s)", 0xFFAD1457),
		d("nbCvResetCounter", " ", "com.nexusteam.blacklogics.BlockRuntime.resetCounter(%s);", 0xFFAD1457),
		d("nbCvSavePref", " ", "com.nexusteam.blacklogics.BlockRuntime.savePref(%s, %s, %s);", 0xFFAD1457),
		d("nbCvReadPref", "s", "com.nexusteam.blacklogics.BlockRuntime.readPref(%s, %s, %s)", 0xFFAD1457),
		d("nbCvClearPrefs", " ", "com.nexusteam.blacklogics.BlockRuntime.clearPrefs(%s);", 0xFFAD1457),
		d("nbCvStartActivity", " ", "%m.activity.startActivity(new android.content.Intent(%m.activity, %s.class));", 0xFFAD1457),
		d("nbCvFinish", " ", "%m.activity.finish();", 0xFFAD1457),
		d("nbCvRestart", " ", "%m.activity.recreate();", 0xFFAD1457),
		d("nbCvSetTitle", " ", "%m.activity.setTitle(%s);", 0xFFAD1457),
		d("nbCvDialogOk", " ", "new android.app.AlertDialog.Builder(%m.activity).setTitle(%s).setMessage(%s).setPositiveButton(\"OK\", null).show();", 0xFFAD1457),
		d("nbCvSnackbar", " ", "com.google.android.material.snackbar.Snackbar.make(%m.view, %s, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();", 0xFFAD1457),
		d("nbCvWebOpen", " ", "%m.webview.loadUrl(%s);", 0xFFAD1457),
		d("nbCvWebReload", " ", "%m.webview.reload();", 0xFFAD1457),
		d("nbCvWebBack", " ", "%m.webview.goBack();", 0xFFAD1457),
		d("nbCvMediaPlay", " ", "%m.videoview.start();", 0xFFAD1457),
		d("nbCvMediaPause", " ", "%m.videoview.pause();", 0xFFAD1457),
		d("nbCvMediaStop", " ", "%m.videoview.stopPlayback();", 0xFFAD1457),
	};

	/** Number tools — 39 blocks */
	private static final Def[] G6 = new Def[] {
		d("nbNxMedian", "d", "com.nexusteam.blacklogics.BlockRuntime.median(new double[] { %d, %d, %d })", 0xFF2E7D32),
		d("nbNxStdDev", "d", "com.nexusteam.blacklogics.BlockRuntime.stdDev(new double[] { %d, %d, %d })", 0xFF2E7D32),
		d("nbNxVariance", "d", "com.nexusteam.blacklogics.BlockRuntime.variance(new double[] { %d, %d, %d })", 0xFF2E7D32),
		d("nbNxSum3", "d", "((double)%d + (double)%d + (double)%d)", 0xFF2E7D32),
		d("nbNxProduct3", "d", "((double)%d * (double)%d * (double)%d)", 0xFF2E7D32),
		d("nbNxPercentChange", "d", "(((double)%d - (double)%d) / (double)%d * 100.0)", 0xFF2E7D32),
		d("nbNxRatio", "d", "((double)%d / (double)%d)", 0xFF2E7D32),
		d("nbNxRemainder", "d", "((long)%d % (long)%d)", 0xFF2E7D32),
		d("nbNxIsMultiple", "b", "((long)%d % (long)%d == 0)", 0xFF2E7D32),
		d("nbNxNextMultiple", "d", "(com.nexusteam.blacklogics.BlockRuntime.ceilDiv((long)%d, (long)%d) * (long)%d)", 0xFF2E7D32),
		d("nbNxRoundUpTo", "d", "(com.nexusteam.blacklogics.BlockRuntime.ceilDiv((long)%d, (long)%d) * (long)%d)", 0xFF2E7D32),
		d("nbNxClampPercent", "d", "Math.max(0.0, Math.min(100.0, (double)%d))", 0xFF2E7D32),
		d("nbNxFormatBytes", "s", "com.nexusteam.blacklogics.BlockRuntime.formatBytes((long)%d)", 0xFF2E7D32),
		d("nbNxFormatTimeAgo", "s", "com.nexusteam.blacklogics.BlockRuntime.timeAgo((long)%d)", 0xFF2E7D32),
		d("nbNxFormatDuration", "s", "com.nexusteam.blacklogics.BlockRuntime.formatDuration((long)%d)", 0xFF2E7D32),
		d("nbNxPow10", "d", "Math.pow(10.0, (double)%d)", 0xFF2E7D32),
		d("nbNxDigitAt", "d", "com.nexusteam.blacklogics.BlockRuntime.digitAt((long)%d, (int)%d)", 0xFF2E7D32),
		d("nbNxSumToN", "d", "com.nexusteam.blacklogics.BlockRuntime.sumToN(%d)", 0xFF2E7D32),
		d("nbNxIsPrime", "b", "com.nexusteam.blacklogics.BlockRuntime.isPrime((int)%d)", 0xFF2E7D32),
		d("nbNxNextPrime", "d", "com.nexusteam.blacklogics.BlockRuntime.nextPrime((int)%d)", 0xFF2E7D32),
		d("nbNxFibonacci", "d", "com.nexusteam.blacklogics.BlockRuntime.fibonacci((int)%d)", 0xFF2E7D32),
		d("nbNxGcd3", "d", "com.nexusteam.blacklogics.BlockRuntime.gcd(com.nexusteam.blacklogics.BlockRuntime.gcd((int)%d, (int)%d), (int)%d)", 0xFF2E7D32),
		d("nbNxDegreesToCompass", "s", "com.nexusteam.blacklogics.BlockRuntime.compass((double)%d)", 0xFF2E7D32),
		d("nbNxMapRange", "d", "com.nexusteam.blacklogics.BlockRuntime.mapRange((double)%d, (double)%d, (double)%d, (double)%d, (double)%d)", 0xFF2E7D32),
		d("nbNxIsBetween", "b", "com.nexusteam.blacklogics.BlockRuntime.isBetween(%d, %d, %d)", 0xFF2E7D32),
		d("nbNxMinOf3", "d", "Math.min((double)%d, Math.min((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNxMaxOf3", "d", "Math.max((double)%d, Math.max((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNxAbsDiff", "d", "Math.abs((double)%d - (double)%d)", 0xFF2E7D32),
		d("nbNxSign", "s", "com.nexusteam.blacklogics.BlockRuntime.signSymbol(%d)", 0xFF2E7D32),
		d("nbNxZeroPad", "s", "String.format(\"%1$0\" + ((int)%d) + \"d\", (int)%d)", 0xFF2E7D32),
		d("nbNxToWords", "s", "com.nexusteam.blacklogics.BlockRuntime.numberToWords((int)%d)", 0xFF2E7D32),
		d("nbNxOrdinal", "s", "com.nexusteam.blacklogics.BlockRuntime.ordinal((int)%d)", 0xFF2E7D32),
		d("nbNxStep", "d", "com.nexusteam.blacklogics.BlockRuntime.step((double)%d, (double)%d, (double)%d)", 0xFF2E7D32),
		d("nbNxSumEvenTo", "d", "com.nexusteam.blacklogics.BlockRuntime.sumEven((int)%d)", 0xFF2E7D32),
		d("nbNxSumOddTo", "d", "com.nexusteam.blacklogics.BlockRuntime.sumOdd((int)%d)", 0xFF2E7D32),
		d("nbNxCountDivisors", "d", "com.nexusteam.blacklogics.BlockRuntime.countDivisors((int)%d)", 0xFF2E7D32),
		d("nbNxSumDivisors", "d", "com.nexusteam.blacklogics.BlockRuntime.sumDivisors((int)%d)", 0xFF2E7D32),
		d("nbNxIsPerfectSquare", "b", "com.nexusteam.blacklogics.BlockRuntime.isPerfectSquare((int)%d)", 0xFF2E7D32),
		d("nbNxSqrtInt", "d", "((int) Math.sqrt((double)%d))", 0xFF2E7D32),
	};

	/** Intent — 16 blocks */
	private static final Def[] G7 = new Def[] {
		d("nbInStart", " ", "%m.activity.startActivity(%m.intent);", 0xFF3F51B5),
		d("nbInStartForResult", " ", "%m.activity.startActivityForResult(%m.intent, (int)%d);", 0xFF3F51B5),
		d("nbInNew", "s", "new android.content.Intent(%m.activity, %s.class)", 0xFF3F51B5),
		d("nbInPutExtra", " ", "%m.intent.putExtra(%s, %s);", 0xFF3F51B5),
		d("nbInGetExtra", "s", "%m.intent.getStringExtra(%s)", 0xFF3F51B5),
		d("nbInGetExtraInt", "d", "%m.intent.getIntExtra(%s, 0)", 0xFF3F51B5),
		d("nbInHasExtra", "b", "%m.intent.hasExtra(%s)", 0xFF3F51B5),
		d("nbInSetAction", " ", "%m.intent.setAction(%m.intentAction);", 0xFF3F51B5),
		d("nbInSetFlags", " ", "%m.intent.setFlags(%m.intentFlags);", 0xFF3F51B5),
		d("nbInSetType", " ", "%m.intent.setType(%s);", 0xFF3F51B5),
		d("nbInShare", " ", "%m.activity.startActivity(android.content.Intent.createChooser(%m.intent, %s));", 0xFF3F51B5),
		d("nbInOpenLink", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(%s)));", 0xFF3F51B5),
		d("nbInDial", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse(\"tel:\" + %s)));", 0xFF3F51B5),
		d("nbInPickImage", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI), (int)%d);", 0xFF3F51B5),
		d("nbInCapture", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), (int)%d);", 0xFF3F51B5),
		d("nbInFinishWith", " ", "com.nexusteam.blacklogics.BlockRuntime.finishWithResult(%m.activity, (int)%d);", 0xFF3F51B5),
	};

	/** Firebase Auth — 15 blocks */
	private static final Def[] G8 = new Def[] {
		d("nbFaSignIn", " ", "%m.firebaseauth.signInWithEmailAndPassword(%s, %s).addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult>() { public void onComplete(com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> t) { } });", 0xFFFFA000),
		d("nbFaSignUp", " ", "%m.firebaseauth.createUserWithEmailAndPassword(%s, %s).addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult>() { public void onComplete(com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> t) { } });", 0xFFFFA000),
		d("nbFaSignOut", " ", "%m.firebaseauth.signOut();", 0xFFFFA000),
		d("nbFaEmail", "s", "com.nexusteam.blacklogics.BlockRuntime.fbEmail(%m.firebaseauth)", 0xFFFFA000),
		d("nbFaUid", "s", "com.nexusteam.blacklogics.BlockRuntime.fbUid(%m.firebaseauth)", 0xFFFFA000),
		d("nbFaIsSignedIn", "b", "(%m.firebaseauth.getCurrentUser() != null)", 0xFFFFA000),
		d("nbFaResetPassword", " ", "%m.firebaseauth.sendPasswordResetEmail(%s);", 0xFFFFA000),
		d("nbFaDisplayName", " ", "%m.firebaseauth.getCurrentUser().updateProfile(new com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(%s).build());", 0xFFFFA000),
		d("nbFaDeleteUser", " ", "%m.firebaseauth.getCurrentUser().delete();", 0xFFFFA000),
		d("nbFaUpdatePassword", " ", "%m.firebaseauth.getCurrentUser().updatePassword(%s);", 0xFFFFA000),
		d("nbFaUpdateEmail", " ", "%m.firebaseauth.getCurrentUser().updateEmail(%s);", 0xFFFFA000),
		d("nbFaVerifyEmail", " ", "%m.firebaseauth.getCurrentUser().sendEmailVerification();", 0xFFFFA000),
		d("nbFaEmailVerified", "b", "%m.firebaseauth.getCurrentUser().isEmailVerified()", 0xFFFFA000),
		d("nbFaProvider", "s", "com.nexusteam.blacklogics.BlockRuntime.fbProvider(%m.firebaseauth)", 0xFFFFA000),
		d("nbFaReload", " ", "%m.firebaseauth.getCurrentUser().reload();", 0xFFFFA000),
	};

	/** Firebase Database — 11 blocks */
	private static final Def[] G9 = new Def[] {
		d("nbFdSave", " ", "%m.firebase.getReference(%s).setValue(%s);", 0xFFFF6F00),
		d("nbFdUpdate", " ", "%m.firebase.getReference(%s).updateChildren((java.util.Map) %m.varMap);", 0xFFFF6F00),
		d("nbFdDelete", " ", "%m.firebase.getReference(%s).removeValue();", 0xFFFF6F00),
		d("nbFdRead", " ", "%m.firebase.getReference(%s).addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() { public void onDataChange(com.google.firebase.database.DataSnapshot s) { } public void onCancelled(com.google.firebase.database.DatabaseError e) { } });", 0xFFFF6F00),
		d("nbFdPushKey", "s", "%m.firebase.getReference(%s).push().getKey()", 0xFFFF6F00),
		d("nbFdOffline", " ", "%m.firebase.goOffline();", 0xFFFF6F00),
		d("nbFdOnline", " ", "%m.firebase.goOnline();", 0xFFFF6F00),
		d("nbFdChild", " ", "%m.firebase.getReference(%s).child(%s).setValue(%s);", 0xFFFF6F00),
		d("nbFdExists", "b", "%m.firebase.getReference(%s).getKey() != null", 0xFFFF6F00),
		d("nbFdSetPriority", " ", "%m.firebase.getReference(%s).setPriority(%s);", 0xFFFF6F00),
		d("nbFdTransaction", " ", "%m.firebase.getReference(%s).runTransaction(new com.google.firebase.database.Transaction.Handler() { public com.google.firebase.database.Transaction.Result doTransaction(com.google.firebase.database.MutableData d) { return com.google.firebase.database.Transaction.success(d); } public void onComplete(com.google.firebase.database.DatabaseError e, boolean b, com.google.firebase.database.DataSnapshot s) { } });", 0xFFFF6F00),
	};

	/** Firebase Storage — 6 blocks */
	private static final Def[] G10 = new Def[] {
		d("nbFsUpload", " ", "%m.firebasestorage.getReference().child(%s).putFile(android.net.Uri.fromFile(new java.io.File(%s)));", 0xFF00897B),
		d("nbFsUrl", " ", "%m.firebasestorage.getReference().child(%s).getDownloadUrl().addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<android.net.Uri>() { public void onSuccess(android.net.Uri uri) { } });", 0xFF00897B),
		d("nbFsDelete", " ", "%m.firebasestorage.getReference().child(%s).delete();", 0xFF00897B),
		d("nbFsDownload", " ", "%m.firebasestorage.getReference().child(%s).getFile(android.net.Uri.fromFile(new java.io.File(%s)));", 0xFF00897B),
		d("nbFsMetadata", "s", "com.nexusteam.blacklogics.BlockRuntime.storageMetadata(%m.firebasestorage, %s)", 0xFF00897B),
		d("nbFsBytes", "d", "com.nexusteam.blacklogics.BlockRuntime.storageSize(%m.firebasestorage, %s)", 0xFF00897B),
	};

	/** Phone Auth — 6 blocks */
	private static final Def[] G11 = new Def[] {
		d("nbPaSendCode", " ", "com.google.firebase.auth.PhoneAuthProvider.getInstance().verifyPhoneNumber(%s, 60L, java.util.concurrent.TimeUnit.SECONDS, %m.activity, null);", 0xFFD81B60),
		d("nbPaSignInCredential", " ", "%m.firebaseauth.signInWithCredential(com.google.firebase.auth.PhoneAuthProvider.getCredential(%s, %s));", 0xFFD81B60),
		d("nbPaPhoneOfUser", "s", "com.nexusteam.blacklogics.BlockRuntime.fbPhone(%m.firebaseauth)", 0xFFD81B60),
		d("nbPaLinkPhone", " ", "%m.firebaseauth.getCurrentUser().linkWithCredential(com.google.firebase.auth.PhoneAuthProvider.getCredential(%s, %s));", 0xFFD81B60),
		d("nbPaResend", " ", "com.google.firebase.auth.PhoneAuthProvider.getInstance().verifyPhoneNumber(%s, 60L, java.util.concurrent.TimeUnit.SECONDS, %m.activity, null);", 0xFFD81B60),
		d("nbPaUnlink", " ", "%m.firebaseauth.getCurrentUser().unlink(com.google.firebase.auth.PhoneAuthProvider.PROVIDER_ID);", 0xFFD81B60),
	};

	/** Animators — 16 blocks */
	private static final Def[] G12 = new Def[] {
		d("nbAnObject", " ", "android.animation.ObjectAnimator.ofFloat(%m.view, %m.animatorproperty, (float)%d).setDuration((long)%d).start();", 0xFFF4511E),
		d("nbAnInterpolator", " ", "com.nexusteam.blacklogics.BlockRuntime.setInterpolator(%m.objectanimator, %m.aniInterpolator);", 0xFFF4511E),
		d("nbAnStart", " ", "%m.objectanimator.start();", 0xFFF4511E),
		d("nbAnCancel", " ", "%m.objectanimator.cancel();", 0xFFF4511E),
		d("nbAnRotate", " ", "%m.view.animate().rotation((float)%d).setDuration((long)%d).start();", 0xFFF4511E),
		d("nbAnScale", " ", "com.nexusteam.blacklogics.BlockRuntime.scaleView(%m.view, (float)%d, (long)%d);", 0xFFF4511E),
		d("nbAnFade", " ", "%m.view.animate().alpha((float)%d).setDuration((long)%d).start();", 0xFFF4511E),
		d("nbAnMove", " ", "%m.view.animate().translationX((float)%d).translationY((float)%d).setDuration((long)%d).start();", 0xFFF4511E),
		d("nbAnShake", " ", "com.nexusteam.blacklogics.BlockRuntime.shake(%m.view);", 0xFFF4511E),
		d("nbAnFlash", " ", "com.nexusteam.blacklogics.BlockRuntime.flash(%m.view);", 0xFFF4511E),
		d("nbAnCancelView", " ", "%m.view.animate().cancel();", 0xFFF4511E),
		d("nbAnOfInt", " ", "android.animation.ObjectAnimator.ofInt(%m.view, %m.animatorproperty, (int)%d).setDuration((long)%d).start();", 0xFFF4511E),
		d("nbAnRepeat", " ", "%m.objectanimator.setRepeatCount((int)%d);", 0xFFF4511E),
		d("nbAnDuration", " ", "%m.objectanimator.setDuration((long)%d);", 0xFFF4511E),
		d("nbAnPause", " ", "%m.objectanimator.pause();", 0xFFF4511E),
		d("nbAnResume", " ", "%m.objectanimator.resume();", 0xFFF4511E),
	};

	/** Dialogs & Toast — 10 blocks */
	private static final Def[] G13 = new Def[] {
		d("nbDgToast", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_SHORT).show();", 0xFF8E24AA),
		d("nbDgToastLong", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_LONG).show();", 0xFF8E24AA),
		d("nbDgSnackbar", " ", "com.google.android.material.snackbar.Snackbar.make(%m.view, %s, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();", 0xFF8E24AA),
		d("nbDgAlert", " ", "new android.app.AlertDialog.Builder(%m.activity).setTitle(%s).setMessage(%s).setPositiveButton(\"OK\", null).show();", 0xFF8E24AA),
		d("nbDgInput", "s", "com.nexusteam.blacklogics.BlockRuntime.input(%m.activity, %s)", 0xFF8E24AA),
		d("nbDgConfirm", "b", "com.nexusteam.blacklogics.BlockRuntime.confirm(%m.activity)", 0xFF8E24AA),
		d("nbDgProgressShow", " ", "%m.progressdialog.show();", 0xFF8E24AA),
		d("nbDgProgressHide", " ", "%m.progressdialog.dismiss();", 0xFF8E24AA),
		d("nbDgDatePicker", " ", "new android.app.DatePickerDialog(%m.activity, null, 2024, 0, 1).show();", 0xFF8E24AA),
		d("nbDgTimePicker", " ", "new android.app.TimePickerDialog(%m.activity, null, 12, 0, true).show();", 0xFF8E24AA),
	};

	/** Permissions & Device — 14 blocks */
	private static final Def[] G14 = new Def[] {
		d("nbPmAsk", " ", "com.nexusteam.blacklogics.BlockRuntime.askPermission(%m.activity, %s, (int)%d);", 0xFF546E7A),
		d("nbPmHas", "b", "com.nexusteam.blacklogics.BlockRuntime.hasPermission(%m.activity, %s)", 0xFF546E7A),
		d("nbPmBattery", "d", "com.nexusteam.blacklogics.BlockRuntime.batteryLevel(%m.activity)", 0xFF546E7A),
		d("nbPmOnline", "b", "com.nexusteam.blacklogics.BlockRuntime.isOnline(%m.activity)", 0xFF546E7A),
		d("nbPmWifi", "b", "com.nexusteam.blacklogics.BlockRuntime.isWifi(%m.activity)", 0xFF546E7A),
		d("nbPmVibrate", " ", "%m.vibrator.vibrate((long)%d);", 0xFF546E7A),
		d("nbPmBrightness", " ", "com.nexusteam.blacklogics.BlockRuntime.setBrightness(%m.activity, (float)%d);", 0xFF546E7A),
		d("nbPmAppSettings", " ", "com.nexusteam.blacklogics.BlockRuntime.openAppSettings(%m.activity);", 0xFF546E7A),
		d("nbPmNotify", " ", "com.nexusteam.blacklogics.BlockRuntime.notify(%m.activity, %s, %s);", 0xFF546E7A),
		d("nbPmChannel", " ", "com.nexusteam.blacklogics.BlockRuntime.notificationChannel(%m.activity, %s);", 0xFF546E7A),
		d("nbPmClipboard", " ", "((android.content.ClipboardManager) %m.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE)).setText(%s);", 0xFF546E7A),
		d("nbPmPrefsSave", " ", "com.nexusteam.blacklogics.BlockRuntime.savePref(%m.activity, %s, %s);", 0xFF546E7A),
		d("nbPmPrefsRead", "s", "com.nexusteam.blacklogics.BlockRuntime.readPref(%m.activity, %s, %s)", 0xFF546E7A),
		d("nbPmPrefsClear", " ", "com.nexusteam.blacklogics.BlockRuntime.clearPrefs(%m.activity);", 0xFF546E7A),
	};

	/** Views — 28 blocks */
	private static final Def[] G15 = new Def[] {
		d("nbVwSetText", " ", "((android.widget.TextView) %m.textview).setText(%s);", 0xFF3949AB),
		d("nbVwGetText", "s", "String.valueOf(((android.widget.TextView) %m.textview).getText())", 0xFF3949AB),
		d("nbVwHint", " ", "((android.widget.EditText) %m.edittext).setHint(%s);", 0xFF3949AB),
		d("nbVwError", " ", "((android.widget.EditText) %m.edittext).setError(%s);", 0xFF3949AB),
		d("nbVwVisible", " ", "%m.view.setVisibility(%m.visible);", 0xFF3949AB),
		d("nbVwBgColor", " ", "%m.view.setBackgroundColor(%m.color);", 0xFF3949AB),
		d("nbVwTextColor", " ", "((android.widget.TextView) %m.textview).setTextColor(%m.color);", 0xFF3949AB),
		d("nbVwTextSize", " ", "((android.widget.TextView) %m.textview).setTextSize((float)%d);", 0xFF3949AB),
		d("nbVwAlpha", " ", "%m.view.setAlpha((float)%d);", 0xFF3949AB),
		d("nbVwPadding", " ", "%m.view.setPadding((int)%d, (int)%d, (int)%d, (int)%d);", 0xFF3949AB),
		d("nbVwRounded", " ", "com.nexusteam.blacklogics.BlockRuntime.roundedBg(%m.view, %m.color);", 0xFF3949AB),
		d("nbVwBorder", " ", "com.nexusteam.blacklogics.BlockRuntime.border(%m.view, %m.color);", 0xFF3949AB),
		d("nbVwRipple", " ", "com.nexusteam.blacklogics.BlockRuntime.ripple(%m.view);", 0xFF3949AB),
		d("nbVwEnabled", " ", "%m.view.setEnabled(%b);", 0xFF3949AB),
		d("nbVwClick", " ", "%m.view.performClick();", 0xFF3949AB),
		d("nbVwImageRes", " ", "((android.widget.ImageView) %m.imageview).setImageResource(%m.resource);", 0xFF3949AB),
		d("nbVwImageUrl", " ", "com.nexusteam.blacklogics.BlockRuntime.loadImage(%m.imageview, %s);", 0xFF3949AB),
		d("nbVwWebLoad", " ", "%m.webview.loadUrl(%s);", 0xFF3949AB),
		d("nbVwWebReload", " ", "%m.webview.reload();", 0xFF3949AB),
		d("nbVwVideoPlay", " ", "%m.videoview.start();", 0xFF3949AB),
		d("nbVwVideoPause", " ", "%m.videoview.pause();", 0xFF3949AB),
		d("nbVwRecyclerScroll", " ", "%m.recyclerview.scrollToPosition((int)%d);", 0xFF3949AB),
		d("nbVwListScroll", " ", "%m.listview.setSelection((int)%d);", 0xFF3949AB),
		d("nbVwTabSelect", " ", "%m.tablayout.getTabAt((int)%d).select();", 0xFF3949AB),
		d("nbVwPagerGo", " ", "%m.viewpager.setCurrentItem((int)%d);", 0xFF3949AB),
		d("nbVwCheckbox", " ", "%m.checkbox.setChecked(%b);", 0xFF3949AB),
		d("nbVwProgress", " ", "%m.progressbar.setProgress((int)%d);", 0xFF3949AB),
		d("nbVwFocus", " ", "%m.view.requestFocus();", 0xFF3949AB),
	};

	/** Activity & Status bar — 10 blocks */
	private static final Def[] G16 = new Def[] {
		d("nbAcStatusBar", " ", "%m.activity.getWindow().setStatusBarColor(%m.color);", 0xFF00695C),
		d("nbAcNavBar", " ", "%m.activity.getWindow().setNavigationBarColor(%m.color);", 0xFF00695C),
		d("nbAcSystemUi", " ", "%m.activity.getWindow().getDecorView().setSystemUiVisibility((int)%d);", 0xFF00695C),
		d("nbAcImmersive", " ", "%m.activity.getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_FULLSCREEN | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);", 0xFF00695C),
		d("nbAcOrientation", " ", "%m.activity.setRequestedOrientation((int)%d);", 0xFF00695C),
		d("nbAcKeepScreenOn", " ", "%m.activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);", 0xFF00695C),
		d("nbAcTitle", " ", "%m.activity.setTitle(%s);", 0xFF00695C),
		d("nbAcRecreate", " ", "%m.activity.recreate();", 0xFF00695C),
		d("nbAcFinish", " ", "%m.activity.finish();", 0xFF00695C),
		d("nbAcToastFromActivity", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_SHORT).show();", 0xFF00695C),
	};

	/** Media — 13 blocks */
	private static final Def[] G17 = new Def[] {
		d("nbMdPlay", " ", "%m.mediaplayer.start();", 0xFFAD1457),
		d("nbMdPause", " ", "%m.mediaplayer.pause();", 0xFFAD1457),
		d("nbMdStop", " ", "%m.mediaplayer.stop();", 0xFFAD1457),
		d("nbMdSeek", " ", "%m.mediaplayer.seekTo((int)%d);", 0xFFAD1457),
		d("nbMdLooping", " ", "%m.mediaplayer.setLooping(%b);", 0xFFAD1457),
		d("nbMdPosition", "d", "%m.mediaplayer.getCurrentPosition()", 0xFFAD1457),
		d("nbMdDuration", "d", "%m.mediaplayer.getDuration()", 0xFFAD1457),
		d("nbMdIsPlaying", "b", "%m.mediaplayer.isPlaying()", 0xFFAD1457),
		d("nbMdVolume", " ", "%m.mediaplayer.setVolume((float)%d, (float)%d);", 0xFFAD1457),
		d("nbMdReset", " ", "%m.mediaplayer.reset();", 0xFFAD1457),
		d("nbMdRelease", " ", "%m.mediaplayer.release();", 0xFFAD1457),
		d("nbMdDataSource", " ", "%m.mediaplayer.setDataSource(%s);", 0xFFAD1457),
		d("nbMdPrepare", " ", "%m.mediaplayer.prepare();", 0xFFAD1457),
	};

	/** Shared Preferences — 9 blocks */
	private static final Def[] G18 = new Def[] {
		d("nbSpSave", " ", "%m.activity.getSharedPreferences(%s, 0).edit().putString(%s, %s).apply();", 0xFF455A64),
		d("nbSpRead", "s", "%m.activity.getSharedPreferences(%s, 0).getString(%s, %s)", 0xFF455A64),
		d("nbSpRemove", " ", "%m.activity.getSharedPreferences(%s, 0).edit().remove(%s).apply();", 0xFF455A64),
		d("nbSpClear", " ", "%m.activity.getSharedPreferences(%s, 0).edit().clear().apply();", 0xFF455A64),
		d("nbSpPutInt", " ", "%m.activity.getSharedPreferences(%s, 0).edit().putInt(%s, (int)%d).apply();", 0xFF455A64),
		d("nbSpGetInt", "d", "%m.activity.getSharedPreferences(%s, 0).getInt(%s, (int)%d)", 0xFF455A64),
		d("nbSpPutBool", " ", "%m.activity.getSharedPreferences(%s, 0).edit().putBoolean(%s, %b).apply();", 0xFF455A64),
		d("nbSpGetBool", "b", "%m.activity.getSharedPreferences(%s, 0).getBoolean(%s, %b)", 0xFF455A64),
		d("nbSpContains", "b", "%m.activity.getSharedPreferences(%s, 0).contains(%s)", 0xFF455A64),
	};

	/** Calendar — 8 blocks */
	private static final Def[] G19 = new Def[] {
		d("nbClNow", "d", "java.util.Calendar.getInstance().getTimeInMillis()", 0xFF00838F),
		d("nbClAddDays", "d", "com.nexusteam.blacklogics.BlockRuntime.addDays(%s, %d)", 0xFF00838F),
		d("nbClFormat", "s", "com.nexusteam.blacklogics.BlockRuntime.formatDate(%s, (long)%d)", 0xFF00838F),
		d("nbClField", "d", "com.nexusteam.blacklogics.BlockRuntime.calendarField(%s, %s)", 0xFF00838F),
		d("nbClAddHours", "d", "((long)%d + ((long)%d * 60L * 60L * 1000L))", 0xFF00838F),
		d("nbClAddMinutes", "d", "((long)%d + ((long)%d * 60L * 1000L))", 0xFF00838F),
		d("nbClDayName", "s", "new java.text.SimpleDateFormat(\"EEEE\").format(new java.util.Date((long)%d))", 0xFF00838F),
		d("nbClMonthName", "s", "new java.text.SimpleDateFormat(\"MMMM\").format(new java.util.Date((long)%d))", 0xFF00838F),
	};

	/** Vibrator — 5 blocks */
	private static final Def[] G20 = new Def[] {
		d("nbVbVibrate", " ", "%m.vibrator.vibrate((long)%d);", 0xFF6D4C41),
		d("nbVbPattern", " ", "%m.vibrator.vibrate(new long[] { 0, (long)%d, (long)%d }, -1);", 0xFF6D4C41),
		d("nbVbCancel", " ", "%m.vibrator.cancel();", 0xFF6D4C41),
		d("nbVbHas", "b", "com.nexusteam.blacklogics.BlockRuntime.hasVibrator(%m.activity)", 0xFF6D4C41),
		d("nbVbOnce", " ", "%m.vibrator.vibrate(100);", 0xFF6D4C41),
	};

	/** Timer — 5 blocks */
	private static final Def[] G21 = new Def[] {
		d("nbTmStart", " ", "com.nexusteam.blacklogics.BlockRuntime.timerStart(%s);", 0xFF5D4037),
		d("nbTmStop", "d", "com.nexusteam.blacklogics.BlockRuntime.timerStop(%s)", 0xFF5D4037),
		d("nbTmRepeat", "c", "new java.util.Timer().schedule(new java.util.TimerTask() { public void run() { %s } }, (long)%d, (long)%d);", 0xFF5D4037),
		d("nbTmOnce", "c", "new java.util.Timer().schedule(new java.util.TimerTask() { public void run() { %s } }, (long)%d);", 0xFF5D4037),
		d("nbTmCancelAll", " ", "com.nexusteam.blacklogics.BlockRuntime.cancelTimers();", 0xFF5D4037),
	};

	/** Dialog — 7 blocks */
	private static final Def[] G22 = new Def[] {
		d("nbDlShow", " ", "%m.dialog.show();", 0xFF7B1FA2),
		d("nbDlDismiss", " ", "%m.dialog.dismiss();", 0xFF7B1FA2),
		d("nbDlSetTitle", " ", "%m.dialog.setTitle(%s);", 0xFF7B1FA2),
		d("nbDlSetMessage", " ", "((android.widget.TextView) %m.dialog.findViewById(android.R.id.message)).setText(%s);", 0xFF7B1FA2),
		d("nbDlIsShowing", "b", "%m.dialog.isShowing()", 0xFF7B1FA2),
		d("nbDlSetCancelable", " ", "%m.dialog.setCancelable(%b);", 0xFF7B1FA2),
		d("nbDlSetCanceledOnTouch", " ", "%m.dialog.setCanceledOnTouchOutside(%b);", 0xFF7B1FA2),
	};

	/** SoundPool — 7 blocks */
	private static final Def[] G23 = new Def[] {
		d("nbSoPlay", " ", "%m.soundpool.play((int)%d, 1f, 1f, 1, 0, 1f);", 0xFFC2185B),
		d("nbSoLoad", "d", "%m.soundpool.load(%m.activity, %m.resource, 1)", 0xFFC2185B),
		d("nbSoStop", " ", "%m.soundpool.stop((int)%d);", 0xFFC2185B),
		d("nbSoVolume", " ", "%m.soundpool.setVolume((int)%d, (float)%d, (float)%d);", 0xFFC2185B),
		d("nbSoPause", " ", "%m.soundpool.pause((int)%d);", 0xFFC2185B),
		d("nbSoResume", " ", "%m.soundpool.resume((int)%d);", 0xFFC2185B),
		d("nbSoRelease", " ", "%m.soundpool.release();", 0xFFC2185B),
	};

	/** Gyroscope — 7 blocks */
	private static final Def[] G24 = new Def[] {
		d("nbGyStart", " ", "%m.gyroscope.registerListener();", 0xFF0288D1),
		d("nbGyStop", " ", "%m.gyroscope.unregisterListener();", 0xFF0288D1),
		d("nbGyValue", "d", "%m.gyroscope.getValue()", 0xFF0288D1),
		d("nbGyX", "d", "com.nexusteam.blacklogics.BlockRuntime.sensorValue(%m.gyroscope, \"x\")", 0xFF0288D1),
		d("nbGyY", "d", "com.nexusteam.blacklogics.BlockRuntime.sensorValue(%m.gyroscope, \"y\")", 0xFF0288D1),
		d("nbGyZ", "d", "com.nexusteam.blacklogics.BlockRuntime.sensorValue(%m.gyroscope, \"z\")", 0xFF0288D1),
		d("nbGyAvailable", "b", "com.nexusteam.blacklogics.BlockRuntime.sensorAvailable(%m.gyroscope)", 0xFF0288D1),
	};

	/** Ads — 7 blocks */
	private static final Def[] G25 = new Def[] {
		d("nbAdInterLoad", " ", "%m.interstitialad.loadAd(new com.google.android.gms.ads.admanager.AdManagerAdRequest.Builder().build());", 0xFFF9A825),
		d("nbAdInterShow", " ", "%m.interstitialad.show();", 0xFFF9A825),
		d("nbAdInterLoaded", "b", "%m.interstitialad.isLoaded()", 0xFFF9A825),
		d("nbAdRewardLoad", " ", "%m.videoad.loadAd(new com.google.android.gms.ads.admanager.AdManagerAdRequest.Builder().build());", 0xFFF9A825),
		d("nbAdRewardShow", " ", "%m.videoad.show();", 0xFFF9A825),
		d("nbAdInterShowIfLoaded", " ", "if (%m.interstitialad.isLoaded()) { %m.interstitialad.show(); }", 0xFFF9A825),
		d("nbAdRewardLoaded", "b", "%m.videoad.isLoaded()", 0xFFF9A825),
	};

	/** Camera — 5 blocks */
	private static final Def[] G26 = new Def[] {
		d("nbCaOpen", " ", "com.nexusteam.blacklogics.BlockRuntime.openCamera(%m.activity, (int)%d);", 0xFF37474F),
		d("nbCaHasCamera", "b", "%m.activity.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)", 0xFF37474F),
		d("nbCaFrontCamera", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), (int)%d);", 0xFF37474F),
		d("nbCaRecordVideo", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.provider.MediaStore.ACTION_VIDEO_CAPTURE), (int)%d);", 0xFF37474F),
		d("nbCaHasFront", "b", "com.nexusteam.blacklogics.BlockRuntime.hasFrontCamera(%m.activity)", 0xFF37474F),
	};

	/** File Picker — 5 blocks */
	private static final Def[] G27 = new Def[] {
		d("nbFpPickFile", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).setType(\"*/*\"), (int)%d);", 0xFF00695C),
		d("nbFpPickFolder", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT_TREE), (int)%d);", 0xFF00695C),
		d("nbFpPathOf", "s", "com.nexusteam.blacklogics.BlockRuntime.uriToPath(%m.activity, %s)", 0xFF00695C),
		d("nbFpPickImage", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI), (int)%d);", 0xFF00695C),
		d("nbFpPickAudio", " ", "%m.activity.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).setType(\"audio/*\"), (int)%d);", 0xFF00695C),
	};

	/** Network — 6 blocks */
	private static final Def[] G28 = new Def[] {
		d("nbNwGet", " ", "%m.requestnetwork.get(%s);", 0xFF1565C0),
		d("nbNwPost", " ", "%m.requestnetwork.post(%s, %s);", 0xFF1565C0),
		d("nbNwHeader", " ", "%m.requestnetwork.addHeader(%s, %s);", 0xFF1565C0),
		d("nbNwCancel", " ", "%m.requestnetwork.cancel();", 0xFF1565C0),
		d("nbNwResponseCode", "d", "com.nexusteam.blacklogics.BlockRuntime.lastResponseCode(%m.requestnetwork)", 0xFF1565C0),
		d("nbNwDownload", " ", "com.nexusteam.blacklogics.BlockRuntime.downloadFile(%s, %s);", 0xFF1565C0),
	};

	/** Text to Speech — 7 blocks */
	private static final Def[] G29 = new Def[] {
		d("nbTsSpeak", " ", "%m.texttospeech.speak(%s, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, null);", 0xFF8E24AA),
		d("nbTsStop", " ", "%m.texttospeech.stop();", 0xFF8E24AA),
		d("nbTsLanguage", " ", "%m.texttospeech.setLanguage(java.util.Locale.forLanguageTag(%s));", 0xFF8E24AA),
		d("nbTsIsSpeaking", "b", "%m.texttospeech.isSpeaking()", 0xFF8E24AA),
		d("nbTsPitch", " ", "%m.texttospeech.setPitch((float)%d);", 0xFF8E24AA),
		d("nbTsRate", " ", "%m.texttospeech.setSpeechRate((float)%d);", 0xFF8E24AA),
		d("nbTsShutdown", " ", "%m.texttospeech.shutdown();", 0xFF8E24AA),
	};

	/** Speech to Text — 5 blocks */
	private static final Def[] G30 = new Def[] {
		d("nbStStart", " ", "%m.speechtotext.startListening();", 0xFFAD1457),
		d("nbStStop", " ", "%m.speechtotext.stopListening();", 0xFFAD1457),
		d("nbStIsListening", "b", "%m.speechtotext.isListening()", 0xFFAD1457),
		d("nbStResult", "s", "com.nexusteam.blacklogics.BlockRuntime.speechResult(%m.speechtotext)", 0xFFAD1457),
		d("nbStLanguage", " ", "%m.speechtotext.setLanguage(java.util.Locale.forLanguageTag(%s));", 0xFFAD1457),
	};

	/** Bluetooth — 7 blocks */
	private static final Def[] G31 = new Def[] {
		d("nbBtEnable", " ", "com.nexusteam.blacklogics.BlockRuntime.enableBluetooth(%m.bluetoothconnect);", 0xFF3949AB),
		d("nbBtIsEnabled", "b", "com.nexusteam.blacklogics.BlockRuntime.isBluetoothOn(%m.bluetoothconnect)", 0xFF3949AB),
		d("nbBtDevices", "s", "com.nexusteam.blacklogics.BlockRuntime.pairedDevices(%m.bluetoothconnect)", 0xFF3949AB),
		d("nbBtDisable", " ", "com.nexusteam.blacklogics.BlockRuntime.disableBluetooth(%m.bluetoothconnect);", 0xFF3949AB),
		d("nbBtDiscoverable", "b", "com.nexusteam.blacklogics.BlockRuntime.isDiscoverable(%m.bluetoothconnect)", 0xFF3949AB),
		d("nbBtStartDiscovery", " ", "com.nexusteam.blacklogics.BlockRuntime.startDiscovery(%m.bluetoothconnect);", 0xFF3949AB),
		d("nbBtBondedCount", "d", "com.nexusteam.blacklogics.BlockRuntime.bondedCount(%m.bluetoothconnect)", 0xFF3949AB),
	};

	/** Location — 6 blocks */
	private static final Def[] G32 = new Def[] {
		d("nbLcLast", "s", "com.nexusteam.blacklogics.BlockRuntime.lastLocation(%m.locationmanager)", 0xFF2E7D32),
		d("nbLcRequest", " ", "com.nexusteam.blacklogics.BlockRuntime.requestLocation(%m.locationmanager, %m.activity);", 0xFF2E7D32),
		d("nbLcStop", " ", "com.nexusteam.blacklogics.BlockRuntime.stopLocation(%m.locationmanager);", 0xFF2E7D32),
		d("nbLcLatitude", "d", "com.nexusteam.blacklogics.BlockRuntime.latitude(%m.locationmanager)", 0xFF2E7D32),
		d("nbLcLongitude", "d", "com.nexusteam.blacklogics.BlockRuntime.longitude(%m.locationmanager)", 0xFF2E7D32),
		d("nbLcAccuracy", "d", "com.nexusteam.blacklogics.BlockRuntime.accuracy(%m.locationmanager)", 0xFF2E7D32),
	};

	/** Progress Dialog — 11 blocks */
	private static final Def[] G33 = new Def[] {
		d("nbPgShow", " ", "%m.progressdialog.show();", 0xFFEF6C00),
		d("nbPgHide", " ", "%m.progressdialog.dismiss();", 0xFFEF6C00),
		d("nbPgMessage", " ", "%m.progressdialog.setMessage(%s);", 0xFFEF6C00),
		d("nbPgIsShowing", "b", "%m.progressdialog.isShowing()", 0xFFEF6C00),
		d("nbPgSetTitle", " ", "%m.progressdialog.setTitle(%s);", 0xFFEF6C00),
		d("nbPgSetProgress", " ", "%m.progressdialog.setProgress((int)%d);", 0xFFEF6C00),
		d("nbPgSetMax", " ", "%m.progressdialog.setMax((int)%d);", 0xFFEF6C00),
		d("nbPgSetIndeterminate", " ", "%m.progressdialog.setIndeterminate(%b);", 0xFFEF6C00),
		d("nbPgSetCancelable", " ", "%m.progressdialog.setCancelable(%b);", 0xFFEF6C00),
		d("nbPgSetCanceledOnTouch", " ", "%m.progressdialog.setCanceledOnTouchOutside(%b);", 0xFFEF6C00),
		d("nbPgSetStyle", " ", "%m.progressdialog.setProgressStyle((int)%d);", 0xFFEF6C00),
	};

	/** Date & Time Picker — 7 blocks */
	private static final Def[] G34 = new Def[] {
		d("nbDpShow", " ", "new android.app.DatePickerDialog(%m.activity, null, 2024, 0, 1).show();", 0xFF00897B),
		d("nbDpSelected", "d", "com.nexusteam.blacklogics.BlockRuntime.pickedDate(%m.datepickerdialog)", 0xFF00897B),
		d("nbTpShow", " ", "new android.app.TimePickerDialog(%m.activity, null, 12, 0, true).show();", 0xFF00897B),
		d("nbTpSelected", "d", "com.nexusteam.blacklogics.BlockRuntime.pickedTime(%m.timepickerdialog)", 0xFF00897B),
		d("nbDpSetMinDate", " ", "%m.datepickerdialog.getDatePicker().setMinDate((long)%d);", 0xFF00897B),
		d("nbDpDismiss", " ", "%m.datepickerdialog.dismiss();", 0xFF00897B),
		d("nbTpDismiss", " ", "%m.timepickerdialog.dismiss();", 0xFF00897B),
	};

	/** Notification — 4 blocks */
	private static final Def[] G35 = new Def[] {
		d("nbNtShow", " ", "com.nexusteam.blacklogics.BlockRuntime.notify(%m.activity, %s, %s);", 0xFFD81B60),
		d("nbNtChannel", " ", "com.nexusteam.blacklogics.BlockRuntime.notificationChannel(%m.activity, %s);", 0xFFD81B60),
		d("nbNtCancel", " ", "((android.app.NotificationManager) %m.activity.getSystemService(android.content.Context.NOTIFICATION_SERVICE)).cancelAll();", 0xFFD81B60),
		d("nbNtCancelOne", " ", "((android.app.NotificationManager) %m.activity.getSystemService(android.content.Context.NOTIFICATION_SERVICE)).cancel((int)%d);", 0xFFD81B60),
	};

	/** Fragment Adapter — 5 blocks */
	private static final Def[] G36 = new Def[] {
		d("nbFaSetAdapter", " ", "%m.recyclerview.setAdapter(%m.fragmentAdapter);", 0xFF5E35B1),
		d("nbFaNotify", " ", "%m.fragmentAdapter.notifyDataSetChanged();", 0xFF5E35B1),
		d("nbFaCount", "d", "%m.fragmentAdapter.getItemCount()", 0xFF5E35B1),
		d("nbFaItemAt", "s", "com.nexusteam.blacklogics.BlockRuntime.adapterItem(%m.fragmentAdapter, (int)%d)", 0xFF5E35B1),
		d("nbFaClear", " ", "com.nexusteam.blacklogics.BlockRuntime.adapterClear(%m.fragmentAdapter);", 0xFF5E35B1),
	};

	/** Cloud Messaging — 4 blocks */
	private static final Def[] G37 = new Def[] {
		d("nbFcToken", "s", "com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken().getResult()", 0xFFFF6F00),
		d("nbFcSubscribe", " ", "com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic(%s);", 0xFFFF6F00),
		d("nbFcUnsubscribe", " ", "com.google.firebase.messaging.FirebaseMessaging.getInstance().unsubscribeFromTopic(%s);", 0xFFFF6F00),
		d("nbFcAutoInit", " ", "com.google.firebase.messaging.FirebaseMessaging.getInstance().setAutoInitEnabled(%b);", 0xFFFF6F00),
	};

	/** Google Login — 4 blocks */
	private static final Def[] G38 = new Def[] {
		d("nbGlSignIn", " ", "com.nexusteam.blacklogics.BlockRuntime.googleSignIn(%m.activity, (int)%d);", 0xFF1976D2),
		d("nbGlSignOut", " ", "com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(%m.activity, com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).signOut();", 0xFF1976D2),
		d("nbGlRevoke", " ", "com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(%m.activity, com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).revokeAccess();", 0xFF1976D2),
		d("nbGlLastAccount", "s", "com.nexusteam.blacklogics.BlockRuntime.lastGoogleAccount(%m.activity)", 0xFF1976D2),
	};

	/** Async Task — 4 blocks */
	private static final Def[] G39 = new Def[] {
		d("nbAtRun", "c", "com.nexusteam.blacklogics.BlockRuntime.runInBackground(new Runnable() { public void run() { %s } });", 0xFF546E7A),
		d("nbAtResult", "s", "com.nexusteam.blacklogics.BlockRuntime.asyncResult(%s)", 0xFF546E7A),
		d("nbAtCancel", " ", "com.nexusteam.blacklogics.BlockRuntime.cancelAsync(%s);", 0xFF546E7A),
		d("nbAtIsRunning", "b", "com.nexusteam.blacklogics.BlockRuntime.asyncRunning(%s)", 0xFF546E7A),
	};

	/** Text tools — 45 blocks */
	private static final Def[] G40 = new Def[] {
		d("nbTxRegexMatch", "b", "java.util.regex.Pattern.compile(%s).matcher(%s).find()", 0xFF1565C0),
		d("nbTxRegexExtract", "s", "com.nexusteam.blacklogics.BlockRuntime.regexExtract(%s, %s)", 0xFF1565C0),
		d("nbTxRegexAll", "s", "com.nexusteam.blacklogics.BlockRuntime.regexAll(%s, %s)", 0xFF1565C0),
		d("nbTxRemoveRegex", "s", "%s.replaceAll(%s, \"\")", 0xFF1565C0),
		d("nbTxEscapeRegex", "s", "java.util.regex.Pattern.quote(%s)", 0xFF1565C0),
		d("nbTxSnakeCase", "s", "com.nexusteam.blacklogics.BlockRuntime.snakeCase(%s)", 0xFF1565C0),
		d("nbTxCamelCase", "s", "com.nexusteam.blacklogics.BlockRuntime.camelCase(%s)", 0xFF1565C0),
		d("nbTxKebabCase", "s", "com.nexusteam.blacklogics.BlockRuntime.kebabCase(%s)", 0xFF1565C0),
		d("nbTxTitleCase", "s", "com.nexusteam.blacklogics.BlockRuntime.titleCase(%s)", 0xFF1565C0),
		d("nbTxCountWords", "d", "com.nexusteam.blacklogics.BlockRuntime.countWords(%s)", 0xFF1565C0),
		d("nbTxCountChar", "d", "com.nexusteam.blacklogics.BlockRuntime.countChar(%s, %s)", 0xFF1565C0),
		d("nbTxCountLines", "d", "%s.split(\"\\n\").length", 0xFF1565C0),
		d("nbTxFirstLine", "s", "%s.split(\"\\n\")[0]", 0xFF1565C0),
		d("nbTxLastLine", "s", "com.nexusteam.blacklogics.BlockRuntime.lastLine(%s)", 0xFF1565C0),
		d("nbTxTruncate", "s", "com.nexusteam.blacklogics.BlockRuntime.truncate(%s, (int)%d)", 0xFF1565C0),
		d("nbTxEllipsis", "s", "com.nexusteam.blacklogics.BlockRuntime.ellipsis(%s, (int)%d)", 0xFF1565C0),
		d("nbTxMaskEmail", "s", "com.nexusteam.blacklogics.BlockRuntime.maskEmail(%s)", 0xFF1565C0),
		d("nbTxMaskPhone", "s", "com.nexusteam.blacklogics.BlockRuntime.maskPhone(%s)", 0xFF1565C0),
		d("nbTxInitials", "s", "com.nexusteam.blacklogics.BlockRuntime.initials(%s)", 0xFF1565C0),
		d("nbTxWrapText", "s", "com.nexusteam.blacklogics.BlockRuntime.wrap(%s, (int)%d)", 0xFF1565C0),
		d("nbTxRemoveDiacritics", "s", "java.text.Normalizer.normalize(%s, java.text.Normalizer.Form.NFD).replaceAll(\"\\\\p{M}\", \"\")", 0xFF1565C0),
		d("nbTxAsciiOnly", "s", "%s.replaceAll(\"[^\\\\x00-\\\\x7F]\", \"\")", 0xFF1565C0),
		d("nbTxNormalizeSpace", "s", "%s.trim().replaceAll(\"\\\\s+\", \" \")", 0xFF1565C0),
		d("nbTxCompareNatural", "d", "com.nexusteam.blacklogics.BlockRuntime.naturalCompare(%s, %s)", 0xFF1565C0),
		d("nbTxSimilarity", "d", "com.nexusteam.blacklogics.BlockRuntime.similarity(%s, %s)", 0xFF1565C0),
		d("nbTxLevenshtein", "d", "com.nexusteam.blacklogics.BlockRuntime.levenshtein(%s, %s)", 0xFF1565C0),
		d("nbTxCommonPrefix", "s", "com.nexusteam.blacklogics.BlockRuntime.commonPrefix(%s, %s)", 0xFF1565C0),
		d("nbTxContainsAny", "b", "com.nexusteam.blacklogics.BlockRuntime.containsAny(%s, new String[] { %s, %s })", 0xFF1565C0),
		d("nbTxStartsAny", "b", "com.nexusteam.blacklogics.BlockRuntime.startsAny(%s, new String[] { %s, %s })", 0xFF1565C0),
		d("nbTxReverseWords", "s", "com.nexusteam.blacklogics.BlockRuntime.reverseWords(%s)", 0xFF1565C0),
		d("nbTxShuffleChars", "s", "com.nexusteam.blacklogics.BlockRuntime.shuffleChars(%s)", 0xFF1565C0),
		d("nbTxSoundex", "s", "com.nexusteam.blacklogics.BlockRuntime.soundex(%s)", 0xFF1565C0),
		d("nbTxToRoman", "s", "com.nexusteam.blacklogics.BlockRuntime.toRoman((int)%d)", 0xFF1565C0),
		d("nbTxFromRoman", "d", "com.nexusteam.blacklogics.BlockRuntime.fromRoman(%s)", 0xFF1565C0),
		d("nbTxBinaryToText", "s", "com.nexusteam.blacklogics.BlockRuntime.binaryToText(%s)", 0xFF1565C0),
		d("nbTxTextToBinary", "s", "com.nexusteam.blacklogics.BlockRuntime.textToBinary(%s)", 0xFF1565C0),
		d("nbTxRot13", "s", "com.nexusteam.blacklogics.BlockRuntime.rot13(%s)", 0xFF1565C0),
		d("nbTxCharAt", "s", "String.valueOf(%s.charAt((int)%d))", 0xFF1565C0),
		d("nbTxCharCode", "d", "((int) %s.charAt((int)%d))", 0xFF1565C0),
		d("nbTxFromCharCode", "s", "String.valueOf((char)(int)%d)", 0xFF1565C0),
		d("nbTxJoinLines", "s", "android.text.TextUtils.join(\"\\n\", %s)", 0xFF1565C0),
		d("nbTxStripHtml", "s", "android.text.Html.fromHtml(%s).toString()", 0xFF1565C0),
		d("nbTxToHtml", "s", "android.text.Html.toHtml(android.text.SpannableString.valueOf(%s))", 0xFF1565C0),
		d("nbTxIsPalindrome", "b", "com.nexusteam.blacklogics.BlockRuntime.isPalindrome(%s)", 0xFF1565C0),
		d("nbTxAnagram", "b", "com.nexusteam.blacklogics.BlockRuntime.isAnagram(%s, %s)", 0xFF1565C0),
	};

	/** Async & Android — 84 blocks */
	private static final Def[] G41 = new Def[] {
		d("nbLxAddIfMissing", " ", "com.nexusteam.blacklogics.BlockRuntime.addIfMissing(%m.list, %s);", 0xFF00838F),
		d("nbLxRemoveAll", " ", "%m.list.removeAll(%m.list);", 0xFF00838F),
		d("nbLxRetainAll", " ", "%m.list.retainAll(%m.list);", 0xFF00838F),
		d("nbLxSwap", " ", "java.util.Collections.swap(%m.list, (int)%d, (int)%d);", 0xFF00838F),
		d("nbLxRotate", " ", "java.util.Collections.rotate(%m.list, (int)%d);", 0xFF00838F),
		d("nbLxFill", " ", "java.util.Collections.fill(%m.list, %s);", 0xFF00838F),
		d("nbLxIndexOfLast", "d", "%m.list.lastIndexOf(%s)", 0xFF00838F),
		d("nbLxAnyMatch", "b", "com.nexusteam.blacklogics.BlockRuntime.anyMatch(%m.list, %s)", 0xFF00838F),
		d("nbLxAllMatch", "b", "com.nexusteam.blacklogics.BlockRuntime.allMatch(%m.list, %s)", 0xFF00838F),
		d("nbLxFilter", "s", "com.nexusteam.blacklogics.BlockRuntime.filter(%m.list, %s)", 0xFF00838F),
		d("nbLxMapJoin", "s", "com.nexusteam.blacklogics.BlockRuntime.joinWith(%m.varMap, %s)", 0xFF00838F),
		d("nbLxToList", "s", "new java.util.ArrayList<String>(java.util.Arrays.asList(%s))", 0xFF00838F),
		d("nbLxSplitToList", "s", "new java.util.ArrayList<String>(java.util.Arrays.asList(%s.split(%s)))", 0xFF00838F),
		d("nbLxCountIf", "d", "com.nexusteam.blacklogics.BlockRuntime.countIf(%m.list, %s)", 0xFF00838F),
		d("nbLxGroupBy", "s", "com.nexusteam.blacklogics.BlockRuntime.groupBy(%m.list, (int)%d)", 0xFF00838F),
		d("nbLxSlice", "s", "com.nexusteam.blacklogics.BlockRuntime.slice(%m.list, (int)%d, (int)%d)", 0xFF00838F),
		d("nbLxChunk", "s", "com.nexusteam.blacklogics.BlockRuntime.chunk(%m.list, (int)%d)", 0xFF00838F),
		d("nbLxRemoveDuplicates", "s", "com.nexusteam.blacklogics.BlockRuntime.distinctList(%m.list)", 0xFF00838F),
		d("nbLxSortDesc", " ", "java.util.Collections.sort(%m.list, java.util.Collections.reverseOrder());", 0xFF00838F),
		d("nbLxSortByLength", " ", "java.util.Collections.sort(%m.list, new java.util.Comparator<String>() { public int compare(String a, String b) { return a.length() - b.length(); } });", 0xFF00838F),
		d("nbLxFirstN", "s", "com.nexusteam.blacklogics.BlockRuntime.firstN(%m.list, (int)%d)", 0xFF00838F),
		d("nbLxLastN", "s", "com.nexusteam.blacklogics.BlockRuntime.lastN(%m.list, (int)%d)", 0xFF00838F),
		d("nbLxTotal", "d", "com.nexusteam.blacklogics.BlockRuntime.listSum(%m.list)", 0xFF00838F),
		d("nbLxMostFrequent", "s", "com.nexusteam.blacklogics.BlockRuntime.mostFrequent(%m.list)", 0xFF00838F),
		d("nbLxLeastFrequent", "s", "com.nexusteam.blacklogics.BlockRuntime.leastFrequent(%m.list)", 0xFF00838F),
		d("nbLxMapToKeys", "s", "com.nexusteam.blacklogics.BlockRuntime.mapKeys(%m.varMap)", 0xFF00838F),
		d("nbLxMapToValues", "s", "com.nexusteam.blacklogics.BlockRuntime.mapValues(%m.varMap)", 0xFF00838F),
		d("nbLxMapSizeOf", "d", "com.nexusteam.blacklogics.BlockRuntime.mapSize(%m.varMap)", 0xFF00838F),
		d("nbLxStateGet", "s", "com.nexusteam.blacklogics.BlockRuntime.stateGet(%s, %s)", 0xFF00838F),
		d("nbLxStateSet", " ", "com.nexusteam.blacklogics.BlockRuntime.stateSet(%s, %s, %s);", 0xFF00838F),
		d("nbLxFlagOn", "b", "com.nexusteam.blacklogics.BlockRuntime.flag(%s, %s, true)", 0xFF00838F),
		d("nbLxFlagSet", " ", "com.nexusteam.blacklogics.BlockRuntime.flagSet(%s, %s, %s);", 0xFF00838F),
		d("nbLxTimestamp", "d", "com.nexusteam.blacklogics.BlockRuntime.nowStamp()", 0xFF00838F),
		d("nbLxElapsedSince", "d", "(System.currentTimeMillis() - (long)%d)", 0xFF00838F),
		d("nbLxStartTimer", " ", "com.nexusteam.blacklogics.BlockRuntime.timerStart(%s);", 0xFF00838F),
		d("nbLxStopTimer", "d", "com.nexusteam.blacklogics.BlockRuntime.timerStop(%s)", 0xFF00838F),
		d("nbLxUniqueId", "s", "java.util.UUID.randomUUID().toString()", 0xFF00838F),
		d("nbLxShortId", "s", "java.util.UUID.randomUUID().toString().substring(0, 8)", 0xFF00838F),
		d("nbLxRetry", " ", "com.nexusteam.blacklogics.BlockRuntime.retry(%s, (int)%d);", 0xFF00838F),
		d("nbLxDebounce", "b", "com.nexusteam.blacklogics.BlockRuntime.debounce(%s, (long)%d)", 0xFF00838F),
		d("nbLxThrottleReset", " ", "com.nexusteam.blacklogics.BlockRuntime.throttleReset(%s);", 0xFF00838F),
		d("nbLxCachePut", " ", "com.nexusteam.blacklogics.BlockRuntime.cachePut(%s, %s);", 0xFF00838F),
		d("nbLxCacheGet", "s", "com.nexusteam.blacklogics.BlockRuntime.cacheGet(%s)", 0xFF00838F),
		d("nbLxCacheClear", " ", "com.nexusteam.blacklogics.BlockRuntime.cacheClear();", 0xFF00838F),
		d("nbLxRunOnce", "b", "com.nexusteam.blacklogics.BlockRuntime.runOnce(%s)", 0xFF00838F),
		d("nbLxSleep", " ", "try { Thread.sleep((long)%d); } catch (Exception ignore) {}", 0xFF00838F),
		d("nbLxThread", " ", "new Thread(new Runnable() { public void run() { %s } }).start();", 0xFF00838F),
		d("nbLxAsyncResult", "s", "com.nexusteam.blacklogics.BlockRuntime.asyncResult(%s)", 0xFF00838F),
		d("nbLxLogWarn", " ", "android.util.Log.w(\"BlackLogics\", String.valueOf(%s));", 0xFF00838F),
		d("nbLxLogError", " ", "android.util.Log.e(\"BlackLogics\", String.valueOf(%s));", 0xFF00838F),
		d("nbLxTry", "b", "com.nexusteam.blacklogics.Nb.tryCall(%s)", 0xFF00838F),
		d("nbLxSafeValue", "s", "com.nexusteam.blacklogics.BlockRuntime.safe(%s)", 0xFF00838F),
		d("nbLxProgress", " ", "com.nexusteam.blacklogics.BlockRuntime.progress(%s, (int)%d);", 0xFF00838F),
		d("nbLxProgressDone", " ", "com.nexusteam.blacklogics.BlockRuntime.progressDone(%s);", 0xFF00838F),
		d("nbLxConfirm", "b", "com.nexusteam.blacklogics.BlockRuntime.confirm(%s)", 0xFF00838F),
		d("nbLxInput", "s", "com.nexusteam.blacklogics.BlockRuntime.input(%m.activity, %s)", 0xFF00838F),
		d("nbLxNotify", " ", "com.nexusteam.blacklogics.BlockRuntime.notify(%m.activity, %s, %s);", 0xFF00838F),
		d("nbLxPermission", "b", "com.nexusteam.blacklogics.BlockRuntime.hasPermission(%m.activity, %s)", 0xFF00838F),
		d("nbLxAskPermission", " ", "com.nexusteam.blacklogics.BlockRuntime.askPermission(%m.activity, %s, (int)%d);", 0xFF00838F),
		d("nbLxService", "s", "%m.activity.getSystemService(%s)", 0xFF00838F),
		d("nbLxStartService", " ", "com.nexusteam.blacklogics.BlockRuntime.startService(%m.activity, %s);", 0xFF00838F),
		d("nbLxStopService", " ", "com.nexusteam.blacklogics.BlockRuntime.stopService(%m.activity, %s);", 0xFF00838F),
		d("nbLxBroadcast", " ", "%m.activity.sendBroadcast(new android.content.Intent(%s));", 0xFF00838F),
		d("nbLxReceiver", " ", "%m.activity.registerReceiver(%s, new android.content.IntentFilter(%s));", 0xFF00838F),
		d("nbLxSms", " ", "android.telephony.SmsManager.getDefault().sendTextMessage(%s, null, %s, null, null);", 0xFF00838F),
		d("nbLxCall", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_CALL, android.net.Uri.parse(\"tel:\" + %s)));", 0xFF00838F),
		d("nbLxEmail", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse(\"mailto:\" + %s)));", 0xFF00838F),
		d("nbLxMapOpen", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(\"geo:0,0?q=\" + %s)));", 0xFF00838F),
		d("nbLxAppInfo", " ", "com.nexusteam.blacklogics.BlockRuntime.openAppSettings(%m.activity);", 0xFF00838F),
		d("nbLxWifiSettings", " ", "%m.activity.startActivity(new android.content.Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));", 0xFF00838F),
		d("nbLxBluetoothSettings", " ", "%m.activity.startActivity(new android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));", 0xFF00838F),
		d("nbLxDatePicker", " ", "new android.app.DatePickerDialog(%m.activity, null, new java.util.GregorianCalendar().get(java.util.Calendar.YEAR), new java.util.GregorianCalendar().get(java.util.Calendar.MONTH), new java.util.GregorianCalendar().get(java.util.Calendar.DAY_OF_MONTH)).show();", 0xFF00838F),
		d("nbLxTimePicker", " ", "new android.app.TimePickerDialog(%m.activity, null, new java.util.GregorianCalendar().get(java.util.Calendar.HOUR_OF_DAY), new java.util.GregorianCalendar().get(java.util.Calendar.MINUTE), true).show();", 0xFF00838F),
		d("nbLxVibratePattern", " ", "((android.os.Vibrator) %m.activity.getSystemService(android.content.Context.VIBRATOR_SERVICE)).vibrate(new long[] { 0, 200, 100, 200 }, -1);", 0xFF00838F),
		d("nbLxBeep", " ", "new android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 100).startTone(android.media.ToneGenerator.TONE_PROP_BEEP, (int)%d);", 0xFF00838F),
		d("nbLxFlashLight", " ", "((android.hardware.camera2.CameraManager) %m.activity.getSystemService(android.content.Context.CAMERA_SERVICE)).setTorchMode(\"0\", %b);", 0xFF00838F),
		d("nbLxVolume", "d", "((android.media.AudioManager) %m.activity.getSystemService(android.content.Context.AUDIO_SERVICE)).getStreamVolume(android.media.AudioManager.STREAM_MUSIC)", 0xFF00838F),
		d("nbLxSetVolume", " ", "((android.media.AudioManager) %m.activity.getSystemService(android.content.Context.AUDIO_SERVICE)).setStreamVolume(android.media.AudioManager.STREAM_MUSIC, (int)%d, 0);", 0xFF00838F),
		d("nbLxBrightness", "d", "%m.activity.getWindow().getAttributes().screenBrightness", 0xFF00838F),
		d("nbLxSetBrightness", " ", "com.nexusteam.blacklogics.BlockRuntime.setBrightness(%m.activity, (float)%d);", 0xFF00838F),
		d("nbLxScreenOn", " ", "%m.activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);", 0xFF00838F),
		d("nbLxFullScreen", " ", "%m.activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);", 0xFF00838F),
		d("nbLxStatusBar", " ", "%m.activity.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);", 0xFF00838F),
		d("nbLxExit", " ", "%m.activity.finishAffinity();", 0xFF00838F),
	};

	/** Date, File & UI+ — 72 blocks */
	private static final Def[] G42 = new Def[] {
		d("nbExDateFormatList", "s", "com.nexusteam.blacklogics.BlockRuntime.dateFormatList()", 0xFF5D4037),
		d("nbExDayName", "s", "new java.text.SimpleDateFormat(\"EEEE\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExMonthName", "s", "new java.text.SimpleDateFormat(\"MMMM\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExIsWeekend", "b", "com.nexusteam.blacklogics.BlockRuntime.isWeekend((long)%d)", 0xFF5D4037),
		d("nbExStartOfDay", "d", "com.nexusteam.blacklogics.BlockRuntime.startOfDay((long)%d)", 0xFF5D4037),
		d("nbExEndOfDay", "d", "com.nexusteam.blacklogics.BlockRuntime.endOfDay((long)%d)", 0xFF5D4037),
		d("nbExAgeFromDob", "d", "com.nexusteam.blacklogics.BlockRuntime.ageFrom((long)%d)", 0xFF5D4037),
		d("nbExParseDate", "d", "com.nexusteam.blacklogics.BlockRuntime.parseDate(%s, %s)", 0xFF5D4037),
		d("nbExSameDay", "b", "com.nexusteam.blacklogics.BlockRuntime.sameDay((long)%d, (long)%d)", 0xFF5D4037),
		d("nbExNextWeekday", "d", "com.nexusteam.blacklogics.BlockRuntime.nextWeekday((long)%d)", 0xFF5D4037),
		d("nbExMonthDays", "d", "com.nexusteam.blacklogics.BlockRuntime.monthDays((int)%d, (int)%d)", 0xFF5D4037),
		d("nbExIsLeapYear", "b", "com.nexusteam.blacklogics.BlockRuntime.isLeapYear((int)%d)", 0xFF5D4037),
		d("nbExWeekOfYear", "d", "com.nexusteam.blacklogics.BlockRuntime.weekOfYear((long)%d)", 0xFF5D4037),
		d("nbExQuarter", "d", "com.nexusteam.blacklogics.BlockRuntime.quarter((long)%d)", 0xFF5D4037),
		d("nbExToIso", "s", "new java.text.SimpleDateFormat(\"yyyy-MM-dd'T'HH:mm:ss\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExTimeAgoShort", "s", "com.nexusteam.blacklogics.BlockRuntime.timeAgoShort((long)%d)", 0xFF5D4037),
		d("nbExFileReadLines", "s", "com.nexusteam.blacklogics.BlockRuntime.readLines(%s)", 0xFF5D4037),
		d("nbExFileAppend", " ", "com.nexusteam.blacklogics.BlockRuntime.appendText(%s, %s);", 0xFF5D4037),
		d("nbExFileWriteLines", " ", "com.nexusteam.blacklogics.BlockRuntime.writeLines(%s, %s);", 0xFF5D4037),
		d("nbExFileSearch", "s", "com.nexusteam.blacklogics.BlockRuntime.searchInFile(%s, %s)", 0xFF5D4037),
		d("nbExFileReplace", " ", "com.nexusteam.blacklogics.BlockRuntime.replaceInFile(%s, %s, %s);", 0xFF5D4037),
		d("nbExFileCount", "d", "com.nexusteam.blacklogics.BlockRuntime.countFiles(%s)", 0xFF5D4037),
		d("nbExFileNewest", "s", "com.nexusteam.blacklogics.BlockRuntime.newestFile(%s)", 0xFF5D4037),
		d("nbExFileIsText", "b", "com.nexusteam.blacklogics.BlockRuntime.isTextFile(%s)", 0xFF5D4037),
		d("nbExFileZip", " ", "com.nexusteam.blacklogics.BlockRuntime.zipFolder(%s, %s);", 0xFF5D4037),
		d("nbExFileUnzip", " ", "com.nexusteam.blacklogics.BlockRuntime.unzip(%s, %s);", 0xFF5D4037),
		d("nbExAssetRead", "s", "com.nexusteam.blacklogics.BlockRuntime.readAsset(%s, %s)", 0xFF5D4037),
		d("nbExUiSetTextColorRes", " ", "com.nexusteam.blacklogics.BlockRuntime.setTextColorRes(%m.view, %m.color);", 0xFF5D4037),
		d("nbExUiBgResource", " ", "%m.view.setBackgroundResource(%m.resource);", 0xFF5D4037),
		d("nbExUiRoundedBg", " ", "com.nexusteam.blacklogics.BlockRuntime.roundedBg(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiBorder", " ", "com.nexusteam.blacklogics.BlockRuntime.border(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiGradient", " ", "com.nexusteam.blacklogics.BlockRuntime.gradientBg2(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiShadow", " ", "%m.view.setElevation((float)%d);", 0xFF5D4037),
		d("nbExUiMinWidth", " ", "%m.view.setMinimumWidth((int)%d);", 0xFF5D4037),
		d("nbExUiLayoutParams", " ", "com.nexusteam.blacklogics.BlockRuntime.sizeOf(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiMargin", " ", "com.nexusteam.blacklogics.BlockRuntime.marginZero(%m.view);", 0xFF5D4037),
		d("nbExUiCenterInParent", " ", "((android.widget.RelativeLayout.LayoutParams) %m.view.getLayoutParams()).addRule(android.widget.RelativeLayout.CENTER_IN_PARENT);", 0xFF5D4037),
		d("nbExUiAddView", " ", "((android.view.ViewGroup) %m.view).addView(%m.view);", 0xFF5D4037),
		d("nbExUiAddViewAt", " ", "((android.view.ViewGroup) %m.view).addView(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiRemoveAll", " ", "((android.view.ViewGroup) %m.view).removeAllViews();", 0xFF5D4037),
		d("nbExUiChildCount", "d", "((android.view.ViewGroup) %m.view).getChildCount()", 0xFF5D4037),
		d("nbExUiChildAt", "s", "String.valueOf(((android.view.ViewGroup) %m.view).getChildAt((int)%d))", 0xFF5D4037),
		d("nbExUiFindById", "s", "String.valueOf(%m.view.findViewById(%s))", 0xFF5D4037),
		d("nbExUiToastShort", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_SHORT).show();", 0xFF5D4037),
		d("nbExUiToastLong", " ", "android.widget.Toast.makeText(%m.activity, %s, android.widget.Toast.LENGTH_LONG).show();", 0xFF5D4037),
		d("nbExUiCopyText", " ", "((android.widget.TextView) %m.textview).setTextIsSelectable(true);", 0xFF5D4037),
		d("nbExUiMarquee", " ", "com.nexusteam.blacklogics.BlockRuntime.marquee(%m.view);", 0xFF5D4037),
		d("nbExUiMaxLines", " ", "((android.widget.TextView) %m.textview).setMaxLines((int)%d);", 0xFF5D4037),
		d("nbExUiInputType", " ", "((android.widget.EditText) %m.edittext).setInputType((int)%d);", 0xFF5D4037),
		d("nbExUiClearText", " ", "((android.widget.EditText) %m.edittext).setText(\"\");", 0xFF5D4037),
		d("nbExUiSelectAllText", " ", "((android.widget.EditText) %m.edittext).selectAll();", 0xFF5D4037),
		d("nbExUiScrollBottom", " ", "((android.widget.ScrollView) %m.view).fullScroll(android.view.View.FOCUS_DOWN);", 0xFF5D4037),
		d("nbExUiScrollTop", " ", "((android.widget.ScrollView) %m.view).fullScroll(android.view.View.FOCUS_UP);", 0xFF5D4037),
		d("nbExUiListScrollTo", " ", "%m.recyclerview.scrollToPosition((int)%d);", 0xFF5D4037),
		d("nbExUiListRefresh", " ", "%m.recyclerview.getAdapter().notifyDataSetChanged();", 0xFF5D4037),
		d("nbExUiPagerNext", " ", "com.nexusteam.blacklogics.BlockRuntime.pagerNext(%m.viewpager2);", 0xFF5D4037),
		d("nbExUiPagerPrev", " ", "com.nexusteam.blacklogics.BlockRuntime.pagerPrev(%m.viewpager2);", 0xFF5D4037),
		d("nbExUiPagerGo", " ", "%m.viewpager2.setCurrentItem((int)%d);", 0xFF5D4037),
		d("nbExUiTabSelect", " ", "%m.tablayout.getTabAt((int)%d).select();", 0xFF5D4037),
		d("nbExUiCheckboxSet", " ", "%m.checkbox.setChecked(%b);", 0xFF5D4037),
		d("nbExUiCheckboxGet", "b", "%m.checkbox.isChecked()", 0xFF5D4037),
		d("nbExUiProgressSet", " ", "%m.progressbar.setProgress((int)%d);", 0xFF5D4037),
		d("nbExUiProgressMax", " ", "%m.progressbar.setMax((int)%d);", 0xFF5D4037),
		d("nbExUiImageRes", " ", "%m.imageview.setImageResource(%m.resource);", 0xFF5D4037),
		d("nbExUiImageUrl", " ", "com.nexusteam.blacklogics.BlockRuntime.loadImage(%m.imageview, %s);", 0xFF5D4037),
		d("nbExUiCircleImage", " ", "com.nexusteam.blacklogics.BlockRuntime.circleImage(%m.imageview, %s);", 0xFF5D4037),
		d("nbExUiAnimate", " ", "%m.view.animate().alpha((float)%d).setDuration((long)%d).start();", 0xFF5D4037),
		d("nbExUiShake", " ", "com.nexusteam.blacklogics.BlockRuntime.shake(%m.view);", 0xFF5D4037),
		d("nbExUiFlash", " ", "com.nexusteam.blacklogics.BlockRuntime.flash(%m.view);", 0xFF5D4037),
		d("nbExUiSlideIn", " ", "com.nexusteam.blacklogics.BlockRuntime.slideIn(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiSlideOut", " ", "com.nexusteam.blacklogics.BlockRuntime.slideOut(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiRipple", " ", "com.nexusteam.blacklogics.BlockRuntime.ripple(%m.view);", 0xFF5D4037),
	};

	/** Final tools — 5 blocks */
	private static final Def[] G43 = new Def[] {
		d("nbNumIsDivisible", "b", "((long)%d % (long)%d == 0)", 0xFF37474F),
		d("nbTxtTrimAll", "s", "%s.replaceAll(\"\\\\s+\", \"\")", 0xFF37474F),
		d("nbListSizeOf", "d", "%m.list.size()", 0xFF37474F),
		d("nbMapKeyAt", "s", "String.valueOf(new java.util.ArrayList<Object>(%m.varMap.keySet()).get((int)%d))", 0xFF37474F),
		d("nbUiTextLength", "d", "String.valueOf(((android.widget.TextView) %m.textview).getText()).length()", 0xFF37474F),
	};

	/** Control — 10 blocks */
	private static final Def[] G44 = new Def[] {
		d("nbCtIf", "c", "if (%b) { %s }", 0xFFE65100),
		d("nbCtRepeat", "c", "for (int _i = 0; _i < (int)%d; _i++) { %s }", 0xFFE65100),
		d("nbCtWhile", "c", "while (%b) { %s }", 0xFFE65100),
		d("nbCtTry", "c", "try { %s } catch (Exception _e) { }", 0xFFE65100),
		d("nbCtThread", "c", "com.nexusteam.blacklogics.BlockRuntime.runInBackground(new Runnable() { public void run() { %s } });", 0xFFE65100),
		d("nbCtOnUi", "c", "com.nexusteam.blacklogics.BlockRuntime.runOnUi(%m.activity, new Runnable() { public void run() { %s } });", 0xFFE65100),
		d("nbCtDelay", "c", "com.nexusteam.blacklogics.BlockRuntime.delayRun(%d, new Runnable() { public void run() { %s } });", 0xFFE65100),
		d("nbCtIfElse", "e", "if (%b) { %s } else { %s }", 0xFFE65100),
		d("nbCtTryCatch", "e", "try { %s } catch (Exception _e) { %s }", 0xFFE65100),
		d("nbCtIfNot", "c", "if (!(%b)) { %s }", 0xFFE65100),
	};

	/** MaterialButton — 17 blocks */
	private static final Def[] G45 = new Def[] {
		d("nbWmaterialbuttonNbWMaterialButtonText", " ", "%m.materialbutton.setText(%s);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialbutton, \"textColor\", %m.color);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonTextSize", " ", "%m.materialbutton.setTextSize((float)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"textStyle\", (int)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"maxLines\", (int)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialbutton, \"singleLine\", %b);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonIcon", " ", "%m.materialbutton.setImageResource(%m.resource);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialbutton, \"iconTint\", %m.color);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonIconGravity", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"iconGravity\", (int)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonCornerRadius", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"cornerRadius\", (int)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonStrokeWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"strokeWidth\", (int)%d);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonStrokeColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialbutton, \"strokeColor\", %m.color);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialbutton, \"backgroundTint\", %m.color);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonRippleColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialbutton, \"rippleColor\", %m.color);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonCheckable", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialbutton, \"checkable\", %b);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialbutton, \"checked\", %b);", 0xFF3E7BD0),
		d("nbWmaterialbuttonNbWMaterialButtonElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbutton, \"elevation\", (int)%d);", 0xFF3E7BD0),
	};

	/** FloatingActionButton — 7 blocks */
	private static final Def[] G46 = new Def[] {
		d("nbWfloatingactionbuttonNbWFloatingActionButtonIcon", " ", "%m.floatingactionbutton.setImageResource(%m.resource);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.floatingactionbutton, \"iconTint\", %m.color);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.floatingactionbutton, \"backgroundTint\", %m.color);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.floatingactionbutton, \"elevation\", (int)%d);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonSize", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.floatingactionbutton, \"size\", (int)%d);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonCornerRadius", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.floatingactionbutton, \"cornerRadius\", (int)%d);", 0xFF3E9ABF),
		d("nbWfloatingactionbuttonNbWFloatingActionButtonRippleColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.floatingactionbutton, \"rippleColor\", %m.color);", 0xFF3E9ABF),
	};

	/** ExtendedFloatingActionButton — 10 blocks */
	private static final Def[] G47 = new Def[] {
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonText", " ", "%m.extendedfloatingactionbutton.setText(%s);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.extendedfloatingactionbutton, \"textColor\", %m.color);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonTextSize", " ", "%m.extendedfloatingactionbutton.setTextSize((float)%d);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.extendedfloatingactionbutton, \"textStyle\", (int)%d);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.extendedfloatingactionbutton, \"maxLines\", (int)%d);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.extendedfloatingactionbutton, \"singleLine\", %b);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonIcon", " ", "%m.extendedfloatingactionbutton.setImageResource(%m.resource);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.extendedfloatingactionbutton, \"iconTint\", %m.color);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.extendedfloatingactionbutton, \"backgroundTint\", %m.color);", 0xFF3EB9AE),
		d("nbWextendedfloatingactionbuttonNbWExtendedFloatingActionButtonElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.extendedfloatingactionbutton, \"elevation\", (int)%d);", 0xFF3EB9AE),
	};

	/** MaterialButtonToggleGroup — 3 blocks */
	private static final Def[] G48 = new Def[] {
		d("nbWmaterialbuttontogglegroupNbWMaterialButtonToggleGroupSingleSelection", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialbuttontogglegroup, \"singleSelection\", %b);", 0xFF3ED89D),
		d("nbWmaterialbuttontogglegroupNbWMaterialButtonToggleGroupSelectionRequired", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialbuttontogglegroup, \"selectionRequired\", %b);", 0xFF3ED89D),
		d("nbWmaterialbuttontogglegroupNbWMaterialButtonToggleGroupCheckedButton", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialbuttontogglegroup, \"checkedButton\", (int)%d);", 0xFF3ED89D),
	};

	/** SegmentedButton — 3 blocks */
	private static final Def[] G49 = new Def[] {
		d("nbWsegmentedbuttonNbWSegmentedButtonSingleSelection", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.segmentedbutton, \"singleSelection\", %b);", 0xFF3EF78C),
		d("nbWsegmentedbuttonNbWSegmentedButtonSelectionRequired", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.segmentedbutton, \"selectionRequired\", %b);", 0xFF3EF78C),
		d("nbWsegmentedbuttonNbWSegmentedButtonCheckedButton", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.segmentedbutton, \"checkedButton\", (int)%d);", 0xFF3EF78C),
	};

	/** LinearProgressIndicator — 6 blocks */
	private static final Def[] G50 = new Def[] {
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorIndicatorColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.linearprogressindicator, \"indicatorColor\", %m.color);", 0xFF3F167B),
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorTrackColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.linearprogressindicator, \"trackColor\", %m.color);", 0xFF3F167B),
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorTrackThickness", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.linearprogressindicator, \"trackThickness\", (int)%d);", 0xFF3F167B),
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorIndeterminate", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.linearprogressindicator, \"indeterminate\", %b);", 0xFF3F167B),
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorProgress", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.linearprogressindicator, \"progress\", (int)%d);", 0xFF3F167B),
		d("nbWlinearprogressindicatorNbWLinearProgressIndicatorMax", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.linearprogressindicator, \"max\", (int)%d);", 0xFF3F167B),
	};

	/** CircularProgressIndicator — 5 blocks */
	private static final Def[] G51 = new Def[] {
		d("nbWcircularprogressindicatorNbWCircularProgressIndicatorIndicatorColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.circularprogressindicator, \"indicatorColor\", %m.color);", 0xFF3F356A),
		d("nbWcircularprogressindicatorNbWCircularProgressIndicatorTrackColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.circularprogressindicator, \"trackColor\", %m.color);", 0xFF3F356A),
		d("nbWcircularprogressindicatorNbWCircularProgressIndicatorIndicatorSize", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.circularprogressindicator, \"indicatorSize\", (int)%d);", 0xFF3F356A),
		d("nbWcircularprogressindicatorNbWCircularProgressIndicatorIndeterminate", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.circularprogressindicator, \"indeterminate\", %b);", 0xFF3F356A),
		d("nbWcircularprogressindicatorNbWCircularProgressIndicatorProgress", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.circularprogressindicator, \"progress\", (int)%d);", 0xFF3F356A),
	};

	/** ContentLoadingProgressBar — 2 blocks */
	private static final Def[] G52 = new Def[] {
		d("nbWcontentloadingprogressbarNbWContentLoadingProgressBarIndeterminate", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.contentloadingprogressbar, \"indeterminate\", %b);", 0xFF3F5459),
		d("nbWcontentloadingprogressbarNbWContentLoadingProgressBarProgress", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.contentloadingprogressbar, \"progress\", (int)%d);", 0xFF3F5459),
	};

	/** MaterialCardView — 7 blocks */
	private static final Def[] G53 = new Def[] {
		d("nbWmaterialcardviewNbWMaterialCardViewCardBackgroundColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialcardview, \"cardBackgroundColor\", %m.color);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewCardElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialcardview, \"cardElevation\", (int)%d);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewCornerRadius", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialcardview, \"cornerRadius\", (int)%d);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewStrokeColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialcardview, \"strokeColor\", %m.color);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewStrokeWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialcardview, \"strokeWidth\", (int)%d);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewCheckable", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialcardview, \"checkable\", %b);", 0xFF3F7348),
		d("nbWmaterialcardviewNbWMaterialCardViewChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialcardview, \"checked\", %b);", 0xFF3F7348),
	};

	/** MaterialToolbar — 7 blocks */
	private static final Def[] G54 = new Def[] {
		d("nbWmaterialtoolbarNbWMaterialToolbarTitle", " ", "%m.materialtoolbar.setTitle(%s);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarSubtitle", " ", "%m.materialtoolbar.setSubtitle(%s);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarTitleTextColor", " ", "%m.materialtoolbar.setTextColor(%m.color);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarSubtitleTextColor", " ", "%m.materialtoolbar.setTextColor(%m.color);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarNavigationIcon", " ", "%m.materialtoolbar.setImageResource(%m.resource);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarLogo", " ", "%m.materialtoolbar.setImageResource(%m.resource);", 0xFF3F9237),
		d("nbWmaterialtoolbarNbWMaterialToolbarMenu", " ", "com.nexusteam.blacklogics.BlockRuntime.setMenu(%m.materialtoolbar, %d);", 0xFF3F9237),
	};

	/** AppBarLayout — 2 blocks */
	private static final Def[] G55 = new Def[] {
		d("nbWappbarlayoutNbWAppBarLayoutLiftOnScroll", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appbarlayout, \"liftOnScroll\", %b);", 0xFF3FB126),
		d("nbWappbarlayoutNbWAppBarLayoutElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appbarlayout, \"elevation\", (int)%d);", 0xFF3FB126),
	};

	/** BottomAppBar — 4 blocks */
	private static final Def[] G56 = new Def[] {
		d("nbWbottomappbarNbWBottomAppBarBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.bottomappbar, \"backgroundTint\", %m.color);", 0xFF3FD015),
		d("nbWbottomappbarNbWBottomAppBarFabAlignmentMode", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.bottomappbar, \"fabAlignmentMode\", (int)%d);", 0xFF3FD015),
		d("nbWbottomappbarNbWBottomAppBarFabCradleMargin", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.bottomappbar, \"fabCradleMargin\", (int)%d);", 0xFF3FD015),
		d("nbWbottomappbarNbWBottomAppBarFabCradleRoundedCornerRadius", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.bottomappbar, \"fabCradleRoundedCornerRadius\", (int)%d);", 0xFF3FD015),
	};

	/** BottomNavigationView — 5 blocks */
	private static final Def[] G57 = new Def[] {
		d("nbWbottomnavigationviewNbWBottomNavigationViewMenu", " ", "com.nexusteam.blacklogics.BlockRuntime.setMenu(%m.bottomnavigationview, %d);", 0xFF3FEF04),
		d("nbWbottomnavigationviewNbWBottomNavigationViewItemIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.bottomnavigationview, \"itemIconTint\", %m.color);", 0xFF3FEF04),
		d("nbWbottomnavigationviewNbWBottomNavigationViewItemTextColor", " ", "%m.bottomnavigationview.setTextColor(%m.color);", 0xFF3FEF04),
		d("nbWbottomnavigationviewNbWBottomNavigationViewLabelVisibilityMode", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.bottomnavigationview, \"labelVisibilityMode\", (int)%d);", 0xFF3FEF04),
		d("nbWbottomnavigationviewNbWBottomNavigationViewItemRippleColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.bottomnavigationview, \"itemRippleColor\", %m.color);", 0xFF3FEF04),
	};

	/** NavigationView — 5 blocks */
	private static final Def[] G58 = new Def[] {
		d("nbWnavigationviewNbWNavigationViewMenu", " ", "com.nexusteam.blacklogics.BlockRuntime.setMenu(%m.navigationview, %d);", 0xFF400DF3),
		d("nbWnavigationviewNbWNavigationViewHeaderLayout", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.navigationview, \"headerLayout\", (int)%d);", 0xFF400DF3),
		d("nbWnavigationviewNbWNavigationViewItemIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.navigationview, \"itemIconTint\", %m.color);", 0xFF400DF3),
		d("nbWnavigationviewNbWNavigationViewItemTextColor", " ", "%m.navigationview.setTextColor(%m.color);", 0xFF400DF3),
		d("nbWnavigationviewNbWNavigationViewItemBackground", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.navigationview, \"itemBackground\", %m.color);", 0xFF400DF3),
	};

	/** DrawerLayout — 2 blocks */
	private static final Def[] G59 = new Def[] {
		d("nbWdrawerlayoutNbWDrawerLayoutDrawerElevation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.drawerlayout, \"drawerElevation\", (int)%d);", 0xFF402CE2),
		d("nbWdrawerlayoutNbWDrawerLayoutScrimColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.drawerlayout, \"scrimColor\", %m.color);", 0xFF402CE2),
	};

	/** TabLayout — 7 blocks */
	private static final Def[] G60 = new Def[] {
		d("nbWtablayoutNbWTabLayoutTabMode", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.tablayout, \"tabMode\", (int)%d);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabGravity", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.tablayout, \"tabGravity\", (int)%d);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabIndicatorColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.tablayout, \"tabIndicatorColor\", %m.color);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabIndicatorHeight", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.tablayout, \"tabIndicatorHeight\", (int)%d);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabTextColor", " ", "%m.tablayout.setTextColor(%m.color);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabSelectedTextColor", " ", "%m.tablayout.setTextColor(%m.color);", 0xFF404BD1),
		d("nbWtablayoutNbWTabLayoutTabIndicatorFullWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.tablayout, \"tabIndicatorFullWidth\", %b);", 0xFF404BD1),
	};

	/** NavigationRailView — 4 blocks */
	private static final Def[] G61 = new Def[] {
		d("nbWnavigationrailviewNbWNavigationRailViewMenu", " ", "com.nexusteam.blacklogics.BlockRuntime.setMenu(%m.navigationrailview, %d);", 0xFF406AC0),
		d("nbWnavigationrailviewNbWNavigationRailViewItemIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.navigationrailview, \"itemIconTint\", %m.color);", 0xFF406AC0),
		d("nbWnavigationrailviewNbWNavigationRailViewItemTextColor", " ", "%m.navigationrailview.setTextColor(%m.color);", 0xFF406AC0),
		d("nbWnavigationrailviewNbWNavigationRailViewHeaderLayout", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.navigationrailview, \"headerLayout\", (int)%d);", 0xFF406AC0),
	};

	/** MaterialCheckBox — 8 blocks */
	private static final Def[] G62 = new Def[] {
		d("nbWmaterialcheckboxNbWMaterialCheckBoxText", " ", "%m.materialcheckbox.setText(%s);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialcheckbox, \"textColor\", %m.color);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxTextSize", " ", "%m.materialcheckbox.setTextSize((float)%d);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialcheckbox, \"textStyle\", (int)%d);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialcheckbox, \"maxLines\", (int)%d);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialcheckbox, \"singleLine\", %b);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialcheckbox, \"checked\", %b);", 0xFF4089AF),
		d("nbWmaterialcheckboxNbWMaterialCheckBoxButtonTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialcheckbox, \"buttonTint\", %m.color);", 0xFF4089AF),
	};

	/** MaterialRadioButton — 8 blocks */
	private static final Def[] G63 = new Def[] {
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonText", " ", "%m.materialradiobutton.setText(%s);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialradiobutton, \"textColor\", %m.color);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonTextSize", " ", "%m.materialradiobutton.setTextSize((float)%d);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialradiobutton, \"textStyle\", (int)%d);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialradiobutton, \"maxLines\", (int)%d);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialradiobutton, \"singleLine\", %b);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialradiobutton, \"checked\", %b);", 0xFF40A89E),
		d("nbWmaterialradiobuttonNbWMaterialRadioButtonButtonTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialradiobutton, \"buttonTint\", %m.color);", 0xFF40A89E),
	};

	/** MaterialSwitch — 10 blocks */
	private static final Def[] G64 = new Def[] {
		d("nbWmaterialswitchNbWMaterialSwitchText", " ", "%m.materialswitch.setText(%s);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialswitch, \"textColor\", %m.color);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchTextSize", " ", "%m.materialswitch.setTextSize((float)%d);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialswitch, \"textStyle\", (int)%d);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialswitch, \"maxLines\", (int)%d);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialswitch, \"singleLine\", %b);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialswitch, \"checked\", %b);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchThumbTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialswitch, \"thumbTint\", %m.color);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchTrackTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialswitch, \"trackTint\", %m.color);", 0xFF40C78D),
		d("nbWmaterialswitchNbWMaterialSwitchThumbIcon", " ", "%m.materialswitch.setImageResource(%m.resource);", 0xFF40C78D),
	};

	/** SwitchMaterial — 9 blocks */
	private static final Def[] G65 = new Def[] {
		d("nbWswitchmaterialNbWSwitchMaterialText", " ", "%m.switchmaterial.setText(%s);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchmaterial, \"textColor\", %m.color);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialTextSize", " ", "%m.switchmaterial.setTextSize((float)%d);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.switchmaterial, \"textStyle\", (int)%d);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.switchmaterial, \"maxLines\", (int)%d);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.switchmaterial, \"singleLine\", %b);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.switchmaterial, \"checked\", %b);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialThumbTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchmaterial, \"thumbTint\", %m.color);", 0xFF40E67C),
		d("nbWswitchmaterialNbWSwitchMaterialTrackTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchmaterial, \"trackTint\", %m.color);", 0xFF40E67C),
	};

	/** Chip — 15 blocks */
	private static final Def[] G66 = new Def[] {
		d("nbWchipNbWChipText", " ", "%m.chip.setText(%s);", 0xFF41056B),
		d("nbWchipNbWChipTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.chip, \"textColor\", %m.color);", 0xFF41056B),
		d("nbWchipNbWChipTextSize", " ", "%m.chip.setTextSize((float)%d);", 0xFF41056B),
		d("nbWchipNbWChipTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chip, \"textStyle\", (int)%d);", 0xFF41056B),
		d("nbWchipNbWChipMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chip, \"maxLines\", (int)%d);", 0xFF41056B),
		d("nbWchipNbWChipSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chip, \"singleLine\", %b);", 0xFF41056B),
		d("nbWchipNbWChipChipIcon", " ", "%m.chip.setImageResource(%m.resource);", 0xFF41056B),
		d("nbWchipNbWChipChipIconTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.chip, \"chipIconTint\", %m.color);", 0xFF41056B),
		d("nbWchipNbWChipCloseIcon", " ", "%m.chip.setImageResource(%m.resource);", 0xFF41056B),
		d("nbWchipNbWChipCheckable", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chip, \"checkable\", %b);", 0xFF41056B),
		d("nbWchipNbWChipChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chip, \"checked\", %b);", 0xFF41056B),
		d("nbWchipNbWChipChipBackgroundColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.chip, \"chipBackgroundColor\", %m.color);", 0xFF41056B),
		d("nbWchipNbWChipChipStrokeColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.chip, \"chipStrokeColor\", %m.color);", 0xFF41056B),
		d("nbWchipNbWChipChipStrokeWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chip, \"chipStrokeWidth\", (int)%d);", 0xFF41056B),
		d("nbWchipNbWChipChipCornerRadius", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chip, \"chipCornerRadius\", (int)%d);", 0xFF41056B),
	};

	/** ChipGroup — 5 blocks */
	private static final Def[] G67 = new Def[] {
		d("nbWchipgroupNbWChipGroupSingleSelection", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chipgroup, \"singleSelection\", %b);", 0xFF41245A),
		d("nbWchipgroupNbWChipGroupSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chipgroup, \"singleLine\", %b);", 0xFF41245A),
		d("nbWchipgroupNbWChipGroupChipSpacingHorizontal", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chipgroup, \"chipSpacingHorizontal\", (int)%d);", 0xFF41245A),
		d("nbWchipgroupNbWChipGroupChipSpacingVertical", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.chipgroup, \"chipSpacingVertical\", (int)%d);", 0xFF41245A),
		d("nbWchipgroupNbWChipGroupSelectionRequired", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.chipgroup, \"selectionRequired\", %b);", 0xFF41245A),
	};

	/** Slider — 8 blocks */
	private static final Def[] G68 = new Def[] {
		d("nbWsliderNbWSliderValue", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.slider, \"value\", (float)%d);", 0xFF414349),
		d("nbWsliderNbWSliderValueFrom", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.slider, \"valueFrom\", (float)%d);", 0xFF414349),
		d("nbWsliderNbWSliderValueTo", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.slider, \"valueTo\", (float)%d);", 0xFF414349),
		d("nbWsliderNbWSliderStepSize", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.slider, \"stepSize\", (float)%d);", 0xFF414349),
		d("nbWsliderNbWSliderThumbColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.slider, \"thumbColor\", %m.color);", 0xFF414349),
		d("nbWsliderNbWSliderTrackColorActive", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.slider, \"trackColorActive\", %m.color);", 0xFF414349),
		d("nbWsliderNbWSliderTrackColorInactive", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.slider, \"trackColorInactive\", %m.color);", 0xFF414349),
		d("nbWsliderNbWSliderHaloColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.slider, \"haloColor\", %m.color);", 0xFF414349),
	};

	/** RangeSlider — 6 blocks */
	private static final Def[] G69 = new Def[] {
		d("nbWrangesliderNbWRangeSliderValues", "s", "String.valueOf(%m.rangeslider.getText())", 0xFF416238),
		d("nbWrangesliderNbWRangeSliderValueFrom", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.rangeslider, \"valueFrom\", (float)%d);", 0xFF416238),
		d("nbWrangesliderNbWRangeSliderValueTo", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.rangeslider, \"valueTo\", (float)%d);", 0xFF416238),
		d("nbWrangesliderNbWRangeSliderStepSize", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.rangeslider, \"stepSize\", (float)%d);", 0xFF416238),
		d("nbWrangesliderNbWRangeSliderThumbColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.rangeslider, \"thumbColor\", %m.color);", 0xFF416238),
		d("nbWrangesliderNbWRangeSliderTrackColorActive", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.rangeslider, \"trackColorActive\", %m.color);", 0xFF416238),
	};

	/** TextInputLayout — 15 blocks */
	private static final Def[] G70 = new Def[] {
		d("nbWtextinputlayoutNbWTextInputLayoutHint", " ", "%m.textinputlayout.setHint(%s);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutHintEnabled", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.textinputlayout, \"hintEnabled\", %b);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxBackgroundMode", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxBackgroundMode\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxStrokeColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.textinputlayout, \"boxStrokeColor\", %m.color);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxStrokeWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxStrokeWidth\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxCornerRadiusTopStart", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxCornerRadiusTopStart\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxCornerRadiusTopEnd", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxCornerRadiusTopEnd\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxCornerRadiusBottomStart", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxCornerRadiusBottomStart\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutBoxCornerRadiusBottomEnd", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputlayout, \"boxCornerRadiusBottomEnd\", (int)%d);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutStartIconDrawable", " ", "%m.textinputlayout.setImageResource(%m.resource);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutEndIconDrawable", " ", "%m.textinputlayout.setImageResource(%m.resource);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutErrorEnabled", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.textinputlayout, \"errorEnabled\", %b);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutErrorText", " ", "%m.textinputlayout.setError(%s);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutCounterEnabled", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.textinputlayout, \"counterEnabled\", %b);", 0xFF418127),
		d("nbWtextinputlayoutNbWTextInputLayoutHelperText", " ", "%m.textinputlayout.setHelperText(%s);", 0xFF418127),
	};

	/** TextInputEditText — 10 blocks */
	private static final Def[] G71 = new Def[] {
		d("nbWtextinputedittextNbWTextInputEditTextText", " ", "%m.textinputedittext.setText(%s);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.textinputedittext, \"textColor\", %m.color);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextTextSize", " ", "%m.textinputedittext.setTextSize((float)%d);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputedittext, \"textStyle\", (int)%d);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputedittext, \"maxLines\", (int)%d);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.textinputedittext, \"singleLine\", %b);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextHint", " ", "%m.textinputedittext.setHint(%s);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextInputType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputedittext, \"inputType\", (int)%d);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextError", " ", "%m.textinputedittext.setError(%s);", 0xFF41A016),
		d("nbWtextinputedittextNbWTextInputEditTextImeOptions", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.textinputedittext, \"imeOptions\", (int)%d);", 0xFF41A016),
	};

	/** MaterialAutoCompleteTextView — 10 blocks */
	private static final Def[] G72 = new Def[] {
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewText", " ", "%m.materialautocompletetextview.setText(%s);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialautocompletetextview, \"textColor\", %m.color);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewTextSize", " ", "%m.materialautocompletetextview.setTextSize((float)%d);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialautocompletetextview, \"textStyle\", (int)%d);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialautocompletetextview, \"maxLines\", (int)%d);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialautocompletetextview, \"singleLine\", %b);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewHint", " ", "%m.materialautocompletetextview.setHint(%s);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewInputType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialautocompletetextview, \"inputType\", (int)%d);", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewSimpleItems", "s", "String.valueOf(%m.materialautocompletetextview.getText())", 0xFF41BF05),
		d("nbWmaterialautocompletetextviewNbWMaterialAutoCompleteTextViewThreshold", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialautocompletetextview, \"threshold\", (int)%d);", 0xFF41BF05),
	};

	/** SearchView — 4 blocks */
	private static final Def[] G73 = new Def[] {
		d("nbWsearchviewNbWSearchViewQuery", " ", "%m.searchview.setQuery(%s, true);", 0xFF41DDF4),
		d("nbWsearchviewNbWSearchViewQueryHint", " ", "%m.searchview.setHint(%s);", 0xFF41DDF4),
		d("nbWsearchviewNbWSearchViewIconified", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.searchview, \"iconified\", %b);", 0xFF41DDF4),
		d("nbWsearchviewNbWSearchViewIconifiedByDefault", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.searchview, \"iconifiedByDefault\", %b);", 0xFF41DDF4),
	};

	/** ShapeableImageView — 5 blocks */
	private static final Def[] G74 = new Def[] {
		d("nbWshapeableimageviewNbWShapeableImageViewSrc", " ", "%m.shapeableimageview.setImageResource(%m.resource);", 0xFF41FCE3),
		d("nbWshapeableimageviewNbWShapeableImageViewScaleType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.shapeableimageview, \"scaleType\", (int)%d);", 0xFF41FCE3),
		d("nbWshapeableimageviewNbWShapeableImageViewStrokeWidth", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.shapeableimageview, \"strokeWidth\", (int)%d);", 0xFF41FCE3),
		d("nbWshapeableimageviewNbWShapeableImageViewStrokeColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.shapeableimageview, \"strokeColor\", %m.color);", 0xFF41FCE3),
		d("nbWshapeableimageviewNbWShapeableImageViewShapeAppearance", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.shapeableimageview, \"shapeAppearance\", (int)%d);", 0xFF41FCE3),
	};

	/** MaterialDivider — 4 blocks */
	private static final Def[] G75 = new Def[] {
		d("nbWmaterialdividerNbWMaterialDividerDividerColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialdivider, \"dividerColor\", %m.color);", 0xFF421BD2),
		d("nbWmaterialdividerNbWMaterialDividerDividerThickness", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialdivider, \"dividerThickness\", (int)%d);", 0xFF421BD2),
		d("nbWmaterialdividerNbWMaterialDividerDividerInsetStart", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialdivider, \"dividerInsetStart\", (int)%d);", 0xFF421BD2),
		d("nbWmaterialdividerNbWMaterialDividerDividerInsetEnd", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialdivider, \"dividerInsetEnd\", (int)%d);", 0xFF421BD2),
	};

	/** AppCompatButton — 7 blocks */
	private static final Def[] G76 = new Def[] {
		d("nbWappcompatbuttonNbWAppCompatButtonText", " ", "%m.appcompatbutton.setText(%s);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatbutton, \"textColor\", %m.color);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonTextSize", " ", "%m.appcompatbutton.setTextSize((float)%d);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatbutton, \"textStyle\", (int)%d);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatbutton, \"maxLines\", (int)%d);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatbutton, \"singleLine\", %b);", 0xFF423AC1),
		d("nbWappcompatbuttonNbWAppCompatButtonBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatbutton, \"backgroundTint\", %m.color);", 0xFF423AC1),
	};

	/** AppCompatTextView — 6 blocks */
	private static final Def[] G77 = new Def[] {
		d("nbWappcompattextviewNbWAppCompatTextViewText", " ", "%m.appcompattextview.setText(%s);", 0xFF4259B0),
		d("nbWappcompattextviewNbWAppCompatTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompattextview, \"textColor\", %m.color);", 0xFF4259B0),
		d("nbWappcompattextviewNbWAppCompatTextViewTextSize", " ", "%m.appcompattextview.setTextSize((float)%d);", 0xFF4259B0),
		d("nbWappcompattextviewNbWAppCompatTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompattextview, \"textStyle\", (int)%d);", 0xFF4259B0),
		d("nbWappcompattextviewNbWAppCompatTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompattextview, \"maxLines\", (int)%d);", 0xFF4259B0),
		d("nbWappcompattextviewNbWAppCompatTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompattextview, \"singleLine\", %b);", 0xFF4259B0),
	};

	/** AppCompatEditText — 8 blocks */
	private static final Def[] G78 = new Def[] {
		d("nbWappcompatedittextNbWAppCompatEditTextText", " ", "%m.appcompatedittext.setText(%s);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatedittext, \"textColor\", %m.color);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextTextSize", " ", "%m.appcompatedittext.setTextSize((float)%d);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatedittext, \"textStyle\", (int)%d);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatedittext, \"maxLines\", (int)%d);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatedittext, \"singleLine\", %b);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextHint", " ", "%m.appcompatedittext.setHint(%s);", 0xFF42789F),
		d("nbWappcompatedittextNbWAppCompatEditTextInputType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatedittext, \"inputType\", (int)%d);", 0xFF42789F),
	};

	/** AppCompatImageView — 3 blocks */
	private static final Def[] G79 = new Def[] {
		d("nbWappcompatimageviewNbWAppCompatImageViewSrc", " ", "%m.appcompatimageview.setImageResource(%m.resource);", 0xFF42978E),
		d("nbWappcompatimageviewNbWAppCompatImageViewScaleType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatimageview, \"scaleType\", (int)%d);", 0xFF42978E),
		d("nbWappcompatimageviewNbWAppCompatImageViewTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatimageview, \"tint\", %m.color);", 0xFF42978E),
	};

	/** AppCompatImageButton — 3 blocks */
	private static final Def[] G80 = new Def[] {
		d("nbWappcompatimagebuttonNbWAppCompatImageButtonSrc", " ", "%m.appcompatimagebutton.setImageResource(%m.resource);", 0xFF42B67D),
		d("nbWappcompatimagebuttonNbWAppCompatImageButtonScaleType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatimagebutton, \"scaleType\", (int)%d);", 0xFF42B67D),
		d("nbWappcompatimagebuttonNbWAppCompatImageButtonBackgroundTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatimagebutton, \"backgroundTint\", %m.color);", 0xFF42B67D),
	};

	/** AppCompatCheckBox — 8 blocks */
	private static final Def[] G81 = new Def[] {
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxText", " ", "%m.appcompatcheckbox.setText(%s);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatcheckbox, \"textColor\", %m.color);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxTextSize", " ", "%m.appcompatcheckbox.setTextSize((float)%d);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatcheckbox, \"textStyle\", (int)%d);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatcheckbox, \"maxLines\", (int)%d);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatcheckbox, \"singleLine\", %b);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatcheckbox, \"checked\", %b);", 0xFF42D56C),
		d("nbWappcompatcheckboxNbWAppCompatCheckBoxButtonTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatcheckbox, \"buttonTint\", %m.color);", 0xFF42D56C),
	};

	/** AppCompatRadioButton — 8 blocks */
	private static final Def[] G82 = new Def[] {
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonText", " ", "%m.appcompatradiobutton.setText(%s);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatradiobutton, \"textColor\", %m.color);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonTextSize", " ", "%m.appcompatradiobutton.setTextSize((float)%d);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatradiobutton, \"textStyle\", (int)%d);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatradiobutton, \"maxLines\", (int)%d);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatradiobutton, \"singleLine\", %b);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatradiobutton, \"checked\", %b);", 0xFF42F45B),
		d("nbWappcompatradiobuttonNbWAppCompatRadioButtonButtonTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatradiobutton, \"buttonTint\", %m.color);", 0xFF42F45B),
	};

	/** AppCompatAutoCompleteTextView — 8 blocks */
	private static final Def[] G83 = new Def[] {
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewText", " ", "%m.appcompatautocompletetextview.setText(%s);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatautocompletetextview, \"textColor\", %m.color);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewTextSize", " ", "%m.appcompatautocompletetextview.setTextSize((float)%d);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatautocompletetextview, \"textStyle\", (int)%d);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatautocompletetextview, \"maxLines\", (int)%d);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatautocompletetextview, \"singleLine\", %b);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewHint", " ", "%m.appcompatautocompletetextview.setHint(%s);", 0xFF43134A),
		d("nbWappcompatautocompletetextviewNbWAppCompatAutoCompleteTextViewInputType", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatautocompletetextview, \"inputType\", (int)%d);", 0xFF43134A),
	};

	/** AppCompatMultiAutoCompleteTextView — 8 blocks */
	private static final Def[] G84 = new Def[] {
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewText", " ", "%m.appcompatmultiautocompletetextview.setText(%s);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatmultiautocompletetextview, \"textColor\", %m.color);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewTextSize", " ", "%m.appcompatmultiautocompletetextview.setTextSize((float)%d);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatmultiautocompletetextview, \"textStyle\", (int)%d);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatmultiautocompletetextview, \"maxLines\", (int)%d);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatmultiautocompletetextview, \"singleLine\", %b);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewHint", " ", "%m.appcompatmultiautocompletetextview.setHint(%s);", 0xFF433239),
		d("nbWappcompatmultiautocompletetextviewNbWAppCompatMultiAutoCompleteTextViewTokenizer", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatmultiautocompletetextview, \"tokenizer\", (int)%d);", 0xFF433239),
	};

	/** AppCompatSpinner — 3 blocks */
	private static final Def[] G85 = new Def[] {
		d("nbWappcompatspinnerNbWAppCompatSpinnerEntries", "s", "String.valueOf(%m.appcompatspinner.getText())", 0xFF435128),
		d("nbWappcompatspinnerNbWAppCompatSpinnerSelection", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatspinner, \"selection\", (int)%d);", 0xFF435128),
		d("nbWappcompatspinnerNbWAppCompatSpinnerSpinnerMode", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatspinner, \"spinnerMode\", (int)%d);", 0xFF435128),
	};

	/** AppCompatSeekBar — 4 blocks */
	private static final Def[] G86 = new Def[] {
		d("nbWappcompatseekbarNbWAppCompatSeekBarProgress", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatseekbar, \"progress\", (int)%d);", 0xFF437017),
		d("nbWappcompatseekbarNbWAppCompatSeekBarMax", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatseekbar, \"max\", (int)%d);", 0xFF437017),
		d("nbWappcompatseekbarNbWAppCompatSeekBarThumbTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatseekbar, \"thumbTint\", %m.color);", 0xFF437017),
		d("nbWappcompatseekbarNbWAppCompatSeekBarProgressTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatseekbar, \"progressTint\", %m.color);", 0xFF437017),
	};

	/** AppCompatRatingBar — 4 blocks */
	private static final Def[] G87 = new Def[] {
		d("nbWappcompatratingbarNbWAppCompatRatingBarRating", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.appcompatratingbar, \"rating\", (float)%d);", 0xFF438F06),
		d("nbWappcompatratingbarNbWAppCompatRatingBarNumStars", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatratingbar, \"numStars\", (int)%d);", 0xFF438F06),
		d("nbWappcompatratingbarNbWAppCompatRatingBarStepSize", " ", "com.nexusteam.blacklogics.BlockRuntime.setFloatAttr(%m.appcompatratingbar, \"stepSize\", (float)%d);", 0xFF438F06),
		d("nbWappcompatratingbarNbWAppCompatRatingBarIsIndicator", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatratingbar, \"isIndicator\", %b);", 0xFF438F06),
	};

	/** AppCompatToggleButton — 9 blocks */
	private static final Def[] G88 = new Def[] {
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonText", " ", "%m.appcompattogglebutton.setText(%s);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompattogglebutton, \"textColor\", %m.color);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonTextSize", " ", "%m.appcompattogglebutton.setTextSize((float)%d);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompattogglebutton, \"textStyle\", (int)%d);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompattogglebutton, \"maxLines\", (int)%d);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompattogglebutton, \"singleLine\", %b);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompattogglebutton, \"checked\", %b);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonTextOn", " ", "%m.appcompattogglebutton.setTextOn(%s);", 0xFF43ADF5),
		d("nbWappcompattogglebuttonNbWAppCompatToggleButtonTextOff", " ", "%m.appcompattogglebutton.setTextOff(%s);", 0xFF43ADF5),
	};

	/** AppCompatCheckedTextView — 8 blocks */
	private static final Def[] G89 = new Def[] {
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewText", " ", "%m.appcompatcheckedtextview.setText(%s);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatcheckedtextview, \"textColor\", %m.color);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewTextSize", " ", "%m.appcompatcheckedtextview.setTextSize((float)%d);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatcheckedtextview, \"textStyle\", (int)%d);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.appcompatcheckedtextview, \"maxLines\", (int)%d);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatcheckedtextview, \"singleLine\", %b);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.appcompatcheckedtextview, \"checked\", %b);", 0xFF43CCE4),
		d("nbWappcompatcheckedtextviewNbWAppCompatCheckedTextViewCheckMarkTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.appcompatcheckedtextview, \"checkMarkTint\", %m.color);", 0xFF43CCE4),
	};

	/** SwitchCompat — 10 blocks */
	private static final Def[] G90 = new Def[] {
		d("nbWswitchcompatNbWSwitchCompatText", " ", "%m.switchcompat.setText(%s);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchcompat, \"textColor\", %m.color);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatTextSize", " ", "%m.switchcompat.setTextSize((float)%d);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.switchcompat, \"textStyle\", (int)%d);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.switchcompat, \"maxLines\", (int)%d);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.switchcompat, \"singleLine\", %b);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatChecked", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.switchcompat, \"checked\", %b);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatThumbTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchcompat, \"thumbTint\", %m.color);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatTrackTint", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.switchcompat, \"trackTint\", %m.color);", 0xFF43EBD3),
		d("nbWswitchcompatNbWSwitchCompatShowText", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.switchcompat, \"showText\", %b);", 0xFF43EBD3),
	};

	/** Toolbar — 6 blocks */
	private static final Def[] G91 = new Def[] {
		d("nbWtoolbarNbWToolbarTitle", " ", "%m.toolbar.setTitle(%s);", 0xFF440AC2),
		d("nbWtoolbarNbWToolbarSubtitle", " ", "%m.toolbar.setSubtitle(%s);", 0xFF440AC2),
		d("nbWtoolbarNbWToolbarTitleTextColor", " ", "%m.toolbar.setTextColor(%m.color);", 0xFF440AC2),
		d("nbWtoolbarNbWToolbarNavigationIcon", " ", "%m.toolbar.setImageResource(%m.resource);", 0xFF440AC2),
		d("nbWtoolbarNbWToolbarLogo", " ", "%m.toolbar.setImageResource(%m.resource);", 0xFF440AC2),
		d("nbWtoolbarNbWToolbarMenu", " ", "com.nexusteam.blacklogics.BlockRuntime.setMenu(%m.toolbar, %d);", 0xFF440AC2),
	};

	/** LinearLayoutCompat — 4 blocks */
	private static final Def[] G92 = new Def[] {
		d("nbWlinearlayoutcompatNbWLinearLayoutCompatOrientation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.linearlayoutcompat, \"orientation\", (int)%d);", 0xFF4429B1),
		d("nbWlinearlayoutcompatNbWLinearLayoutCompatGravity", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.linearlayoutcompat, \"gravity\", (int)%d);", 0xFF4429B1),
		d("nbWlinearlayoutcompatNbWLinearLayoutCompatBaselineAligned", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.linearlayoutcompat, \"baselineAligned\", %b);", 0xFF4429B1),
		d("nbWlinearlayoutcompatNbWLinearLayoutCompatDivider", " ", "%m.linearlayoutcompat.setImageResource(%m.resource);", 0xFF4429B1),
	};

	/** NestedScrollView — 2 blocks */
	private static final Def[] G93 = new Def[] {
		d("nbWnestedscrollviewNbWNestedScrollViewFillViewport", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.nestedscrollview, \"fillViewport\", %b);", 0xFF4448A0),
		d("nbWnestedscrollviewNbWNestedScrollViewSmoothScrollingEnabled", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.nestedscrollview, \"smoothScrollingEnabled\", %b);", 0xFF4448A0),
	};

	/** CoordinatorLayout — 2 blocks */
	private static final Def[] G94 = new Def[] {
		d("nbWcoordinatorlayoutNbWCoordinatorLayoutLayout_behavior", " ", "%m.coordinatorlayout.setTag(%s);", 0xFF44678F),
		d("nbWcoordinatorlayoutNbWCoordinatorLayoutFitSystemWindows", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.coordinatorlayout, \"fitSystemWindows\", %b);", 0xFF44678F),
	};

	/** ViewPager2 — 3 blocks */
	private static final Def[] G95 = new Def[] {
		d("nbWviewpager2NbWViewPager2Orientation", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.viewpager2, \"orientation\", (int)%d);", 0xFF44867E),
		d("nbWviewpager2NbWViewPager2CurrentItem", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.viewpager2, \"currentItem\", (int)%d);", 0xFF44867E),
		d("nbWviewpager2NbWViewPager2UserInputEnabled", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.viewpager2, \"userInputEnabled\", %b);", 0xFF44867E),
	};

	/** MaterialTextView — 6 blocks */
	private static final Def[] G96 = new Def[] {
		d("nbWmaterialtextviewNbWMaterialTextViewText", " ", "%m.materialtextview.setText(%s);", 0xFF44A56D),
		d("nbWmaterialtextviewNbWMaterialTextViewTextColor", " ", "com.nexusteam.blacklogics.BlockRuntime.setColorAttr(%m.materialtextview, \"textColor\", %m.color);", 0xFF44A56D),
		d("nbWmaterialtextviewNbWMaterialTextViewTextSize", " ", "%m.materialtextview.setTextSize((float)%d);", 0xFF44A56D),
		d("nbWmaterialtextviewNbWMaterialTextViewTextStyle", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialtextview, \"textStyle\", (int)%d);", 0xFF44A56D),
		d("nbWmaterialtextviewNbWMaterialTextViewMaxLines", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.materialtextview, \"maxLines\", (int)%d);", 0xFF44A56D),
		d("nbWmaterialtextviewNbWMaterialTextViewSingleLine", " ", "com.nexusteam.blacklogics.BlockRuntime.setBoolAttr(%m.materialtextview, \"singleLine\", %b);", 0xFF44A56D),
	};

	/** SearchBar — 3 blocks */
	private static final Def[] G97 = new Def[] {
		d("nbWsearchbarNbWSearchBarHint", " ", "%m.searchbar.setHint(%s);", 0xFF44C45C),
		d("nbWsearchbarNbWSearchBarText", " ", "%m.searchbar.setText(%s);", 0xFF44C45C),
		d("nbWsearchbarNbWSearchBarIcon", " ", "%m.searchbar.setImageResource(%m.resource);", 0xFF44C45C),
	};

	/** TabItem — 3 blocks */
	private static final Def[] G98 = new Def[] {
		d("nbWtabitemNbWTabItemText", " ", "%m.tabitem.setText(%s);", 0xFF44E34B),
		d("nbWtabitemNbWTabItemIcon", " ", "%m.tabitem.setImageResource(%m.resource);", 0xFF44E34B),
		d("nbWtabitemNbWTabItemLayout", " ", "com.nexusteam.blacklogics.BlockRuntime.setIntAttr(%m.tabitem, \"layout\", (int)%d);", 0xFF44E34B),
	};

	/** Section headers shown in the palette, in this order. */
	private static final String[] GROUP_NAMES = new String[] {
		"Text", "Numbers", "List & Map", "Time & File", "Device & UI", "Convert & Logic", "Number tools", "Intent", "Firebase Auth", "Firebase Database", "Firebase Storage", "Phone Auth", "Animators", "Dialogs & Toast", "Permissions & Device", "Views", "Activity & Status bar", "Media", "Shared Preferences", "Calendar", "Vibrator", "Timer", "Dialog", "SoundPool", "Gyroscope", "Ads", "Camera", "File Picker", "Network", "Text to Speech", "Speech to Text", "Bluetooth", "Location", "Progress Dialog", "Date & Time Picker", "Notification", "Fragment Adapter", "Cloud Messaging", "Google Login", "Async Task", "Text tools", "Async & Android", "Date, File & UI+", "Final tools", "Control", "MaterialButton", "FloatingActionButton", "ExtendedFloatingActionButton", "MaterialButtonToggleGroup", "SegmentedButton", "LinearProgressIndicator", "CircularProgressIndicator", "ContentLoadingProgressBar", "MaterialCardView", "MaterialToolbar", "AppBarLayout", "BottomAppBar", "BottomNavigationView", "NavigationView", "DrawerLayout", "TabLayout", "NavigationRailView", "MaterialCheckBox", "MaterialRadioButton", "MaterialSwitch", "SwitchMaterial", "Chip", "ChipGroup", "Slider", "RangeSlider", "TextInputLayout", "TextInputEditText", "MaterialAutoCompleteTextView", "SearchView", "ShapeableImageView", "MaterialDivider", "AppCompatButton", "AppCompatTextView", "AppCompatEditText", "AppCompatImageView", "AppCompatImageButton", "AppCompatCheckBox", "AppCompatRadioButton", "AppCompatAutoCompleteTextView", "AppCompatMultiAutoCompleteTextView", "AppCompatSpinner", "AppCompatSeekBar", "AppCompatRatingBar", "AppCompatToggleButton", "AppCompatCheckedTextView", "SwitchCompat", "Toolbar", "LinearLayoutCompat", "NestedScrollView", "CoordinatorLayout", "ViewPager2", "MaterialTextView", "SearchBar", "TabItem"
	};
	private static final int[] GROUP_COLOURS = new int[] {
		0xFF1565C0, 0xFF2E7D32, 0xFF6A1B9A, 0xFF00695C, 0xFFEF6C00, 0xFFAD1457, 0xFF2E7D32, 0xFF3F51B5, 0xFFFFA000, 0xFFFF6F00, 0xFF00897B, 0xFFD81B60, 0xFFF4511E, 0xFF8E24AA, 0xFF546E7A, 0xFF3949AB, 0xFF00695C, 0xFFAD1457, 0xFF455A64, 0xFF00838F, 0xFF6D4C41, 0xFF5D4037, 0xFF7B1FA2, 0xFFC2185B, 0xFF0288D1, 0xFFF9A825, 0xFF37474F, 0xFF00695C, 0xFF1565C0, 0xFF8E24AA, 0xFFAD1457, 0xFF3949AB, 0xFF2E7D32, 0xFFEF6C00, 0xFF00897B, 0xFFD81B60, 0xFF5E35B1, 0xFFFF6F00, 0xFF1976D2, 0xFF546E7A, 0xFF1565C0, 0xFF00838F, 0xFF5D4037, 0xFF37474F, 0xFFE65100, 0xFF3E7BD0, 0xFF3E9ABF, 0xFF3EB9AE, 0xFF3ED89D, 0xFF3EF78C, 0xFF3F167B, 0xFF3F356A, 0xFF3F5459, 0xFF3F7348, 0xFF3F9237, 0xFF3FB126, 0xFF3FD015, 0xFF3FEF04, 0xFF400DF3, 0xFF402CE2, 0xFF404BD1, 0xFF406AC0, 0xFF4089AF, 0xFF40A89E, 0xFF40C78D, 0xFF40E67C, 0xFF41056B, 0xFF41245A, 0xFF414349, 0xFF416238, 0xFF418127, 0xFF41A016, 0xFF41BF05, 0xFF41DDF4, 0xFF41FCE3, 0xFF421BD2, 0xFF423AC1, 0xFF4259B0, 0xFF42789F, 0xFF42978E, 0xFF42B67D, 0xFF42D56C, 0xFF42F45B, 0xFF43134A, 0xFF433239, 0xFF435128, 0xFF437017, 0xFF438F06, 0xFF43ADF5, 0xFF43CCE4, 0xFF43EBD3, 0xFF440AC2, 0xFF4429B1, 0xFF4448A0, 0xFF44678F, 0xFF44867E, 0xFF44A56D, 0xFF44C45C, 0xFF44E34B
	};
	private static final int[] GROUP_CATEGORY = new int[] {
		-2, 4, -2, -2, -2, -2, 4, 7, 7, 7, 7, 7, 7, 7, 7, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, -2, -2, -2, -2, -2, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6
	};
	/** ViewBean type each group needs, 0 = always visible. */
	private static final int[] GROUP_REQUIRED_VIEW = new int[] {
		0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96
	};
	/** ComponentBean type each group needs, 0 = always visible. */
	private static final int[] GROUP_REQUIRED = new int[] {
		0, 0, 0, 0, 0, 0, 0, 1, 12, 6, 14, 28, 10, 0, 0, 0, 0, 8, 2, 3, 4, 5, 7, 9, 11, 13, 15, 16, 17, 18, 19, 20, 21, 23, 24, 26, 27, 30, 31, 36, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
	};
	private static final Def[][] GROUPS = new Def[][] {
		G0, G1, G2, G3, G4, G5, G6, G7, G8, G9, G10, G11, G12, G13, G14, G15, G16, G17, G18, G19, G20, G21, G22, G23, G24, G25, G26, G27, G28, G29, G30, G31, G32, G33, G34, G35, G36, G37, G38, G39, G40, G41, G42, G43, G44, G45, G46, G47, G48, G49, G50, G51, G52, G53, G54, G55, G56, G57, G58, G59, G60, G61, G62, G63, G64, G65, G66, G67, G68, G69, G70, G71, G72, G73, G74, G75, G76, G77, G78, G79, G80, G81, G82, G83, G84, G85, G86, G87, G88, G89, G90, G91, G92, G93, G94, G95, G96, G97, G98
	};

	/** Every block, flattened. */
	public static Def[] all() {
		ArrayList<Def> out = new ArrayList<Def>();
		for (int g = 0; g < GROUPS.length; g++) {
			for (int i = 0; i < GROUPS[g].length; i++) {
				out.add(GROUPS[g][i]);
			}
		}
		return out.toArray(new Def[out.size()]);
	}

	// ------------------------------------------------------------------
	// wiring
	// ------------------------------------------------------------------

	/** Lists the blocks of one palette category, with a section header per group. */
	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex) {
		addToPalette(owner, paletteIndex, null, null);
	}

	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex,
			java.util.HashSet<Integer> present) {
		addToPalette(owner, paletteIndex, present, null);
	}

	/**
	 * @param present ComponentBean types the project has; a group is hidden when its
	 *                component is missing (like the real editor: no Firebase component,
	 *                no Firebase blocks).
	 */
	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex,
			java.util.HashSet<Integer> present, java.util.HashSet<Integer> presentViews) {
		if (owner == null) return;
		for (int g = 0; g < GROUPS.length; g++) {
			if (GROUP_CATEGORY[g] != paletteIndex) continue;
			int need = GROUP_REQUIRED[g];
			if (need != 0 && (present == null || !present.contains(Integer.valueOf(need)))) continue;
			// GROUP_REQUIRED_VIEW holds sequential numbers (43..96) that do NOT match the real
			// ViewBean type ids (SegmentedButton = 203, ...). Gate by the group's own name instead:
			// the group is shown when the layout has a view whose ViewBean type name equals it.
			if (GROUP_REQUIRED_VIEW[g] != 0 && !hasViewNamed(presentViews, GROUP_NAMES[g])) continue;
			try {
				owner.a(GROUP_NAMES[g], GROUP_COLOURS[g]);
			} catch (Throwable ignore) {
			}
			for (int i = 0; i < GROUPS[g].length; i++) {
				Def def = GROUPS[g][i];
				try {
					register(def, owner);
					owner.b(def.type, def.opcode);
				} catch (Throwable ignore) {
				}
			}
		}
	}

	/** True when one of the present ViewBean types has this name (case-insensitive). */
	private static boolean hasViewNamed(java.util.HashSet<Integer> presentViews, String name) {
		if (presentViews == null || name == null) return false;
		for (Integer t : presentViews) {
			if (t == null) continue;
			try {
				String tn = com.nexusteam.internal.beans.ViewBean.getViewTypeName(t.intValue());
				if (tn != null && tn.equalsIgnoreCase(name)) return true;
			} catch (Throwable ignore) {
			}
		}
		return false;
	}

	/** Hands every code template to the generator. */
	public static void registerCode(hb generator) {
		if (generator == null) return;
		for (int g = 0; g < GROUPS.length; g++) {
			for (int i = 0; i < GROUPS[g].length; i++) {
				try {
					generator.putCustomSpec(GROUPS[g][i].opcode, GROUPS[g][i].code);
				} catch (Throwable ignore) {
				}
			}
		}
	}

	/**
	 * Labels are NOT in java: every block has res/values/strings_block.xml entries
	 * {@code bl_spec_<opcode>}, which the string manager already resolves per locale.
	 * Putting the opcode in the map only enables that lookup (used when a locale file is missing).
	 */

	/**
	 * Registers one block in the three tables the editor reads:
	 * et (colour), eu (spec), kq (label — taken from strings_block.xml, so it follows the
	 * device language).
	 */
	public static void register(Def def, android.content.Context context) {
		try {
			et.registerColor(def.opcode, def.colour);
		} catch (Throwable ignore) {
		}
		try {
			eu.registerSpec(def.opcode, def.code);
		} catch (Throwable ignore) {
		}
		try {
			// slot types (string / number / boolean / component) — without this the editor
			// drew a plain string slot for every %s in the template
			eu.registerParams(def.opcode, paramsOf(def));
		} catch (Throwable ignore) {
		}
		putLabel(def, context);
	}

	/**
	 * Slot index (0-based, in template order) that is a statement body of a container block,
	 * not a value the user fills in. The editor draws those as the block's inner stack.
	 */
	private static final java.util.HashMap<String, int[]> BODY_SLOTS =
			new java.util.HashMap<String, int[]>();

	static {
		BODY_SLOTS.put("nbTmRepeat", new int[]{0});
		BODY_SLOTS.put("nbTmOnce", new int[]{0});
		BODY_SLOTS.put("nbAtRun", new int[]{0});
		BODY_SLOTS.put("nbDevRunOnUi", new int[]{1});
		BODY_SLOTS.put("nbDevDelay", new int[]{0});
		BODY_SLOTS.put("nbLxThread", new int[]{0});
		BODY_SLOTS.put("nbCtIf", new int[]{1});
		BODY_SLOTS.put("nbCtRepeat", new int[]{1});
		BODY_SLOTS.put("nbCtWhile", new int[]{1});
		BODY_SLOTS.put("nbCtTry", new int[]{0});
		BODY_SLOTS.put("nbCtThread", new int[]{0});
		BODY_SLOTS.put("nbCtOnUi", new int[]{1});
		BODY_SLOTS.put("nbCtDelay", new int[]{1});
		BODY_SLOTS.put("nbCtIfNot", new int[]{1});
		BODY_SLOTS.put("nbCtIfElse", new int[]{1, 2});
		BODY_SLOTS.put("nbCtTryCatch", new int[]{0, 1});
	}

	private static boolean isBodySlot(String opcode, int slot) {
		int[] body = BODY_SLOTS.get(opcode);
		if (body == null) return false;
		for (int i = 0; i < body.length; i++) {
			if (body[i] == slot) return true;
		}
		return false;
	}

	/**
	 * Slot types of one block, read from its code template in template order:
	 * {@code %d} number, {@code %b} boolean, {@code %m.x / %v.x / %c.x} component, {@code %s} text.
	 * The scan is the same one hb.fillTemplate() uses, so index i here is the i-th token there.
	 */
	public static java.util.ArrayList<String> paramsOf(Def def) {
		java.util.ArrayList<String> out = new java.util.ArrayList<String>();
		if (def == null || def.code == null) return out;
		String code = def.code;
		int slot = 0;
		int i = 0;
		while (i < code.length()) {
			char c = code.charAt(i);
			if (c == '%' && i + 1 < code.length()) {
				char k = code.charAt(i + 1);
				int end = -1;
				String type = null;
				if (k == 's' || k == 'd' || k == 'b') {
					end = i + 2;
					type = "%" + k;
				} else if (k == 'm' || k == 'v' || k == 'c') {
					int j = i + 2;
					if (j < code.length() && code.charAt(j) == '.') {
						j++;
						while (j < code.length()
								&& (Character.isLetterOrDigit(code.charAt(j)) || code.charAt(j) == '_')) {
							j++;
						}
						end = j;
						type = code.substring(i, j);
					}
				}
				if (end > 0) {
					if (!isBodySlot(def.opcode, slot)) out.add(type);
					slot++;
					i = end;
					continue;
				}
			}
			i++;
		}
		return out;
	}

	private static void putLabel(Def def, android.content.Context context) {
		try {
			if (kq.BL_PROFESSIONAL_LABELS == null) return;
			String text = null;
			if (context != null) {
				int id = context.getResources().getIdentifier(
						"bl_spec_" + def.opcode, "string", context.getPackageName());
				if (id != 0) text = context.getString(id);
			}
			kq.BL_PROFESSIONAL_LABELS.put(def.opcode, text != null ? text : def.opcode);
		} catch (Throwable ignore) {
		}
	}
}
