package com.nexusteam.internal;

import com.nexusteam.internal.editor.LogicEditorHelpers;

import java.util.ArrayList;

/**
 * Extra palette blocks — sirf woh blocks jo built-in palette me nahi hain.
 *
 * <p>Har block ka ek hi entry: opcode, return type, code template aur colour.
 * Template ke slots hi block ke slots hain ({@code %s} text, {@code %d} number,
 * {@code %b} boolean, {@code %m.x} component / selector), aur label ke slots
 * bilkul isi order me hone chahiye — warna editor galat slot banata hai.
 */
public final class NewBlocks {

	public static final int CAT_MATH = 4;
	public static final int CAT_OPERATOR = 3;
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

	/** Text — 23 blocks */
	private static final Def[] G0 = new Def[] {
		d("nbTxtFirstChar", "s", "String.valueOf(%s).substring(0, 1)", 0xFF1565C0),
		d("nbTxtLastChar", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); return _v.length()==0 ? String.valueOf(new char[] {  }) : _v.substring(_v.length()-1); })).get()", 0xFF1565C0),
		d("nbTxtIsNumber", "b", "%s.matches(\\\"-?\\\\\\\\d+(\\\\\\\\.\\\\\\\\d+)?\\\")", 0xFF1565C0),
		d("nbTxtIsAlpha", "b", "%s.matches(\\\"[A-Za-z]+\\\")", 0xFF1565C0),
		d("nbTxtDigitCount", "d", "%s.replaceAll(\\\"[^0-9]\\\", \\\"\\\").length()", 0xFF1565C0),
		d("nbTxtWordCount", "d", "%s.trim().split(\\\"\\\\\\\\s+\\\").length", 0xFF1565C0),
		d("nbTxtToChars", "s", "java.util.Arrays.toString(%s.toCharArray())", 0xFF1565C0),
		d("nbTxtCapitalize", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); return _v.length()==0 ? _v : Character.toUpperCase(_v.charAt(0)) + _v.substring(1); })).get()", 0xFF1565C0),
		d("nbTxtStartsWith", "b", "%s.startsWith(%s)", 0xFF1565C0),
		d("nbTxtEndsWith", "b", "%s.endsWith(%s)", 0xFF1565C0),
		d("nbTxtEqualsIgnoreCase", "b", "%s.equalsIgnoreCase(%s)", 0xFF1565C0),
		d("nbTxtCompare", "d", "%s.compareTo(%s)", 0xFF1565C0),
		d("nbTxtSplitCount", "d", "%s.split(%s).length", 0xFF1565C0),
		d("nbTxtSplitAt", "s", "%s.split(%s)[(int)%d]", 0xFF1565C0),
		d("nbTxtRepeat", "s", "new String(new char[(int)%d]).replace(\\\"\\\\\\\\0\\\", %s)", 0xFF1565C0),
		d("nbTxtPadLeft", "s", "String.format(\\\"%1$\\\" + ((int)%d) + \\\"s\\\", %s).replace(' ', '0')", 0xFF1565C0),
		d("nbTxtPadRight", "s", "String.format(\\\"%1$-\\\" + ((int)%d) + \\\"s\\\", %s)", 0xFF1565C0),
		d("nbTxtRemoveSpaces", "s", "%s.replace(\\\" \\\", \\\"\\\")", 0xFF1565C0),
		d("nbTxtKeepDigits", "s", "%s.replaceAll(\\\"[^0-9]\\\", \\\"\\\")", 0xFF1565C0),
		d("nbTxtKeepLetters", "s", "%s.replaceAll(\\\"[^A-Za-z]\\\", \\\"\\\")", 0xFF1565C0),
		d("nbTxtIsEmail", "b", "%s.matches(\\\"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\\\\\.[A-Za-z]{2,}\\\")", 0xFF1565C0),
		d("nbTxtIsPhone", "b", "%s.matches(\\\"[6-9][0-9]{9}\\\")", 0xFF1565C0),
		d("nbTxtIsUrl", "b", "%s.matches(\\\"https?://.+\\\")", 0xFF1565C0),
	};

	/** Numbers — 21 blocks */
	private static final Def[] G1 = new Def[] {
		d("nbNumCbrt", "d", "Math.cbrt(%d)", 0xFF2E7D32),
		d("nbNumSignum", "d", "Math.signum(%d)", 0xFF2E7D32),
		d("nbNumIsEven", "b", "((int)%d % 2 == 0)", 0xFF2E7D32),
		d("nbNumIsOdd", "b", "((int)%d % 2 != 0)", 0xFF2E7D32),
		d("nbNumIsPositive", "b", "(%d > 0)", 0xFF2E7D32),
		d("nbNumIsNegative", "b", "(%d < 0)", 0xFF2E7D32),
		d("nbNumIsZero", "b", "(%d == 0)", 0xFF2E7D32),
		d("nbNumDigitCount", "d", "String.valueOf((int)%d).length()", 0xFF2E7D32),
		d("nbNumReverseDigits", "d", "Integer.parseInt(new StringBuilder(String.valueOf((int)%d)).reverse().toString())", 0xFF2E7D32),
		d("nbNumFactorial", "d", "((java.util.function.Supplier<Object>)(() -> { long _r = 1; for (int _i = 2; _i <= (int)((int)%d); _i++) _r *= _i; return (double)_r; })).get()", 0xFF2E7D32),
		d("nbNumSumDigits", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = Math.abs((long)((int)%d)); long _s = 0; while (_n > 0) { _s += _n % 10; _n /= 10; } return (double)_s; })).get()", 0xFF2E7D32),
		d("nbNumHypot", "d", "Math.hypot(%d, %d)", 0xFF2E7D32),
		d("nbNumFloorMod", "d", "Math.floorMod((int)%d, (int)%d)", 0xFF2E7D32),
		d("nbNumPercentOf", "d", "((%d) * (%d) / 100.0)", 0xFF2E7D32),
		d("nbNumClamp", "d", "Math.max((double)%d, Math.min((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNumGcd", "d", "((java.util.function.Supplier<Object>)(() -> { long _x = Math.abs((long)((int)%d)), _y = Math.abs((long)( (int)%d)); while (_y != 0) { long _t = _x % _y; _x = _y; _y = _t; } return (double) _x; })).get()", 0xFF2E7D32),
		d("nbNumLcm", "d", "((java.util.function.Supplier<Object>)(() -> { long _x = Math.abs((long)((int)%d)), _y = Math.abs((long)( (int)%d)); if (_x == 0 || _y == 0) return 0.0; long _a = _x, _b = _y; while (_b != 0) { long _t = _a % _b; _a = _b; _b = _t; } return (double)(_x / _a * _y); })).get()", 0xFF2E7D32),
		d("nbNumAverage", "d", "(((%d) + (%d)) / 2.0)", 0xFF2E7D32),
		d("nbNumSumOfRange", "d", "((java.util.function.Supplier<Object>)(() -> { long _f = (long)((int)%d), _t = (long)( (int)%d); long _s = 0; if (_f <= _t) for (long _i = _f; _i <= _t; _i++) _s += _i; else for (long _i = _f; _i >= _t; _i--) _s += _i; return (double)_s; })).get()", 0xFF2E7D32),
		d("nbNumRandomBetween", "d", "((java.util.function.Supplier<Object>)(() -> { int _f = (int)((int)%d), _t = (int)( (int)%d); if (_t < _f) { int _x = _f; _f = _t; _t = _x; } return (double)(_f + new java.util.Random().nextInt(_t - _f + 1)); })).get()", 0xFF2E7D32),
		d("nbNumCompare", "d", "((java.util.function.Supplier<Object>)(() -> { double _x = (double)(%d), _y = (double)( %d); return _x < _y ? -1.0 : (_x > _y ? 1.0 : 0.0); })).get()", 0xFF2E7D32),
	};

	/** List & Map — 32 blocks */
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
		d("nbListLast", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); if (_l == null || _l.isEmpty()) return String.valueOf(new char[] {  }); Object _o = _l.get(_l.size()-1); return _o == null ? String.valueOf(new char[] {  }) : String.valueOf(_o); })).get()", 0xFF6A1B9A),
		d("nbListSub", "s", "%m.list.subList((int)%d, (int)%d).toString()", 0xFF6A1B9A),
		d("nbListMax", "d", "java.util.Collections.max(%m.list).hashCode()", 0xFF6A1B9A),
		d("nbListMin", "d", "java.util.Collections.min(%m.list).hashCode()", 0xFF6A1B9A),
		d("nbListJoin", "s", "android.text.TextUtils.join(%s, %m.list)", 0xFF6A1B9A),
		d("nbListToArray", "s", "%m.list.toArray().toString()", 0xFF6A1B9A),
		d("nbListSum", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); double _s = 0; if (_l != null) for (Object _o : _l) { try { _s += Double.parseDouble(String.valueOf(_o).trim()); } catch (Exception _e) {} } return _s; })).get()", 0xFF6A1B9A),
		d("nbListAvg", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); double _s = 0; int _n = 0; if (_l != null) for (Object _o : _l) { try { _s += Double.parseDouble(String.valueOf(_o).trim()); _n++; } catch (Exception _e) {} } return _n == 0 ? 0.0 : _s / _n; })).get()", 0xFF6A1B9A),
		d("nbListDistinct", " ", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) for (Object _x : _l) if (!_o.contains(_x)) _o.add(_x); return _o; })).get()", 0xFF6A1B9A),
		d("nbListCountOf", "d", "java.util.Collections.frequency(%m.list, %s)", 0xFF6A1B9A),
		d("nbMapRemove", " ", "%m.varMap.remove(%s);", 0xFF6A1B9A),
		d("nbMapContainsKey", "b", "%m.varMap.containsKey(%s)", 0xFF6A1B9A),
		d("nbMapContainsValue", "b", "%m.varMap.containsValue(%s)", 0xFF6A1B9A),
		d("nbMapSize", "d", "%m.varMap.size()", 0xFF6A1B9A),
		d("nbMapKeys", "s", "%m.varMap.keySet().toString()", 0xFF6A1B9A),
		d("nbMapValues", "s", "%m.varMap.values().toString()", 0xFF6A1B9A),
		d("nbMapClear", " ", "%m.varMap.clear();", 0xFF6A1B9A),
		d("nbMapIsEmpty", "b", "%m.varMap.isEmpty()", 0xFF6A1B9A),
		d("nbMapGetOrDefault", "s", "((java.util.function.Supplier<Object>)(() -> { Object _m = (Object)(%s); Object _k = (Object)( %s); Object _d = (Object)( %s); if (_m instanceof java.util.Map) { Object _v = ((java.util.Map) _m).get(_k); return _v == null ? _d : _v; } return _d; })).get()", 0xFF6A1B9A),
		d("nbMapPutAll", " ", "%m.varMap.putAll(%s);", 0xFF6A1B9A),
	};

	/** Time & File — 19 blocks */
	private static final Def[] G3 = new Def[] {
		d("nbTimeNowSeconds", "d", "(System.currentTimeMillis() / 1000L)", 0xFF00695C),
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
		d("nbTimeIsToday", "b", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _a = java.util.Calendar.getInstance(); java.util.Calendar _b = java.util.Calendar.getInstance(); _b.setTimeInMillis((long)((long)%d)); return _a.get(1) == _b.get(1) && _a.get(2) == _b.get(2) && _a.get(5) == _b.get(5); })).get()", 0xFF00695C),
		d("nbFileSize", "d", "new java.io.File(%s).length()", 0xFF00695C),
		d("nbFileName", "s", "new java.io.File(%s).getName()", 0xFF00695C),
		d("nbFilePathParent", "s", "new java.io.File(%s).getParent()", 0xFF00695C),
		d("nbFileExt", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); int _i = _v.lastIndexOf(46); return _i < 0 || _i == _v.length() - 1 ? String.valueOf(new char[] {  }) : _v.substring(_i + 1); })).get()", 0xFF00695C),
	};

	/** Device & UI — 22 blocks */
	private static final Def[] G4 = new Def[] {
		d("nbDevPaste", "s", "String.valueOf(((android.content.ClipboardManager) %m.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE)).getText())", 0xFFEF6C00),
		d("nbDevCopy", " ", "((android.content.ClipboardManager) %m.activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText(\"text\", %s));", 0xFFEF6C00),
		d("nbDevSdkInt", "d", "android.os.Build.VERSION.SDK_INT", 0xFFEF6C00),
		d("nbDevVibrate", " ", "((android.os.Vibrator) %m.activity.getSystemService(android.content.Context.VIBRATOR_SERVICE)).vibrate((long)%d);", 0xFFEF6C00),
		d("nbDevShare", " ", "%m.activity.startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_SEND).setType(\\\"text/plain\\\").putExtra(android.content.Intent.EXTRA_TEXT, %s), %s));", 0xFFEF6C00),
		d("nbDevOpenUrl", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(%s)));", 0xFFEF6C00),
		d("nbDevDial", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse(\\\"tel:\\\" + %s)));", 0xFFEF6C00),
		d("nbDevScreenWidth", "d", "%m.activity.getResources().getDisplayMetrics().widthPixels", 0xFFEF6C00),
		d("nbDevScreenHeight", "d", "%m.activity.getResources().getDisplayMetrics().heightPixels", 0xFFEF6C00),
		d("nbDevDensity", "d", "%m.activity.getResources().getDisplayMetrics().density", 0xFFEF6C00),
		d("nbDevDpToPx", "d", "(int)((%d) * %m.activity.getResources().getDisplayMetrics().density)", 0xFFEF6C00),
		d("nbDevPxToDp", "d", "(int)((%d) / %m.activity.getResources().getDisplayMetrics().density)", 0xFFEF6C00),
		d("nbDevLocale", "s", "java.util.Locale.getDefault().getLanguage()", 0xFFEF6C00),
		d("nbDevSdk", "d", "android.os.Build.VERSION.SDK_INT", 0xFFEF6C00),
		d("nbDevModel", "s", "android.os.Build.MODEL", 0xFFEF6C00),
		d("nbDevBrand", "s", "android.os.Build.BRAND", 0xFFEF6C00),
		d("nbDevIsOnline", "b", "((java.util.function.Supplier<Object>)(() -> { try { android.net.ConnectivityManager _c = (android.net.ConnectivityManager)((android.content.Context)(java.lang.Object)(%m.activity)).getSystemService(android.content.Context.CONNECTIVITY_SERVICE); android.net.NetworkInfo _i = _c.getActiveNetworkInfo(); return _i != null && _i.isConnected(); } catch (Throwable _e) { return false; } })).get()", 0xFFEF6C00),
		d("nbDevIsWifi", "b", "((java.util.function.Supplier<Object>)(() -> { try { android.net.ConnectivityManager _c = (android.net.ConnectivityManager)((android.content.Context)(java.lang.Object)(%m.activity)).getSystemService(android.content.Context.CONNECTIVITY_SERVICE); android.net.NetworkInfo _i = _c.getActiveNetworkInfo(); return _i != null && _i.getType() == android.net.ConnectivityManager.TYPE_WIFI; } catch (Throwable _e) { return false; } })).get()", 0xFFEF6C00),
		d("nbDevBattery", "d", "((java.util.function.Supplier<Object>)(() -> { try { android.content.IntentFilter _f = new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED); android.content.Intent _i = ((android.content.Context)(java.lang.Object)(%m.activity)).registerReceiver(null, _f); int _l = _i.getIntExtra(String.valueOf(new char[] { (char) 108, (char) 101, (char) 118, (char) 101, (char) 108 }), 0), _s = _i.getIntExtra(String.valueOf(new char[] { (char) 115, (char) 99, (char) 97, (char) 108, (char) 101 }), 100); return _s == 0 ? 0.0 : (double)(_l * 100 / _s); } catch (Throwable _e) { return 0.0; } })).get()", 0xFFEF6C00),
		d("nbDevUptime", "d", "android.os.SystemClock.elapsedRealtime()", 0xFFEF6C00),
		d("nbDevRandomString", "s", "java.util.UUID.randomUUID().toString()", 0xFFEF6C00),
		d("nbDevKeyboardHide", " ", "((android.view.inputmethod.InputMethodManager) %m.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(%m.activity.getWindow().getDecorView().getWindowToken(), 0);", 0xFFEF6C00),
		d("nbDevRunOnUi", " ", "%m.activity.runOnUiThread(new Runnable() { public void run() { %s } });", 0xFFEF6C00),
		d("nbDevDelay", " ", "new android.os.Handler().postDelayed(new Runnable() { public void run() { %s } }, (long)%d);", 0xFFEF6C00),
	};

	/** Convert & Logic — 40 blocks */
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
		d("nbCvUrlEncode", "s", "java.net.URLEncoder.encode(String.valueOf(%s), \\\"UTF-8\\\")", 0xFFAD1457),
		d("nbCvUrlDecode", "s", "java.net.URLDecoder.decode(String.valueOf(%s), \\\"UTF-8\\\")", 0xFFAD1457),
		d("nbCvMd5", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.security.MessageDigest _d = java.security.MessageDigest.getInstance(String.valueOf(new char[] { (char) 77, (char) 68, (char) 53 })); byte[] _b = _d.digest(String.valueOf(String.valueOf(%s)).getBytes(String.valueOf(new char[] { (char) 85, (char) 84, (char) 70, (char) 45, (char) 56 }))); StringBuilder _s = new StringBuilder(); for (byte _x : _b) _s.append(String.format(java.util.Locale.US, String.valueOf(new char[] { (char) 37, (char) 48, (char) 50, (char) 120 }), _x & 255)); return _s.toString(); } catch (Exception _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFAD1457),
		d("nbCvSha1", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.security.MessageDigest _d = java.security.MessageDigest.getInstance(String.valueOf(new char[] { (char) 83, (char) 72, (char) 65, (char) 45, (char) 49 })); byte[] _b = _d.digest(String.valueOf(String.valueOf(%s)).getBytes(String.valueOf(new char[] { (char) 85, (char) 84, (char) 70, (char) 45, (char) 56 }))); StringBuilder _s = new StringBuilder(); for (byte _x : _b) _s.append(String.format(java.util.Locale.US, String.valueOf(new char[] { (char) 37, (char) 48, (char) 50, (char) 120 }), _x & 255)); return _s.toString(); } catch (Exception _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFAD1457),
		d("nbCvSha256", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.security.MessageDigest _d = java.security.MessageDigest.getInstance(String.valueOf(new char[] { (char) 83, (char) 72, (char) 65, (char) 45, (char) 50, (char) 53, (char) 54 })); byte[] _b = _d.digest(String.valueOf(String.valueOf(%s)).getBytes(String.valueOf(new char[] { (char) 85, (char) 84, (char) 70, (char) 45, (char) 56 }))); StringBuilder _s = new StringBuilder(); for (byte _x : _b) _s.append(String.format(java.util.Locale.US, String.valueOf(new char[] { (char) 37, (char) 48, (char) 50, (char) 120 }), _x & 255)); return _s.toString(); } catch (Exception _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFAD1457),
		d("nbCvFormatNumber", "s", "new java.text.DecimalFormat(%s).format((double)%d)", 0xFFAD1457),
		d("nbCvFormatCurrency", "s", "new java.text.DecimalFormat(\\\"#,##0.00\\\").format((double)%d)", 0xFFAD1457),
		d("nbCvRound2", "d", "(Math.round((double)%d * 100.0) / 100.0)", 0xFFAD1457),
		d("nbCvIsNull", "b", "(%s == null)", 0xFFAD1457),
		d("nbCvDefaultIfNull", "s", "((java.util.function.Supplier<Object>)(() -> { Object _v = (Object)(%s); return (_v == null || String.valueOf(_v).length() == 0) ? (Object)( %s) : _v; })).get()", 0xFFAD1457),
		d("nbCvJsonGet", "s", "((java.util.function.Supplier<Object>)(() -> { try { org.json.JSONObject _o = new org.json.JSONObject(String.valueOf(String.valueOf(%s))); return _o.opt(String.valueOf( %s)); } catch (Exception _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFAD1457),
		d("nbCvJsonPut", "s", "((java.util.function.Supplier<Object>)(() -> { try { org.json.JSONObject _o = new org.json.JSONObject(String.valueOf(String.valueOf(%s))); _o.put(String.valueOf( %s), String.valueOf( %s)); return _o.toString(); } catch (Exception _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFAD1457),
		d("nbCvJsonArraySize", "d", "new org.json.JSONArray(String.valueOf(%s)).length()", 0xFFAD1457),
		d("nbCvJsonArrayItem", "s", "new org.json.JSONArray(String.valueOf(%s)).getString((int)%d)", 0xFFAD1457),
		d("nbCvRandomColor", "s", "((java.util.function.Supplier<Object>)(() -> { int _c = 0xFF000000 | new java.util.Random().nextInt(0x00FFFFFF); return String.format(java.util.Locale.US, String.valueOf(new char[] { (char) 35, (char) 37, (char) 48, (char) 56, (char) 88 }), _c); })).get()", 0xFFAD1457),
		d("nbCvColorToHex", "s", "String.format(\\\"#%06X\\\", (0xFFFFFF & (int)%d))", 0xFFAD1457),
		d("nbCvHexToColor", "d", "android.graphics.Color.parseColor(String.valueOf(%s))", 0xFFAD1457),
		d("nbCvAlphaOfColor", "d", "android.graphics.Color.alpha((int)%d)", 0xFFAD1457),
		d("nbCvRedOfColor", "d", "android.graphics.Color.red((int)%d)", 0xFFAD1457),
		d("nbCvGreenOfColor", "d", "android.graphics.Color.green((int)%d)", 0xFFAD1457),
		d("nbCvBlueOfColor", "d", "android.graphics.Color.blue((int)%d)", 0xFFAD1457),
		d("nbCvRandomPick", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _v = new String[] { new String[] { %s, %s, %s } }; return _v.length == 0 ? String.valueOf(new char[] {  }) : _v[new java.util.Random().nextInt(_v.length)]; })).get()", 0xFFAD1457),
		d("nbCvCoalesce", "s", "((java.util.function.Supplier<Object>)(() -> { Object[] _v = new Object[] { %s, %s, %s }; for (Object _o : _v) if (_o != null && String.valueOf(_o).length() > 0) return _o; return String.valueOf(new char[] {  }); })).get()", 0xFFAD1457),
		d("nbCvBetween", "b", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)(%d), _f = (double)( %d), _t = (double)( %d); return _v >= _f && _v <= _t; })).get()", 0xFFAD1457),
		d("nbCvInList", "b", "java.util.Arrays.asList(%s, %s, %s).contains(%s)", 0xFFAD1457),
		d("nbCvDefaultNumber", "d", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)(%d); return _v == 0 ? (double)( %d) : _v; })).get()", 0xFFAD1457),
		d("nbCvSafeDivide", "d", "((java.util.function.Supplier<Object>)(() -> { double _b = (double)(%d); return _b == 0 ? 0.0 : (double)( %d) / _b; })).get()", 0xFFAD1457),
		d("nbCvCounter", "d", "((java.util.function.Supplier<Object>)(() -> { try { return (double) ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).getInt(String.valueOf(%s), 0); } catch (Throwable _e) { return 0.0; } })).get()", 0xFFAD1457),
		d("nbCvIncrementCounter", "d", "((java.util.function.Supplier<Object>)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); int _n = _p.getInt(String.valueOf(%s), 0) + 1; _p.edit().putInt(String.valueOf(%s), _n).apply(); return (double) _n; } catch (Throwable _e) { return 0.0; } })).get()", 0xFFAD1457),
		d("nbCvResetCounter", " ", "((Runnable)(() -> { try { ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).edit().remove(String.valueOf(%s)).apply(); } catch (Throwable _e) {} })).run();", 0xFFAD1457),
		d("nbCvRestart", " ", "%m.activity.recreate();", 0xFFAD1457),
	};

	/** Number tools — 39 blocks */
	private static final Def[] G6 = new Def[] {
		d("nbNxMedian", "d", "((java.util.function.Supplier<Object>)(() -> { double[] _v = new double[] { new double[] { %d, %d, %d } }; java.util.Arrays.sort(_v); int _n = _v.length; return _n % 2 == 1 ? _v[_n/2] : (_v[_n/2 - 1] + _v[_n/2]) / 2.0; })).get()", 0xFF2E7D32),
		d("nbNxStdDev", "d", "((java.util.function.Supplier<Object>)(() -> { double[] _v = new double[] { new double[] { %d, %d, %d } }; double _s = 0; for (double _x : _v) _s += _x; double _m = _s / _v.length; double _q = 0; for (double _x : _v) _q += (_x - _m) * (_x - _m); return Math.sqrt(_q / _v.length); })).get()", 0xFF2E7D32),
		d("nbNxVariance", "d", "((java.util.function.Supplier<Object>)(() -> { double[] _v = new double[] { new double[] { %d, %d, %d } }; double _s = 0; for (double _x : _v) _s += _x; double _m = _s / _v.length; double _q = 0; for (double _x : _v) _q += (_x - _m) * (_x - _m); return _q / _v.length; })).get()", 0xFF2E7D32),
		d("nbNxSum3", "d", "((double)%d + (double)%d + (double)%d)", 0xFF2E7D32),
		d("nbNxProduct3", "d", "((double)%d * (double)%d * (double)%d)", 0xFF2E7D32),
		d("nbNxPercentChange", "d", "(((double)%d - (double)%d) / (double)%d * 100.0)", 0xFF2E7D32),
		d("nbNxRatio", "d", "((double)%d / (double)%d)", 0xFF2E7D32),
		d("nbNxRemainder", "d", "((long)%d % (long)%d)", 0xFF2E7D32),
		d("nbNxIsMultiple", "b", "((long)%d % (long)%d == 0)", 0xFF2E7D32),
		d("nbNxNextMultiple", "d", "(((java.util.function.Supplier<Object>)(() -> { long _a = (long)((long)%d), _b = (long)( (long)%d); if (_b == 0) return 0.0; return (double)((_a + _b - 1) / _b); })).get() * (long)%d)", 0xFF2E7D32),
		d("nbNxRoundUpTo", "d", "(((java.util.function.Supplier<Object>)(() -> { long _a = (long)((long)%d), _b = (long)( (long)%d); if (_b == 0) return 0.0; return (double)((_a + _b - 1) / _b); })).get() * (long)%d)", 0xFF2E7D32),
		d("nbNxClampPercent", "d", "Math.max(0.0, Math.min(100.0, (double)%d))", 0xFF2E7D32),
		d("nbNxFormatBytes", "s", "((java.util.function.Supplier<Object>)(() -> { long _b = (long)((long)%d); String[] _u = new String[] { String.valueOf((char) 66), String.valueOf(new char[] { (char) 75, (char) 66 }), String.valueOf(new char[] { (char) 77, (char) 66 }), String.valueOf(new char[] { (char) 71, (char) 66 }), String.valueOf(new char[] { (char) 84, (char) 66 }) }; int _i = 0; double _v = (double) _b; while (_v >= 1024 && _i < _u.length - 1) { _v /= 1024; _i++; } return (_i == 0 ? String.valueOf((long) _v) : String.format(java.util.Locale.US, String.valueOf(new char[] { (char) 37, (char) 46, (char) 49, (char) 102 }), _v)) + (char) 32 + _u[_i]; })).get()", 0xFF2E7D32),
		d("nbNxFormatTimeAgo", "s", "((java.util.function.Supplier<Object>)(() -> { long _t = (long)((long)%d); long _d = (System.currentTimeMillis() - _t) / 1000; if (_d < 0) _d = 0; if (_d < 60) return _d + String.valueOf(new char[] { (char) 115, (char) 32, (char) 97, (char) 103, (char) 111 }); if (_d < 3600) return (_d / 60) + String.valueOf(new char[] { (char) 109, (char) 32, (char) 97, (char) 103, (char) 111 }); if (_d < 86400) return (_d / 3600) + String.valueOf(new char[] { (char) 104, (char) 32, (char) 97, (char) 103, (char) 111 }); return (_d / 86400) + String.valueOf(new char[] { (char) 100, (char) 32, (char) 97, (char) 103, (char) 111 }); })).get()", 0xFF2E7D32),
		d("nbNxFormatDuration", "s", "((java.util.function.Supplier<Object>)(() -> { long _s = (long)((long)%d); long _h = _s / 3600, _m = (_s % 3600) / 60, _c = _s % 60; return (_h < 10 ? String.valueOf((char) 48) : String.valueOf(new char[] {  })) + _h + (char) 58 + (_m < 10 ? String.valueOf((char) 48) : String.valueOf(new char[] {  })) + _m + (char) 58 + (_c < 10 ? String.valueOf((char) 48) : String.valueOf(new char[] {  })) + _c; })).get()", 0xFF2E7D32),
		d("nbNxPow10", "d", "Math.pow(10.0, (double)%d)", 0xFF2E7D32),
		d("nbNxDigitAt", "d", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(Math.abs((long)((long)%d))); int _i = (int)( (int)%d); return _i >= 0 && _i < _v.length() ? (double)(_v.charAt(_i) - 48) : 0.0; })).get()", 0xFF2E7D32),
		d("nbNxSumToN", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = (long)(%d); return (double)(_n*(_n+1)/2); })).get()", 0xFF2E7D32),
		d("nbNxIsPrime", "b", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)((int)%d); if (_n < 2) return false; for (int _i = 2; (long)_i*_i <= _n; _i++) if (_n % _i == 0) return false; return true; })).get()", 0xFF2E7D32),
		d("nbNxNextPrime", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = (long)((int)%d) + 1; while (true) { boolean _p = _n >= 2; for (long _i = 2; _i * _i <= _n; _i++) if (_n % _i == 0) { _p = false; break; } if (_p) return (double)_n; _n++; } })).get()", 0xFF2E7D32),
		d("nbNxFibonacci", "d", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)((int)%d); long _a = 0, _b = 1; for (int _i = 0; _i < _n; _i++) { long _t = _a + _b; _a = _b; _b = _t; } return (double)_a; })).get()", 0xFF2E7D32),
		d("nbNxGcd3", "d", "((java.util.function.Supplier<Object>)(() -> { long _a = Math.abs((long)((int)%d)), _b = Math.abs((long)((int)%d)), _c = Math.abs((long)((int)%d)); long _x = _a, _y = _b; while (_y != 0) { long _t = _x % _y; _x = _y; _y = _t; } _y = _c; while (_y != 0) { long _t = _x % _y; _x = _y; _y = _t; } return (double) _x; })).get()", 0xFF2E7D32),
		d("nbNxDegreesToCompass", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _d = new String[] { String.valueOf((char) 78), String.valueOf(new char[] { (char) 78, (char) 69 }), String.valueOf((char) 69), String.valueOf(new char[] { (char) 83, (char) 69 }), String.valueOf((char) 83), String.valueOf(new char[] { (char) 83, (char) 87 }), String.valueOf((char) 87), String.valueOf(new char[] { (char) 78, (char) 87 }) }; double _v = (double)((double)%d) % 360.0; if (_v < 0) _v += 360.0; return _d[(int) Math.round(_v / 45.0) % 8]; })).get()", 0xFF2E7D32),
		d("nbNxMapRange", "d", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)((double)%d), _a = (double)( (double)%d), _b = (double)( (double)%d), _c = (double)( (double)%d), _d = (double)( (double)%d); if (_b == _a) return _c; return _c + (_v - _a) * (_d - _c) / (_b - _a); })).get()", 0xFF2E7D32),
		d("nbNxIsBetween", "b", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)(%d), _f = (double)( %d), _t = (double)( %d); return _v >= _f && _v <= _t; })).get()", 0xFF2E7D32),
		d("nbNxMinOf3", "d", "Math.min((double)%d, Math.min((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNxMaxOf3", "d", "Math.max((double)%d, Math.max((double)%d, (double)%d))", 0xFF2E7D32),
		d("nbNxAbsDiff", "d", "Math.abs((double)%d - (double)%d)", 0xFF2E7D32),
		d("nbNxSign", "s", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)(%d); return _v > 0 ? String.valueOf((char) 43) : (_v < 0 ? String.valueOf((char) 45) : String.valueOf((char) 48)); })).get()", 0xFF2E7D32),
		d("nbNxZeroPad", "s", "String.format(\\\"%1$0\\\" + ((int)%d) + \\\"d\\\", (int)%d)", 0xFF2E7D32),
		d("nbNxToWords", "s", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)((int)%d); String[] _o = new String[] { String.valueOf(new char[] { (char) 122, (char) 101, (char) 114, (char) 111 }), String.valueOf(new char[] { (char) 111, (char) 110, (char) 101 }), String.valueOf(new char[] { (char) 116, (char) 119, (char) 111 }), String.valueOf(new char[] { (char) 116, (char) 104, (char) 114, (char) 101, (char) 101 }), String.valueOf(new char[] { (char) 102, (char) 111, (char) 117, (char) 114 }), String.valueOf(new char[] { (char) 102, (char) 105, (char) 118, (char) 101 }), String.valueOf(new char[] { (char) 115, (char) 105, (char) 120 }), String.valueOf(new char[] { (char) 115, (char) 101, (char) 118, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 101, (char) 105, (char) 103, (char) 104, (char) 116 }), String.valueOf(new char[] { (char) 110, (char) 105, (char) 110, (char) 101 }), String.valueOf(new char[] { (char) 116, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 101, (char) 108, (char) 101, (char) 118, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 116, (char) 119, (char) 101, (char) 108, (char) 118, (char) 101 }), String.valueOf(new char[] { (char) 116, (char) 104, (char) 105, (char) 114, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 102, (char) 111, (char) 117, (char) 114, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 102, (char) 105, (char) 102, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 115, (char) 105, (char) 120, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 115, (char) 101, (char) 118, (char) 101, (char) 110, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 101, (char) 105, (char) 103, (char) 104, (char) 116, (char) 101, (char) 101, (char) 110 }), String.valueOf(new char[] { (char) 110, (char) 105, (char) 110, (char) 101, (char) 116, (char) 101, (char) 101, (char) 110 }) }; String[] _t = new String[] { String.valueOf(new char[] {  }), String.valueOf(new char[] {  }), String.valueOf(new char[] { (char) 116, (char) 119, (char) 101, (char) 110, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 116, (char) 104, (char) 105, (char) 114, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 102, (char) 111, (char) 114, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 102, (char) 105, (char) 102, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 115, (char) 105, (char) 120, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 115, (char) 101, (char) 118, (char) 101, (char) 110, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 101, (char) 105, (char) 103, (char) 104, (char) 116, (char) 121 }), String.valueOf(new char[] { (char) 110, (char) 105, (char) 110, (char) 101, (char) 116, (char) 121 }) }; if (_n == 0) return _o[0]; if (_n < 20) return _o[_n]; if (_n < 100) return _t[_n/10] + (_n % 10 == 0 ? String.valueOf(new char[] {  }) : String.valueOf((char) 45) + _o[_n%10]); if (_n < 1000) return _o[_n/100] + String.valueOf(new char[] { (char) 32, (char) 104, (char) 117, (char) 110, (char) 100, (char) 114, (char) 101, (char) 100 }) + (_n % 100 == 0 ? String.valueOf(new char[] {  }) : String.valueOf((char) 32) + (_n % 100 < 20 ? _o[_n%100] : _t[(_n%100)/10] + ((_n%100) % 10 == 0 ? String.valueOf(new char[] {  }) : String.valueOf((char) 45) + _o[(_n%100)%10]))); return String.valueOf(_n); })).get()", 0xFF2E7D32),
		d("nbNxOrdinal", "s", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)((int)%d); int _m = _n % 100; if (_m >= 11 && _m <= 13) return _n + String.valueOf(new char[] { (char) 116, (char) 104 }); switch (_n % 10) { case 1: return _n + String.valueOf(new char[] { (char) 115, (char) 116 }); case 2: return _n + String.valueOf(new char[] { (char) 110, (char) 100 }); case 3: return _n + String.valueOf(new char[] { (char) 114, (char) 100 }); default: return _n + String.valueOf(new char[] { (char) 116, (char) 104 }); } })).get()", 0xFF2E7D32),
		d("nbNxStep", "d", "((java.util.function.Supplier<Object>)(() -> { double _v = (double)((double)%d), _s = (double)( (double)%d), _f = (double)( (double)%d); if (_s == 0) return _v; return Math.round(_v / _s) * _s; })).get()", 0xFF2E7D32),
		d("nbNxSumEvenTo", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = (long)((int)%d); long _s = 0; for (long _i = 0; _i <= _n; _i += 2) _s += _i; return (double)_s; })).get()", 0xFF2E7D32),
		d("nbNxSumOddTo", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = (long)((int)%d); long _s = 0; for (long _i = 1; _i <= _n; _i += 2) _s += _i; return (double)_s; })).get()", 0xFF2E7D32),
		d("nbNxCountDivisors", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = Math.abs((long)((int)%d)); long _c = 0; for (long _i = 1; _i * _i <= _n; _i++) if (_n % _i == 0) _c += (_i * _i == _n) ? 1 : 2; return (double)_c; })).get()", 0xFF2E7D32),
		d("nbNxSumDivisors", "d", "((java.util.function.Supplier<Object>)(() -> { long _n = Math.abs((long)((int)%d)); long _s = 0; for (long _i = 1; _i <= _n; _i++) if (_n % _i == 0) _s += _i; return (double)_s; })).get()", 0xFF2E7D32),
		d("nbNxIsPerfectSquare", "b", "((java.util.function.Supplier<Object>)(() -> { long _n = (long)((int)%d); if (_n < 0) return false; long _r = (long)Math.sqrt(_n); return _r*_r == _n; })).get()", 0xFF2E7D32),
		d("nbNxSqrtInt", "d", "((int) Math.sqrt((double)%d))", 0xFF2E7D32),
	};

	/** Text tools — 45 blocks */
	private static final Def[] G7 = new Def[] {
		d("nbTxRegexMatch", "b", "java.util.regex.Pattern.compile(%s).matcher(%s).find()", 0xFF1565C0),
		d("nbTxRegexExtract", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.regex.Matcher _m = java.util.regex.Pattern.compile(String.valueOf(%s)).matcher(String.valueOf( %s)); return _m.find() ? (_m.groupCount() > 0 ? _m.group(1) : _m.group()) : String.valueOf(new char[] {  }); })).get()", 0xFF1565C0),
		d("nbTxRegexAll", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.regex.Matcher _m = java.util.regex.Pattern.compile(String.valueOf(%s)).matcher(String.valueOf( %s)); java.util.List<Object> _o = new java.util.ArrayList<Object>(); while (_m.find()) _o.add(_m.group()); return _o; })).get()", 0xFF1565C0),
		d("nbTxRemoveRegex", "s", "%s.replaceAll(%s, \\\"\\\")", 0xFF1565C0),
		d("nbTxEscapeRegex", "s", "java.util.regex.Pattern.quote(%s)", 0xFF1565C0),
		d("nbTxSnakeCase", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93, (char) 43 })); StringBuilder _b = new StringBuilder(); for (String _x : _w) { if (_x.length()==0) continue; if (_b.length()>0) _b.append((char) 95); _b.append(_x.toLowerCase(java.util.Locale.US)); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxCamelCase", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93, (char) 43 })); StringBuilder _b = new StringBuilder(); for (int _i = 0; _i < _w.length; _i++) { if (_w[_i].length()==0) continue; String _x = _w[_i].toLowerCase(java.util.Locale.US); if (_b.length()==0) _b.append(_x); else _b.append(Character.toUpperCase(_x.charAt(0))).append(_x.substring(1)); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxKebabCase", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93, (char) 43 })); StringBuilder _b = new StringBuilder(); for (String _x : _w) { if (_x.length()==0) continue; if (_b.length()>0) _b.append((char) 45); _b.append(_x.toLowerCase(java.util.Locale.US)); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxTitleCase", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 92, (char) 115, (char) 43 })); StringBuilder _b = new StringBuilder(); for (String _x : _w) { if (_b.length()>0) _b.append((char) 32); if (_x.length()>0) { _b.append(Character.toUpperCase(_x.charAt(0))); _b.append(_x.substring(1).toLowerCase(java.util.Locale.US)); } } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxCountWords", "d", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s).trim(); return _v.length() == 0 ? 0.0 : (double) _v.split(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93, (char) 43 })).length; })).get()", 0xFF1565C0),
		d("nbTxCountChar", "d", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); String _k = String.valueOf( %s); int _n = 0; for (int _i = 0; _i < _v.length(); _i++) if (_k.indexOf(_v.charAt(_i)) >= 0) _n++; return (double) _n; })).get()", 0xFF1565C0),
		d("nbTxCountLines", "d", "%s.split(\\\"\\\\n\\\").length", 0xFF1565C0),
		d("nbTxFirstLine", "s", "%s.split(\\\"\\\\n\\\")[0]", 0xFF1565C0),
		d("nbTxLastLine", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _l = String.valueOf(%s).split(String.valueOf((char) 10)); return _l.length == 0 ? String.valueOf(new char[] {  }) : _l[_l.length-1]; })).get()", 0xFF1565C0),
		d("nbTxTruncate", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); int _n = (int)( (int)%d); return _n >= 0 && _v.length() > _n ? _v.substring(0, _n) : _v; })).get()", 0xFF1565C0),
		d("nbTxEllipsis", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); int _n = (int)( (int)%d); return _n >= 0 && _v.length() > _n ? _v.substring(0, _n) + String.valueOf(new char[] { (char) 46, (char) 46, (char) 46 }) : _v; })).get()", 0xFF1565C0),
		d("nbTxMaskEmail", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); int _at = _v.indexOf(64); if (_at <= 0) return _v; return _v.charAt(0) + String.valueOf(new char[] { (char) 42, (char) 42, (char) 42 }) + _v.substring(_at); })).get()", 0xFF1565C0),
		d("nbTxMaskPhone", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); return _v.length() <= 4 ? _v : String.valueOf(new char[] { (char) 42, (char) 42 }) + _v.substring(_v.length()-4); })).get()", 0xFF1565C0),
		d("nbTxInitials", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 92, (char) 115, (char) 43 })); StringBuilder _b = new StringBuilder(); for (String _x : _w) { if (_x.length()>0) _b.append(Character.toUpperCase(_x.charAt(0))); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxWrapText", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); int _n = (int)( (int)%d); if (_n <= 0) return _v; StringBuilder _b = new StringBuilder(); for (int _i = 0; _i < _v.length(); _i++) { if (_i > 0 && _i % _n == 0) _b.append((char) 10); _b.append(_v.charAt(_i)); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxRemoveDiacritics", "s", "java.text.Normalizer.normalize(%s, java.text.Normalizer.Form.NFD).replaceAll(\\\"\\\\\\\\p{M}\\\", \\\"\\\")", 0xFF1565C0),
		d("nbTxAsciiOnly", "s", "%s.replaceAll(\\\"[^\\\\\\\\x00-\\\\\\\\x7F]\\\", \\\"\\\")", 0xFF1565C0),
		d("nbTxNormalizeSpace", "s", "%s.trim().replaceAll(\\\"\\\\\\\\s+\\\", \\\" \\\")", 0xFF1565C0),
		d("nbTxCompareNatural", "d", "((java.util.function.Supplier<Object>)(() -> { String _x = String.valueOf(%s), _y = String.valueOf( %s); int _n = Math.min(_x.length(), _y.length()); for (int _i = 0; _i < _n; _i++) { char _a = _x.charAt(_i), _b = _y.charAt(_i); if (_a != _b) return (double)(_a - _b); } return (double)(_x.length() - _y.length()); })).get()", 0xFF1565C0),
		d("nbTxSimilarity", "d", "((java.util.function.Supplier<Object>)(() -> { String _x = String.valueOf(%s), _y = String.valueOf( %s); int _n = _x.length(), _m = _y.length(); if (_n == 0 && _m == 0) return 100.0; int[] _p = new int[_m + 1]; for (int _j = 0; _j <= _m; _j++) _p[_j] = _j; for (int _i = 1; _i <= _n; _i++) { int _prev = _p[0]; _p[0] = _i; for (int _j = 1; _j <= _m; _j++) { int _t = _p[_j]; _p[_j] = Math.min(Math.min(_p[_j] + 1, _p[_j-1] + 1), _prev + (_x.charAt(_i-1) == _y.charAt(_j-1) ? 0 : 1)); _prev = _t; } } int _d = _p[_m]; int _max = Math.max(_n, _m); return _max == 0 ? 100.0 : (1.0 - (double) _d / _max) * 100.0; })).get()", 0xFF1565C0),
		d("nbTxLevenshtein", "d", "((java.util.function.Supplier<Object>)(() -> { String _x = String.valueOf(%s), _y = String.valueOf( %s); int _n = _x.length(), _m = _y.length(); int[] _p = new int[_m + 1]; for (int _j = 0; _j <= _m; _j++) _p[_j] = _j; for (int _i = 1; _i <= _n; _i++) { int _prev = _p[0]; _p[0] = _i; for (int _j = 1; _j <= _m; _j++) { int _t = _p[_j]; _p[_j] = Math.min(Math.min(_p[_j] + 1, _p[_j-1] + 1), _prev + (_x.charAt(_i-1) == _y.charAt(_j-1) ? 0 : 1)); _prev = _t; } } return (double) _p[_m]; })).get()", 0xFF1565C0),
		d("nbTxCommonPrefix", "s", "((java.util.function.Supplier<Object>)(() -> { String _x = String.valueOf(%s), _y = String.valueOf( %s); int _i = 0; while (_i < _x.length() && _i < _y.length() && _x.charAt(_i) == _y.charAt(_i)) _i++; return _x.substring(0, _i); })).get()", 0xFF1565C0),
		d("nbTxContainsAny", "b", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); String[] _p = new String[] {  new String[] { %s, %s } }; for (String _q : _p) if (_q != null && _q.length() > 0 && _v.contains(_q)) return true; return false; })).get()", 0xFF1565C0),
		d("nbTxStartsAny", "b", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); String[] _p = new String[] {  new String[] { %s, %s } }; for (String _q : _p) if (_q != null && _q.length() > 0 && _v.startsWith(_q)) return true; return false; })).get()", 0xFF1565C0),
		d("nbTxReverseWords", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _w = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 92, (char) 115, (char) 43 })); StringBuilder _b = new StringBuilder(); for (int _i = _w.length-1; _i >= 0; _i--) { if (_b.length()>0) _b.append((char) 32); _b.append(_w[_i]); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxShuffleChars", "s", "((java.util.function.Supplier<Object>)(() -> { char[] _c = String.valueOf(%s).toCharArray(); java.util.Random _r = new java.util.Random(); for (int _i = _c.length - 1; _i > 0; _i--) { int _j = _r.nextInt(_i + 1); char _t = _c[_i]; _c[_i] = _c[_j]; _c[_j] = _t; } return new String(_c); })).get()", 0xFF1565C0),
		d("nbTxSoundex", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s).toUpperCase(java.util.Locale.US); if (_v.length() == 0) return String.valueOf(new char[] {  }); StringBuilder _b = new StringBuilder(); _b.append(_v.charAt(0)); int _last = -1; for (int _i = 1; _i < _v.length() && _b.length() < 4; _i++) { char _c = _v.charAt(_i); int _d = (_c==66||_c==70||_c==80||_c==86)?1:(_c==67||_c==71||_c==74||_c==75||_c==81||_c==83||_c==88||_c==90)?2:(_c==68||_c==84)?3:(_c==76)?4:(_c==77||_c==78)?5:(_c==82)?6:0; if (_d > 0 && _d != _last) _b.append((char)(48 + _d)); _last = _d; } while (_b.length() < 4) _b.append((char) 48); return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxToRoman", "s", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)((int)%d); if (_n <= 0) return String.valueOf(new char[] {  }); int[] _v = new int[] { 1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1 }; String[] _s = new String[] { String.valueOf((char) 77), String.valueOf(new char[] { (char) 67, (char) 77 }), String.valueOf((char) 68), String.valueOf(new char[] { (char) 67, (char) 68 }), String.valueOf((char) 67), String.valueOf(new char[] { (char) 88, (char) 67 }), String.valueOf((char) 76), String.valueOf(new char[] { (char) 88, (char) 76 }), String.valueOf((char) 88), String.valueOf(new char[] { (char) 73, (char) 88 }), String.valueOf((char) 86), String.valueOf(new char[] { (char) 73, (char) 86 }), String.valueOf((char) 73) }; StringBuilder _b = new StringBuilder(); for (int _i = 0; _i < _v.length; _i++) while (_n >= _v[_i]) { _b.append(_s[_i]); _n -= _v[_i]; } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxFromRoman", "d", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s).toUpperCase(java.util.Locale.US); int _o = 0; for (int _i = 0; _i < _v.length(); _i++) { int _c = _v.charAt(_i) == 73 ? 1 : _v.charAt(_i) == 86 ? 5 : _v.charAt(_i) == 88 ? 10 : _v.charAt(_i) == 76 ? 50 : _v.charAt(_i) == 67 ? 100 : _v.charAt(_i) == 68 ? 500 : _v.charAt(_i) == 77 ? 1000 : 0; int _n = (_i + 1 < _v.length()) ? (_v.charAt(_i+1) == 73 ? 1 : _v.charAt(_i+1) == 86 ? 5 : _v.charAt(_i+1) == 88 ? 10 : _v.charAt(_i+1) == 76 ? 50 : _v.charAt(_i+1) == 67 ? 100 : _v.charAt(_i+1) == 68 ? 500 : _v.charAt(_i+1) == 77 ? 1000 : 0) : 0; _o += (_c < _n) ? -_c : _c; } return (double) _o; })).get()", 0xFF1565C0),
		d("nbTxBinaryToText", "s", "((java.util.function.Supplier<Object>)(() -> { String[] _p = String.valueOf(%s).trim().split(String.valueOf(new char[] { (char) 91, (char) 94, (char) 48, (char) 49, (char) 93, (char) 43 })); StringBuilder _b = new StringBuilder(); for (String _s : _p) { if (_s.length() == 0) continue; _b.append((char) Integer.parseInt(_s, 2)); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxTextToBinary", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); StringBuilder _b = new StringBuilder(); for (char _c : _v.toCharArray()) { String _s = Integer.toBinaryString(_c); while (_s.length() < 8) _s = String.valueOf((char) 48) + _s; if (_b.length() > 0) _b.append((char) 32); _b.append(_s); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxRot13", "s", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s); StringBuilder _b = new StringBuilder(); for (char _c : _v.toCharArray()) { if (_c >= 97 && _c <= 122) _c = (char)((_c - 97 + 13) % 26 + 97); else if (_c >= 65 && _c <= 90) _c = (char)((_c - 65 + 13) % 26 + 90 - 25); _b.append(_c); } return _b.toString(); })).get()", 0xFF1565C0),
		d("nbTxCharAt", "s", "String.valueOf(%s.charAt((int)%d))", 0xFF1565C0),
		d("nbTxCharCode", "d", "((int) %s.charAt((int)%d))", 0xFF1565C0),
		d("nbTxFromCharCode", "s", "String.valueOf((char)(int)%d)", 0xFF1565C0),
		d("nbTxJoinLines", "s", "android.text.TextUtils.join(\\\"\\\\n\\\", %s)", 0xFF1565C0),
		d("nbTxStripHtml", "s", "android.text.Html.fromHtml(%s).toString()", 0xFF1565C0),
		d("nbTxToHtml", "s", "android.text.Html.toHtml(android.text.SpannableString.valueOf(%s))", 0xFF1565C0),
		d("nbTxIsPalindrome", "b", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s).replaceAll(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93 }), String.valueOf(new char[] {  })).toLowerCase(java.util.Locale.US); return _v.equals(new StringBuilder(_v).reverse().toString()); })).get()", 0xFF1565C0),
		d("nbTxAnagram", "b", "((java.util.function.Supplier<Object>)(() -> { char[] _x = String.valueOf(%s).replaceAll(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93 }), String.valueOf(new char[] {  })).toLowerCase(java.util.Locale.US).toCharArray(); char[] _y = String.valueOf( %s).replaceAll(String.valueOf(new char[] { (char) 91, (char) 94, (char) 65, (char) 45, (char) 90, (char) 97, (char) 45, (char) 122, (char) 48, (char) 45, (char) 57, (char) 93 }), String.valueOf(new char[] {  })).toLowerCase(java.util.Locale.US).toCharArray(); java.util.Arrays.sort(_x); java.util.Arrays.sort(_y); return java.util.Arrays.equals(_x, _y); })).get()", 0xFF1565C0),
	};

	/** Async & Android — 78 blocks */
	private static final Def[] G8 = new Def[] {
		d("nbLxAddIfMissing", " ", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); Object _v = (Object)( %s); if (_l != null && !_l.contains(_v)) _l.add(_v); return _l; })).get();", 0xFF00838F),
		d("nbLxRemoveAll", " ", "%m.list.removeAll(%m.list);", 0xFF00838F),
		d("nbLxRetainAll", " ", "%m.list.retainAll(%m.list);", 0xFF00838F),
		d("nbLxSwap", " ", "java.util.Collections.swap(%m.list, (int)%d, (int)%d);", 0xFF00838F),
		d("nbLxRotate", " ", "java.util.Collections.rotate(%m.list, (int)%d);", 0xFF00838F),
		d("nbLxFill", " ", "java.util.Collections.fill(%m.list, %s);", 0xFF00838F),
		d("nbLxIndexOfLast", "d", "%m.list.lastIndexOf(%s)", 0xFF00838F),
		d("nbLxAnyMatch", "b", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); if (_l != null) for (Object _x : _l) if (String.valueOf(_x).matches(String.valueOf( %s))) return true; return false; })).get()", 0xFF00838F),
		d("nbLxAllMatch", "b", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); if (_l != null) for (Object _x : _l) if (!String.valueOf(_x).matches(String.valueOf( %s))) return false; return true; })).get()", 0xFF00838F),
		d("nbLxFilter", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) for (Object _x : _l) if (String.valueOf(_x).matches(String.valueOf( %s))) _o.add(_x); return _o; })).get()", 0xFF00838F),
		d("nbLxMapJoin", "s", "((java.util.function.Supplier<Object>)(() -> { Object _m = (Object)(%m.varMap); StringBuilder _b = new StringBuilder(); if (_m instanceof java.util.Map) for (Object _v : ((java.util.Map) _m).values()) { if (_b.length() > 0) _b.append(String.valueOf( %s)); _b.append(String.valueOf(_v)); } return _b.toString(); })).get()", 0xFF00838F),
		d("nbLxToList", "s", "new java.util.ArrayList<String>(java.util.Arrays.asList(%s))", 0xFF00838F),
		d("nbLxSplitToList", "s", "new java.util.ArrayList<String>(java.util.Arrays.asList(%s.split(%s)))", 0xFF00838F),
		d("nbLxCountIf", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _n = 0; if (_l != null) for (Object _x : _l) if (String.valueOf(_x).matches(String.valueOf( %s))) _n++; return (double) _n; })).get()", 0xFF00838F),
		d("nbLxGroupBy", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _n = Math.max(1, (int)( (int)%d)); java.util.Map<Integer,Object> _o = new java.util.LinkedHashMap<Integer,Object>(); if (_l != null) for (int _i = 0; _i < _l.size(); _i++) { int _g = _i / _n; Object _v = _o.get(_g); if (_v == null) { _v = new java.util.ArrayList<Object>(); _o.put(_g, _v); } ((java.util.List) _v).add(_l.get(_i)); } return _o; })).get()", 0xFF00838F),
		d("nbLxSlice", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _f = (int)( (int)%d), _t = (int)( (int)%d); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) { if (_f < 0) _f = 0; if (_t > _l.size()) _t = _l.size(); for (int _i = _f; _i < _t; _i++) _o.add(_l.get(_i)); } return _o; })).get()", 0xFF00838F),
		d("nbLxChunk", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _n = (int)( (int)%d); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null && _n > 0) for (int _i = 0; _i < _l.size(); _i += _n) _o.add(new java.util.ArrayList<Object>(_l.subList(_i, Math.min(_l.size(), _i + _n)))); return _o; })).get()", 0xFF00838F),
		d("nbLxRemoveDuplicates", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) for (Object _x : _l) if (!_o.contains(_x)) _o.add(_x); return _o; })).get()", 0xFF00838F),
		d("nbLxSortDesc", " ", "java.util.Collections.sort(%m.list, java.util.Collections.reverseOrder());", 0xFF00838F),
		d("nbLxSortByLength", " ", "java.util.Collections.sort(%m.list, new java.util.Comparator<String>() { public int compare(String a, String b) { return a.length() - b.length(); } });", 0xFF00838F),
		d("nbLxFirstN", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _n = (int)( (int)%d); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) for (int _i = 0; _i < _l.size() && _i < _n; _i++) _o.add(_l.get(_i)); return _o; })).get()", 0xFF00838F),
		d("nbLxLastN", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); int _n = (int)( (int)%d); java.util.List<Object> _o = new java.util.ArrayList<Object>(); if (_l != null) for (int _i = Math.max(0, _l.size() - _n); _i < _l.size(); _i++) _o.add(_l.get(_i)); return _o; })).get()", 0xFF00838F),
		d("nbLxTotal", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); double _s = 0; if (_l != null) for (Object _o : _l) { try { _s += Double.parseDouble(String.valueOf(_o).trim()); } catch (Exception _e) {} } return _s; })).get()", 0xFF00838F),
		d("nbLxMostFrequent", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); java.util.Map<Object,Integer> _c = new java.util.LinkedHashMap<Object,Integer>(); if (_l != null) for (Object _o : _l) { Integer _n = _c.get(_o); _c.put(_o, _n == null ? 1 : _n + 1); } Object _b = null; int _max = 0; for (java.util.Map.Entry<Object,Integer> _e : _c.entrySet()) if (_e.getValue() > _max) { _max = _e.getValue(); _b = _e.getKey(); } return _b == null ? String.valueOf(new char[] {  }) : String.valueOf(_b); })).get()", 0xFF00838F),
		d("nbLxLeastFrequent", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List _l = (java.util.List)(Object)(%m.list); java.util.Map<Object,Integer> _c = new java.util.LinkedHashMap<Object,Integer>(); if (_l != null) for (Object _o : _l) { Integer _n = _c.get(_o); _c.put(_o, _n == null ? 1 : _n + 1); } Object _b = null; int _min = Integer.MAX_VALUE; for (java.util.Map.Entry<Object,Integer> _e : _c.entrySet()) if (_e.getValue() < _min) { _min = _e.getValue(); _b = _e.getKey(); } return _b == null ? String.valueOf(new char[] {  }) : String.valueOf(_b); })).get()", 0xFF00838F),
		d("nbLxMapToKeys", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List<Object> _o = new java.util.ArrayList<Object>(); Object _m = (Object)(%m.varMap); if (_m instanceof java.util.Map) _o.addAll(((java.util.Map) _m).keySet()); return _o; })).get()", 0xFF00838F),
		d("nbLxMapToValues", "s", "((java.util.function.Supplier<Object>)(() -> { java.util.List<Object> _o = new java.util.ArrayList<Object>(); Object _m = (Object)(%m.varMap); if (_m instanceof java.util.Map) _o.addAll(((java.util.Map) _m).values()); return _o; })).get()", 0xFF00838F),
		d("nbLxMapSizeOf", "d", "((java.util.function.Supplier<Object>)(() -> { Object _m = (Object)(%m.varMap); return _m instanceof java.util.Map ? (double)((java.util.Map) _m).size() : 0.0; })).get()", 0xFF00838F),
		d("nbLxStateGet", "s", "((java.util.function.Supplier<Object>)(() -> { try { String _v = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).getString(String.valueOf(%s), String.valueOf( %s)); return _v; } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFF00838F),
		d("nbLxStateSet", " ", "((Runnable)(() -> { try { ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).edit().putString(String.valueOf(%s), String.valueOf( %s)).apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxFlagOn", "b", "((java.util.function.Supplier<Object>)(() -> { try { return ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).getBoolean(String.valueOf(%s), true); } catch (Throwable _e) { return false; } })).get()", 0xFF00838F),
		d("nbLxFlagSet", " ", "((Runnable)(() -> { try { ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).edit().putBoolean(String.valueOf(%s), Boolean.parseBoolean(String.valueOf( %s))).apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxTimestamp", "d", "System.currentTimeMillis()", 0xFF00838F),
		d("nbLxElapsedSince", "d", "(System.currentTimeMillis() - (long)%d)", 0xFF00838F),
		d("nbLxStartTimer", " ", "((Runnable)(() -> { try { ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).edit().putLong(String.valueOf(%s), System.currentTimeMillis()).apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxStopTimer", "d", "((java.util.function.Supplier<Object>)(() -> { try { long _t = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).getLong(String.valueOf(%s), 0L); return _t == 0L ? 0.0 : (double)(System.currentTimeMillis() - _t); } catch (Throwable _e) { return 0.0; } })).get()", 0xFF00838F),
		d("nbLxUniqueId", "s", "java.util.UUID.randomUUID().toString()", 0xFF00838F),
		d("nbLxShortId", "s", "java.util.UUID.randomUUID().toString().substring(0, 8)", 0xFF00838F),
		d("nbLxRetry", " ", "((java.util.function.Supplier<Object>)(() -> { int _n = (int)(%s); int _t = 0; while (_t < (int)( (int)%d)) { try { _t++; break; } catch (Throwable _e) { } } return (double) _t; })).get();", 0xFF00838F),
		d("nbLxDebounce", "b", "((java.util.function.Supplier<Object>)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); String _k = String.valueOf(%s); long _now = System.currentTimeMillis(); long _last = _p.getLong(_k, 0L); if (_now - _last < (long)( (long)%d)) return false; _p.edit().putLong(_k, _now).apply(); return true; } catch (Throwable _e) { return true; } })).get()", 0xFF00838F),
		d("nbLxThrottleReset", " ", "((Runnable)(() -> { try { ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0).edit().remove(String.valueOf(%s)).apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxCachePut", " ", "((Runnable)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); _p.edit().putString(String.valueOf(%s), String.valueOf( %s)).apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxCacheGet", "s", "((java.util.function.Supplier<Object>)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); String _v = _p.getString(String.valueOf(%s), null); return _v == null ? String.valueOf(new char[] {  }) : _v; } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFF00838F),
		d("nbLxCacheClear", " ", "((Runnable)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); _p.edit().clear().apply(); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxRunOnce", "b", "((java.util.function.Supplier<Object>)(() -> { try { android.content.SharedPreferences _p = ((android.content.Context)(java.lang.Object)(getApplicationContext())).getSharedPreferences(String.valueOf(new char[] { (char) 98, (char) 108, (char) 95, (char) 115, (char) 116, (char) 97, (char) 116, (char) 101 }), 0); String _k = String.valueOf(%s); if (_p.getBoolean(_k, false)) return false; _p.edit().putBoolean(_k, true).apply(); return true; } catch (Throwable _e) { return true; } })).get()", 0xFF00838F),
		d("nbLxSleep", " ", "try { Thread.sleep((long)%d); } catch (Exception ignore) {}", 0xFF00838F),
		d("nbLxThread", " ", "new Thread(new Runnable() { public void run() { %s } }).start();", 0xFF00838F),
		d("nbLxAsyncResult", "s", "((java.util.function.Supplier<Object>)(() -> { (Object)(%s) })).get()", 0xFF00838F),
		d("nbLxLogWarn", " ", "android.util.Log.w(\\\"BlackLogics\\\", String.valueOf(%s));", 0xFF00838F),
		d("nbLxLogError", " ", "android.util.Log.e(\\\"BlackLogics\\\", String.valueOf(%s));", 0xFF00838F),
		d("nbLxTry", "b", "com.nexusteam.blacklogics.Nb.tryCall(%s)", 0xFF00838F),
		d("nbLxSafeValue", "s", "((java.util.function.Supplier<Object>)(() -> { try { return (Object)(%s); } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFF00838F),
		d("nbLxConfirm", "b", "((Runnable)(() -> { try { new android.app.AlertDialog.Builder((android.content.Context)(java.lang.Object)(%s)).setMessage(String.valueOf(%s)).setPositiveButton(String.valueOf(new char[] { (char) 79, (char) 75 }), null).show(); } catch (Throwable _e) {} })).run()", 0xFF00838F),
		d("nbLxInput", "s", "((Runnable)(() -> { try { android.widget.EditText _e = new android.widget.EditText((android.content.Context)(java.lang.Object)(%m.activity, %s)); new android.app.AlertDialog.Builder((android.content.Context)(java.lang.Object)(%m.activity, %s)).setTitle(String.valueOf(%m.activity, %s)).setView(_e).setPositiveButton(String.valueOf(new char[] { (char) 79, (char) 75 }), null).show(); } catch (Throwable _t) {} })).run()", 0xFF00838F),
		d("nbLxNotify", " ", "((Runnable)(() -> { try { android.content.Context _c = (android.content.Context)(java.lang.Object)(%m.activity); android.app.NotificationManager _m = (android.app.NotificationManager) _c.getSystemService(android.content.Context.NOTIFICATION_SERVICE); String _ch = String.valueOf(new char[] { (char) 98, (char) 108 }); if (android.os.Build.VERSION.SDK_INT >= 26) { _m.createNotificationChannel(new android.app.NotificationChannel(_ch, _ch, android.app.NotificationManager.IMPORTANCE_DEFAULT)); } android.app.Notification.Builder _b = android.os.Build.VERSION.SDK_INT >= 26 ? new android.app.Notification.Builder(_c, _ch) : new android.app.Notification.Builder(_c); _b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(String.valueOf( %s)).setContentText(String.valueOf( %s)).setAutoCancel(true); _m.notify((int)(System.currentTimeMillis() % 100000), _b.build()); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxPermission", "b", "((java.util.function.Supplier<Object>)(() -> { try { return ((android.content.Context)(java.lang.Object)(%m.activity)).checkSelfPermission(String.valueOf( %s)) == android.content.pm.PackageManager.PERMISSION_GRANTED; } catch (Throwable _e) { return false; } })).get()", 0xFF00838F),
		d("nbLxAskPermission", " ", "((Runnable)(() -> { try { ((android.app.Activity)(java.lang.Object)(%m.activity)).requestPermissions(new String[] { String.valueOf( %s) }, (int)( (int)%d)); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxService", "s", "%m.activity.getSystemService(%s)", 0xFF00838F),
		d("nbLxReceiver", " ", "%m.activity.registerReceiver(%s, new android.content.IntentFilter(%s));", 0xFF00838F),
		d("nbLxSms", " ", "android.telephony.SmsManager.getDefault().sendTextMessage(%s, null, %s, null, null);", 0xFF00838F),
		d("nbLxCall", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_CALL, android.net.Uri.parse(\\\"tel:\\\" + %s)));", 0xFF00838F),
		d("nbLxEmail", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse(\\\"mailto:\\\" + %s)));", 0xFF00838F),
		d("nbLxMapOpen", " ", "%m.activity.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(\\\"geo:0,0?q=\\\" + %s)));", 0xFF00838F),
		d("nbLxAppInfo", " ", "((Runnable)(() -> { try { android.content.Intent _i = new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse(String.valueOf(new char[] { (char) 112, (char) 97, (char) 99, (char) 107, (char) 97, (char) 103, (char) 101, (char) 58 }) + ((android.content.Context)(java.lang.Object)(%m.activity)).getPackageName())); _i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK); ((android.content.Context)(java.lang.Object)(%m.activity)).startActivity(_i); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxWifiSettings", " ", "%m.activity.startActivity(new android.content.Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));", 0xFF00838F),
		d("nbLxBluetoothSettings", " ", "%m.activity.startActivity(new android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));", 0xFF00838F),
		d("nbLxDatePicker", " ", "new android.app.DatePickerDialog(%m.activity, null, new java.util.GregorianCalendar().get(java.util.Calendar.YEAR), new java.util.GregorianCalendar().get(java.util.Calendar.MONTH), new java.util.GregorianCalendar().get(java.util.Calendar.DAY_OF_MONTH)).show();", 0xFF00838F),
		d("nbLxTimePicker", " ", "new android.app.TimePickerDialog(%m.activity, null, new java.util.GregorianCalendar().get(java.util.Calendar.HOUR_OF_DAY), new java.util.GregorianCalendar().get(java.util.Calendar.MINUTE), true).show();", 0xFF00838F),
		d("nbLxVibratePattern", " ", "((android.os.Vibrator) %m.activity.getSystemService(android.content.Context.VIBRATOR_SERVICE)).vibrate(new long[] { 0, 200, 100, 200 }, -1);", 0xFF00838F),
		d("nbLxBeep", " ", "new android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 100).startTone(android.media.ToneGenerator.TONE_PROP_BEEP, (int)%d);", 0xFF00838F),
		d("nbLxFlashLight", " ", "((android.hardware.camera2.CameraManager) %m.activity.getSystemService(android.content.Context.CAMERA_SERVICE)).setTorchMode(\\\"0\\\", %b);", 0xFF00838F),
		d("nbLxVolume", "d", "((android.media.AudioManager) %m.activity.getSystemService(android.content.Context.AUDIO_SERVICE)).getStreamVolume(android.media.AudioManager.STREAM_MUSIC)", 0xFF00838F),
		d("nbLxSetVolume", " ", "((android.media.AudioManager) %m.activity.getSystemService(android.content.Context.AUDIO_SERVICE)).setStreamVolume(android.media.AudioManager.STREAM_MUSIC, (int)%d, 0);", 0xFF00838F),
		d("nbLxBrightness", "d", "%m.activity.getWindow().getAttributes().screenBrightness", 0xFF00838F),
		d("nbLxSetBrightness", " ", "((Runnable)(() -> { try { android.view.Window _w = ((android.app.Activity)(java.lang.Object)(%m.activity)).getWindow(); android.view.WindowManager.LayoutParams _l = _w.getAttributes(); _l.screenBrightness = (float)( (float)%d); _w.setAttributes(_l); } catch (Throwable _e) {} })).run();", 0xFF00838F),
		d("nbLxScreenOn", " ", "%m.activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);", 0xFF00838F),
		d("nbLxFullScreen", " ", "%m.activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);", 0xFF00838F),
		d("nbLxExit", " ", "%m.activity.finishAffinity();", 0xFF00838F),
	};

	/** Date, File & UI+ — 66 blocks */
	private static final Def[] G9 = new Def[] {
		d("nbExDateFormatList", "s", "((java.util.function.Supplier<Object>)(() -> { java.text.SimpleDateFormat _f = new java.text.SimpleDateFormat(String.valueOf(new char[] { (char) 100, (char) 100, (char) 47, (char) 77, (char) 77, (char) 47, (char) 121, (char) 121, (char) 121, (char) 121, (char) 32, (char) 72, (char) 72, (char) 58, (char) 109, (char) 109 }), java.util.Locale.US); return _f.format(new java.util.Date()); })).get()", 0xFF5D4037),
		d("nbExDayName", "s", "new java.text.SimpleDateFormat(\\\"EEEE\\\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExMonthName", "s", "new java.text.SimpleDateFormat(\\\"MMMM\\\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExIsWeekend", "b", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); int _d = _c.get(7); return _d == 1 || _d == 7; })).get()", 0xFF5D4037),
		d("nbExStartOfDay", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); _c.set(11, 0); _c.set(12, 0); _c.set(13, 0); _c.set(14, 0); return (double) _c.getTimeInMillis(); })).get()", 0xFF5D4037),
		d("nbExEndOfDay", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); _c.set(11, 23); _c.set(12, 59); _c.set(13, 59); _c.set(14, 999); return (double) _c.getTimeInMillis(); })).get()", 0xFF5D4037),
		d("nbExAgeFromDob", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _b = java.util.Calendar.getInstance(), _n = java.util.Calendar.getInstance(); _b.setTimeInMillis((long)((long)%d)); int _y = _n.get(1) - _b.get(1); if (_n.get(2) < _b.get(2) || (_n.get(2) == _b.get(2) && _n.get(5) < _b.get(5))) _y--; return (double) _y; })).get()", 0xFF5D4037),
		d("nbExParseDate", "d", "((java.util.function.Supplier<Object>)(() -> { try { return new java.text.SimpleDateFormat(String.valueOf(%s), java.util.Locale.US).parse(String.valueOf( %s)).getTime(); } catch (Exception _e) { return 0.0; } })).get()", 0xFF5D4037),
		d("nbExSameDay", "b", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _a = java.util.Calendar.getInstance(), _b = java.util.Calendar.getInstance(); _a.setTimeInMillis((long)((long)%d)); _b.setTimeInMillis((long)( (long)%d)); return _a.get(1) == _b.get(1) && _a.get(2) == _b.get(2) && _a.get(5) == _b.get(5); })).get()", 0xFF5D4037),
		d("nbExNextWeekday", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); do { _c.add(5, 1); } while (_c.get(7) == 1 || _c.get(7) == 7); return (double) _c.getTimeInMillis(); })).get()", 0xFF5D4037),
		d("nbExMonthDays", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((int)%d, (int)%d)); return (double) _c.getActualMaximum(5); })).get()", 0xFF5D4037),
		d("nbExIsLeapYear", "b", "((java.util.function.Supplier<Object>)(() -> { long _y = (long)((int)%d); return (_y % 4 == 0 && _y % 100 != 0) || _y % 400 == 0; })).get()", 0xFF5D4037),
		d("nbExWeekOfYear", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); return (double) _c.get(3); })).get()", 0xFF5D4037),
		d("nbExQuarter", "d", "((java.util.function.Supplier<Object>)(() -> { java.util.Calendar _c = java.util.Calendar.getInstance(); _c.setTimeInMillis((long)((long)%d)); return (double)(_c.get(2) / 3 + 1); })).get()", 0xFF5D4037),
		d("nbExToIso", "s", "new java.text.SimpleDateFormat(\\\"yyyy-MM-dd'T'HH:mm:ss\\\").format(new java.util.Date((long)%d))", 0xFF5D4037),
		d("nbExTimeAgoShort", "s", "((java.util.function.Supplier<Object>)(() -> { long _t = (long)((long)%d); long _d = (System.currentTimeMillis() - _t) / 1000; if (_d < 0) _d = 0; if (_d < 60) return _d + String.valueOf((char) 115); if (_d < 3600) return (_d / 60) + String.valueOf((char) 109); if (_d < 86400) return (_d / 3600) + String.valueOf((char) 104); return (_d / 86400) + String.valueOf((char) 100); })).get()", 0xFF5D4037),
		d("nbExFileReadLines", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.util.List<Object> _o = new java.util.ArrayList<Object>(); java.io.BufferedReader _r = new java.io.BufferedReader(new java.io.FileReader(String.valueOf(%s))); String _l; while ((_l = _r.readLine()) != null) _o.add(_l); _r.close(); return _o; } catch (Throwable _e) { return new java.util.ArrayList<Object>(); } })).get()", 0xFF5D4037),
		d("nbExFileAppend", " ", "((Runnable)(() -> { try { java.io.FileWriter _w = new java.io.FileWriter(String.valueOf(%s), true); _w.write(String.valueOf( %s)); _w.close(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExFileWriteLines", " ", "((Runnable)(() -> { try { java.io.BufferedWriter _w = new java.io.BufferedWriter(new java.io.FileWriter(String.valueOf(%s))); Object _v = (Object)( %s); if (_v instanceof java.util.List) for (Object _o : (java.util.List) _v) { _w.write(String.valueOf(_o)); _w.newLine(); } else { _w.write(String.valueOf(_v)); } _w.close(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExFileSearch", "s", "((java.util.function.Supplier<Object>)(() -> { try { String _q = String.valueOf(%s).toLowerCase(java.util.Locale.US); java.io.BufferedReader _r = new java.io.BufferedReader(new java.io.FileReader(String.valueOf( %s))); String _l; int _n = 0; while ((_l = _r.readLine()) != null) if (_l.toLowerCase(java.util.Locale.US).contains(_q)) _n++; _r.close(); return (double) _n; } catch (Throwable _e) { return 0.0; } })).get()", 0xFF5D4037),
		d("nbExFileReplace", " ", "((Runnable)(() -> { try { java.io.File _f = new java.io.File(String.valueOf(%s)); StringBuilder _b = new StringBuilder(); java.io.BufferedReader _r = new java.io.BufferedReader(new java.io.FileReader(_f)); String _l; while ((_l = _r.readLine()) != null) { _b.append(_l.replace(String.valueOf( %s), String.valueOf( %s))).append((char) 10); } _r.close(); java.io.FileWriter _w = new java.io.FileWriter(_f); _w.write(_b.toString()); _w.close(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExFileCount", "d", "((java.util.function.Supplier<Object>)(() -> { try { java.io.File[] _f = new java.io.File(String.valueOf(%s)).listFiles(); return _f == null ? 0.0 : (double) _f.length; } catch (Throwable _e) { return 0.0; } })).get()", 0xFF5D4037),
		d("nbExFileNewest", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.io.File[] _f = new java.io.File(String.valueOf(%s)).listFiles(); if (_f == null || _f.length == 0) return String.valueOf(new char[] {  }); java.io.File _n = _f[0]; for (java.io.File _x : _f) if (_x.lastModified() > _n.lastModified()) _n = _x; return _n.getName(); } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFF5D4037),
		d("nbExFileIsText", "b", "((java.util.function.Supplier<Object>)(() -> { String _v = String.valueOf(%s).toLowerCase(java.util.Locale.US); return _v.endsWith(String.valueOf(new char[] { (char) 46, (char) 116, (char) 120, (char) 116 })) || _v.endsWith(String.valueOf(new char[] { (char) 46, (char) 106, (char) 115, (char) 111, (char) 110 })) || _v.endsWith(String.valueOf(new char[] { (char) 46, (char) 120, (char) 109, (char) 108 })) || _v.endsWith(String.valueOf(new char[] { (char) 46, (char) 106, (char) 97, (char) 118, (char) 97 })) || _v.endsWith(String.valueOf(new char[] { (char) 46, (char) 109, (char) 100 })); })).get()", 0xFF5D4037),
		d("nbExFileZip", " ", "((Runnable)(() -> { try { java.io.File _d = new java.io.File(String.valueOf(%s)); java.util.zip.ZipOutputStream _z = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(String.valueOf( %s))); java.io.File[] _f = _d.listFiles(); if (_f != null) for (java.io.File _x : _f) { if (!_x.isFile()) continue; _z.putNextEntry(new java.util.zip.ZipEntry(_x.getName())); java.io.FileInputStream _i = new java.io.FileInputStream(_x); byte[] _t = new byte[4096]; int _n; while ((_n = _i.read(_t)) > 0) _z.write(_t, 0, _n); _i.close(); _z.closeEntry(); } _z.close(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExFileUnzip", " ", "((Runnable)(() -> { try { java.util.zip.ZipInputStream _z = new java.util.zip.ZipInputStream(new java.io.FileInputStream(String.valueOf(%s))); java.io.File _o = new java.io.File(String.valueOf( %s)); if (!_o.exists()) _o.mkdirs(); java.util.zip.ZipEntry _e2; while ((_e2 = _z.getNextEntry()) != null) { java.io.File _f = new java.io.File(_o, _e2.getName()); java.io.FileOutputStream _w = new java.io.FileOutputStream(_f); byte[] _t = new byte[4096]; int _n; while ((_n = _z.read(_t)) > 0) _w.write(_t, 0, _n); _w.close(); _z.closeEntry(); } _z.close(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExAssetRead", "s", "((java.util.function.Supplier<Object>)(() -> { try { java.io.InputStream _i = ((android.content.Context)(java.lang.Object)(%s)).getAssets().open(String.valueOf( %s)); java.io.ByteArrayOutputStream _b = new java.io.ByteArrayOutputStream(); byte[] _t = new byte[4096]; int _n; while ((_n = _i.read(_t)) > 0) _b.write(_t, 0, _n); _i.close(); return _b.toString(String.valueOf(new char[] { (char) 85, (char) 84, (char) 70, (char) 45, (char) 56 })); } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFF5D4037),
		d("nbExUiSetTextColorRes", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); if (_v instanceof android.widget.TextView) ((android.widget.TextView) _v).setTextColor((int)( %m.color)); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiBgResource", " ", "%m.view.setBackgroundResource(%m.resource);", 0xFF5D4037),
		d("nbExUiRoundedBg", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.graphics.drawable.GradientDrawable _g = new android.graphics.drawable.GradientDrawable(); _g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE); _g.setCornerRadius((float)( (int)%d)); _g.setColor(0xFFFFFFFF); _v.setBackground(_g); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiBorder", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.graphics.drawable.GradientDrawable _g = new android.graphics.drawable.GradientDrawable(); _g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE); _g.setColor(0x00000000); _g.setStroke((int)( (int)%d), 0xFF000000); _v.setBackground(_g); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiGradient", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.graphics.drawable.GradientDrawable _g = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[] { 0xFFFFFFFF, (int)( (int)%d) }); _v.setBackground(_g); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiShadow", " ", "%m.view.setElevation((float)%d);", 0xFF5D4037),
		d("nbExUiMinWidth", " ", "%m.view.setMinimumWidth((int)%d);", 0xFF5D4037),
		d("nbExUiLayoutParams", " ", "((java.util.function.Supplier<Object>)(() -> { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); if (_v == null) return 0.0; return (double)((int)( (int)%d) == 0 ? _v.getWidth() : _v.getHeight()); })).get();", 0xFF5D4037),
		d("nbExUiMargin", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.view.ViewGroup.LayoutParams _l = _v.getLayoutParams(); if (_l instanceof android.view.ViewGroup.MarginLayoutParams) { android.view.ViewGroup.MarginLayoutParams _m = (android.view.ViewGroup.MarginLayoutParams) _l; _m.setMargins(0, 0, 0, 0); _v.setLayoutParams(_m); } } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiCenterInParent", " ", "((android.widget.RelativeLayout.LayoutParams) %m.view.getLayoutParams()).addRule(android.widget.RelativeLayout.CENTER_IN_PARENT);", 0xFF5D4037),
		d("nbExUiAddView", " ", "((android.view.ViewGroup) %m.view).addView(%m.view);", 0xFF5D4037),
		d("nbExUiAddViewAt", " ", "((android.view.ViewGroup) %m.view).addView(%m.view, (int)%d);", 0xFF5D4037),
		d("nbExUiRemoveAll", " ", "((android.view.ViewGroup) %m.view).removeAllViews();", 0xFF5D4037),
		d("nbExUiChildCount", "d", "((android.view.ViewGroup) %m.view).getChildCount()", 0xFF5D4037),
		d("nbExUiChildAt", "s", "String.valueOf(((android.view.ViewGroup) %m.view).getChildAt((int)%d))", 0xFF5D4037),
		d("nbExUiFindById", "s", "String.valueOf(%m.view.findViewById(%s))", 0xFF5D4037),
		d("nbExUiMarquee", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); if (_v instanceof android.widget.TextView) { android.widget.TextView _t = (android.widget.TextView) _v; _t.setSingleLine(true); _t.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE); _t.setMarqueeRepeatLimit(-1); _t.setSelected(true); } } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiMaxLines", " ", "((android.widget.TextView) %m.textview).setMaxLines((int)%d);", 0xFF5D4037),
		d("nbExUiInputType", " ", "((android.widget.EditText) %m.edittext).setInputType((int)%d);", 0xFF5D4037),
		d("nbExUiClearText", " ", "((android.widget.EditText) %m.edittext).setText(\\\"\\\");", 0xFF5D4037),
		d("nbExUiSelectAllText", " ", "((android.widget.EditText) %m.edittext).selectAll();", 0xFF5D4037),
		d("nbExUiScrollBottom", " ", "((android.widget.ScrollView) %m.view).fullScroll(android.view.View.FOCUS_DOWN);", 0xFF5D4037),
		d("nbExUiScrollTop", " ", "((android.widget.ScrollView) %m.view).fullScroll(android.view.View.FOCUS_UP);", 0xFF5D4037),
		d("nbExUiListScrollTo", " ", "%m.recyclerview.scrollToPosition((int)%d);", 0xFF5D4037),
		d("nbExUiPagerNext", " ", "((Runnable)(() -> { try { ((androidx.viewpager2.widget.ViewPager2)(java.lang.Object)(%m.viewpager2)).setCurrentItem(((androidx.viewpager2.widget.ViewPager2)(java.lang.Object)(%m.viewpager2)).getCurrentItem() + 1, true); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiPagerPrev", " ", "((Runnable)(() -> { try { ((androidx.viewpager2.widget.ViewPager2)(java.lang.Object)(%m.viewpager2)).setCurrentItem(Math.max(0, ((androidx.viewpager2.widget.ViewPager2)(java.lang.Object)(%m.viewpager2)).getCurrentItem() - 1), true); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiTabSelect", " ", "%m.tablayout.getTabAt((int)%d).select();", 0xFF5D4037),
		d("nbExUiCheckboxSet", " ", "%m.checkbox.setChecked(%b);", 0xFF5D4037),
		d("nbExUiCheckboxGet", "b", "%m.checkbox.isChecked()", 0xFF5D4037),
		d("nbExUiProgressMax", " ", "%m.progressbar.setMax((int)%d);", 0xFF5D4037),
		d("nbExUiImageRes", " ", "%m.imageview.setImageResource(%m.resource);", 0xFF5D4037),
		d("nbExUiImageUrl", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.imageview); android.graphics.Bitmap _b = android.graphics.BitmapFactory.decodeFile(String.valueOf( %s)); if (_v instanceof android.widget.ImageView && _b != null) ((android.widget.ImageView) _v).setImageBitmap(_b); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiCircleImage", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.imageview); android.graphics.Bitmap _b = android.graphics.BitmapFactory.decodeFile(String.valueOf( %s)); if (_v instanceof android.widget.ImageView && _b != null) { int _s = Math.min(_b.getWidth(), _b.getHeight()); android.graphics.Bitmap _c = android.graphics.Bitmap.createBitmap(_b, (_b.getWidth()-_s)/2, (_b.getHeight()-_s)/2, _s, _s); android.graphics.Bitmap _r = android.graphics.Bitmap.createBitmap(_s, _s, android.graphics.Bitmap.Config.ARGB_8888); android.graphics.Canvas _cv = new android.graphics.Canvas(_r); android.graphics.Paint _p = new android.graphics.Paint(); _p.setAntiAlias(true); _cv.drawCircle(_s/2f, _s/2f, _s/2f, _p); _p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)); _cv.drawBitmap(_c, 0, 0, _p); ((android.widget.ImageView) _v).setImageBitmap(_r); } } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiAnimate", " ", "%m.view.animate().alpha((float)%d).setDuration((long)%d).start();", 0xFF5D4037),
		d("nbExUiShake", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.animation.ObjectAnimator _a = android.animation.ObjectAnimator.ofFloat(_v, String.valueOf(new char[] { (char) 116, (char) 114, (char) 97, (char) 110, (char) 115, (char) 108, (char) 97, (char) 116, (char) 105, (char) 111, (char) 110, (char) 88 }), 0f, 12f, -12f, 8f, -8f, 0f); _a.setDuration(400); _a.start(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiFlash", " ", "((Runnable)(() -> { try { final android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); final android.hardware.Camera _c = null; android.media.MediaPlayer _p = new android.media.MediaPlayer(); _p.setDataSource(((android.content.Context)(java.lang.Object)(_v.getContext())).getFilesDir().getAbsolutePath()); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiSlideIn", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); _v.setTranslationX((float)( (int)%d)); _v.animate().translationX(0f).setDuration(300).start(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiSlideOut", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); _v.animate().translationX((float)( (int)%d)).setDuration(300).start(); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
		d("nbExUiRipple", " ", "((Runnable)(() -> { try { android.view.View _v = (android.view.View)(java.lang.Object)(%m.view); android.util.TypedValue _t = new android.util.TypedValue(); _v.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, _t, true); _v.setBackgroundResource(_t.resourceId); } catch (Throwable _e) {} })).run();", 0xFF5D4037),
	};

	/** Final tools — 4 blocks */
	private static final Def[] G10 = new Def[] {
		d("nbNumIsDivisible", "b", "((long)%d % (long)%d == 0)", 0xFF37474F),
		d("nbTxtTrimAll", "s", "%s.replaceAll(\\\"\\\\\\\\s+\\\", \\\"\\\")", 0xFF37474F),
		d("nbListSizeOf", "d", "%m.list.size()", 0xFF37474F),
		d("nbMapKeyAt", "s", "String.valueOf(new java.util.ArrayList<Object>(%m.varMap.keySet()).get((int)%d))", 0xFF37474F),
	};

	/** TimePickerDialog — 4 blocks */
	private static final Def[] G11 = new Def[] {
		d("nbTpdSetTitle", " ", "%m.timepickerdialog.setTitle(%s);", 0xFF26A69A),
		d("nbTpdSetCancelable", " ", "%m.timepickerdialog.setCancelable(%b);", 0xFF26A69A),
		d("nbTpdIsShowing", "b", "%m.timepickerdialog.isShowing()", 0xFF26A69A),
		d("nbTpdDismiss", " ", "%m.timepickerdialog.dismiss();", 0xFF26A69A),
	};

	/** DatePickerDialog — 4 blocks */
	private static final Def[] G12 = new Def[] {
		d("nbDpdSetTitle", " ", "%m.datepickerdialog.setTitle(%s);", 0xFF00897B),
		d("nbDpdSetCancelable", " ", "%m.datepickerdialog.setCancelable(%b);", 0xFF00897B),
		d("nbDpdIsShowing", "b", "%m.datepickerdialog.isShowing()", 0xFF00897B),
		d("nbDpdDismiss", " ", "%m.datepickerdialog.dismiss();", 0xFF00897B),
	};

	/** Progress Dialog — 2 blocks */
	private static final Def[] G13 = new Def[] {
		d("nbPdgSetIndeterminate", " ", "%m.progressdialog.setIndeterminate(%b);", 0xFF00695C),
		d("nbPdgIsShowing", "b", "%m.progressdialog.isShowing()", 0xFF00695C),
	};

	/** Notification — 6 blocks */
	private static final Def[] G14 = new Def[] {
		d("nbNtSetTitle", " ", "%m.notification.setTitle(%s);", 0xFF5E35B1),
		d("nbNtSetText", " ", "%m.notification.setText(%s);", 0xFF5E35B1),
		d("nbNtSetSmallIcon", " ", "%m.notification.setSmallIcon(%m.resource);", 0xFF5E35B1),
		d("nbNtShow", " ", "%m.notification.show();", 0xFF5E35B1),
		d("nbNtCancel", " ", "%m.notification.cancel();", 0xFF5E35B1),
		d("nbNtCancelAll", " ", "%m.notification.cancelAll();", 0xFF5E35B1),
	};

	/** Fragment Adapter — 3 blocks */
	private static final Def[] G15 = new Def[] {
		d("nbFaSetTabCount", " ", "%m.fragmentadapter.setTabCount((int)%d);", 0xFF1976D2),
		d("nbFaNotifyChanged", " ", "%m.fragmentadapter.notifyDataSetChanged();", 0xFF1976D2),
		d("nbFaSetOnViewPager", " ", "%m.viewpager2.setAdapter(%m.fragmentadapter);", 0xFF1976D2),
	};

	/** Cloud Messaging — 2 blocks */
	private static final Def[] G16 = new Def[] {
		d("nbFcmSubscribe", " ", "%m.firebasecloudmessage.subscribeToTopic(%s);", 0xFFF4511E),
		d("nbFcmUnsubscribe", " ", "%m.firebasecloudmessage.unsubscribeFromTopic(%s);", 0xFFF4511E),
	};

	/** Google Login — 2 blocks */
	private static final Def[] G17 = new Def[] {
		d("nbGlSignIn", " ", "%m.firebasegooglelogin.signIn(%m.activity);", 0xFF1976D2),
		d("nbGlSignOut", " ", "%m.firebasegooglelogin.signOut();", 0xFF1976D2),
	};

	/** Phone Auth — 2 blocks */
	private static final Def[] G18 = new Def[] {
		d("nbPhaSendCode", " ", "com.google.firebase.auth.PhoneAuthProvider.getInstance().verifyPhoneNumber(%s, 60L, java.util.concurrent.TimeUnit.SECONDS, %m.activity, null);", 0xFFD81B60),
		d("nbPhaSignIn", " ", "%m.firebaseauth.signInWithCredential(com.google.firebase.auth.PhoneAuthProvider.getCredential(%s, %s)).addOnCompleteListener(_pha_sign_in_listener);", 0xFFD81B60),
	};

	/** Async Task — 2 blocks */
	private static final Def[] G19 = new Def[] {
		d("nbAtCancel", " ", "%m.asynctask.cancel(true);", 0xFF546E7A),
		d("nbAtIsCancelled", "b", "%m.asynctask.isCancelled()", 0xFF546E7A),
	};

	/** Text to Speech — 2 blocks */
	private static final Def[] G20 = new Def[] {
		d("nbTsSetLanguage", " ", "%m.texttospeech.setLanguage(java.util.Locale.forLanguageTag(%m.locale));", 0xFF8E24AA),
		d("nbTsLanguageAvailable", "b", "(%m.texttospeech.isLanguageAvailable(java.util.Locale.forLanguageTag(%m.locale)) >= 0)", 0xFF8E24AA),
	};

	/** Speech to Text — 1 blocks */
	private static final Def[] G21 = new Def[] {
		d("nbStSetLanguage", " ", "%m.speechtotext.setLanguage(java.util.Locale.forLanguageTag(%m.locale));", 0xFFAD1457),
	};

	/** Firebase Auth — 8 blocks */
	private static final Def[] G22 = new Def[] {
		d("nbFaEmailVerified", "b", "%m.firebaseauth.getCurrentUser().isEmailVerified()", 0xFFFFA000),
		d("nbFaDisplayName", " ", "%m.firebaseauth.getCurrentUser().updateProfile(new com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(%s).build()).addOnCompleteListener(_fa_profile_listener);", 0xFFFFA000),
		d("nbFaUpdateEmail", " ", "%m.firebaseauth.getCurrentUser().updateEmail(%s).addOnCompleteListener(_fa_update_email_listener);", 0xFFFFA000),
		d("nbFaUpdatePassword", " ", "%m.firebaseauth.getCurrentUser().updatePassword(%s).addOnCompleteListener(_fa_update_password_listener);", 0xFFFFA000),
		d("nbFaSendVerification", " ", "%m.firebaseauth.getCurrentUser().sendEmailVerification().addOnCompleteListener(_fa_verify_email_listener);", 0xFFFFA000),
		d("nbFaReload", " ", "%m.firebaseauth.getCurrentUser().reload();", 0xFFFFA000),
		d("nbFaDeleteUser", " ", "%m.firebaseauth.getCurrentUser().delete().addOnCompleteListener(_fa_deleted_listener);", 0xFFFFA000),
		d("nbFaProvider", "s", "((java.util.function.Supplier<Object>)(() -> { try { com.google.firebase.auth.FirebaseUser _u = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser(); return _u == null ? String.valueOf(new char[] {  }) : _u.getProviderId(); } catch (Throwable _e) { return String.valueOf(new char[] {  }); } })).get()", 0xFFFFA000),
	};

	/** Firebase Database — 4 blocks */
	private static final Def[] G23 = new Def[] {
		d("nbFdbValueListener", " ", "%m.firebase.getReference(%s).addValueEventListener(_db_value_listener);", 0xFFFF6F00),
		d("nbFdbChild", " ", "%m.firebase.getReference(%s).child(%s).setValue(%s);", 0xFFFF6F00),
		d("nbFdbOffline", " ", "%m.firebase.goOffline();", 0xFFFF6F00),
		d("nbFdbOnline", " ", "%m.firebase.goOnline();", 0xFFFF6F00),
	};

	/** Operator+ — naye operator blocks, operator palette me. */
	private static final Def[] G24 = new Def[] {
		d("nbOpXor", "b", "((%b) ^ (%b))", 0xFFAD1457),
		d("nbOpBetween", "b", "((java.util.function.Predicate<double[]>)(_a -> _a[2] >= _a[0] && _a[2] <= _a[1])).test(new double[]{%d, %d, %d})", 0xFFAD1457),
		d("nbOpClamp", "d", "Math.max((double)(%d), Math.min((double)(%d), (double)(%d)))", 0xFFAD1457),
		d("nbOpDivisible", "b", "(Math.IEEEremainder((double)(%d), (double)(%d)) == 0)", 0xFFAD1457),
		d("nbOpUShr", "d", "((double)(((long)%d) >>> ((long)%d)))", 0xFFAD1457),
		d("nbOpEqualsIgnoreCase", "b", "(String.valueOf(%s).equalsIgnoreCase(String.valueOf(%s)))", 0xFFAD1457),
		d("nbOpIfEmpty", "s", "((java.util.function.BinaryOperator<String>)((_a, _b) -> _a.isEmpty() ? _b : _a)).apply(%s, %s)", 0xFFAD1457),
		d("nbOpTextTernary", "s", "((%b) ? (%s) : (%s))", 0xFFAD1457),
		d("nbOpTernary", "d", "((%b) ? ((double)(%d)) : ((double)(%d)))", 0xFFAD1457),
		d("nbOpBitAnd", "d", "((double)(((long)%d) & ((long)%d)))", 0xFFAD1457),
		d("nbOpBitOr", "d", "((double)(((long)%d) | ((long)%d)))", 0xFFAD1457),
		d("nbOpBitXor", "d", "((double)(((long)%d) ^ ((long)%d)))", 0xFFAD1457),
		d("nbOpBitNot", "d", "((double)(~((long)%d)))", 0xFFAD1457),
		d("nbOpShl", "d", "((double)(((long)%d) << ((long)%d)))", 0xFFAD1457),
		d("nbOpShr", "d", "((double)(((long)%d) >> ((long)%d)))", 0xFFAD1457),
		d("nbOpInstanceOf", "b", "((Object)(%s) instanceof %s)", 0xFFAD1457),
		d("nbOpParseNumber", "d", "((java.util.function.Supplier<Object>)(() -> { try { return Double.parseDouble(String.valueOf(%s).trim()); } catch (Throwable _e) { return 0.0; } })).get()", 0xFFAD1457),
		d("nbOpNumberFormat", "s", "String.format(java.util.Locale.US, \"%.\" + ((int)%d) + \"f\", (double)%d)", 0xFFAD1457),
	};

	/** Resource values — project ke values XML se seedha value. */
	private static final Def[] G25 = new Def[] {
		d("nbResString", "s", "getResources().getString(R.string.%s)", 0xFF00695C),
		d("nbResDimen", "d", "((double) getResources().getDimension(R.dimen.%s))", 0xFF00695C),
		d("nbResColor", "d", "((double) getResources().getColor(R.color.%s))", 0xFF00695C),
		d("nbResInteger", "d", "((double) getResources().getInteger(R.integer.%s))", 0xFF00695C),
		d("nbResBool", "b", "getResources().getBoolean(R.bool.%s)", 0xFF00695C),
	};

	/** Custom variable — get / set, variable palette me. */
	private static final Def[] G26 = new Def[] {
		d("nbCvGetNum", "d", "%s", 0xFF6D4C41),
		d("nbCvGetStr", "s", "%s", 0xFF6D4C41),
		d("nbCvGetBool", "b", "%s", 0xFF6D4C41),
		d("nbCvSet", " ", "%s = %s;", 0xFF6D4C41),
	};

	/**
	 * Naye variable types (int / float / long / char) ke SET blocks. Ye palette section nahi hain —
	 * inhein {@code LogicEditorPalette.k()} sirf tab add karta hai jab us type ka variable maujood ho,
	 * bilkul {@code setVarBoolean} / {@code setVarInt} ki tarah.
	 */
	private static final Def[] VAR_TYPE_DEFS = new Def[] {
		d("addVarInt32", " ", "%m.varInt32 += (int)(%d);", 0xFF8E24AA),
		d("subVarInt32", " ", "%m.varInt32 -= (int)(%d);", 0xFF8E24AA),
		d("addVarFloat", " ", "%m.varFloat += (float)(%d);", 0xFF8E24AA),
		d("subVarFloat", " ", "%m.varFloat -= (float)(%d);", 0xFF8E24AA),
		d("addVarLong", " ", "%m.varLong += (long)(%d);", 0xFF8E24AA),
		d("subVarLong", " ", "%m.varLong -= (long)(%d);", 0xFF8E24AA),
		d("addVarByte", " ", "%m.varByte += (byte)(%d);", 0xFF8E24AA),
		d("subVarByte", " ", "%m.varByte -= (byte)(%d);", 0xFF8E24AA),
		d("addVarShort", " ", "%m.varShort += (short)(%d);", 0xFF8E24AA),
		d("subVarShort", " ", "%m.varShort -= (short)(%d);", 0xFF8E24AA),
		d("setVarInt32", " ", "%m.varInt32 = (int)(%d);", 0xFF8E24AA),
		d("setVarFloat", " ", "%m.varFloat = (float)(%d);", 0xFF8E24AA),
		d("setVarLong", " ", "%m.varLong = (long)(%d);", 0xFF8E24AA),
		d("setVarChar", " ", "%m.varChar = String.valueOf(%s).charAt(0);", 0xFF8E24AA),
		d("setVarByte", " ", "%m.varByte = (byte)(%d);", 0xFF8E24AA),
		d("setVarShort", " ", "%m.varShort = (short)(%d);", 0xFF8E24AA),
	};

	/**
	 * Built-in English labels. Ye tab use hote hain jab {@code bl_spec_<opcode>} string maujood na ho,
	 * warna palette me kaccha opcode dikhta hai.
	 */
	private static final java.util.HashMap<String, String> LABELS =
			new java.util.HashMap<String, String>();

	static {
		LABELS.put("nbOpXor", "%b xor %b");
		LABELS.put("nbOpBetween", "between %d and %d is %d");
		LABELS.put("nbOpClamp", "limit min %d max %d value %d");
		LABELS.put("nbOpDivisible", "%d divisible by %d");
		LABELS.put("nbOpUShr", "%d unsigned shift right %d");
		LABELS.put("nbOpEqualsIgnoreCase", "%s equals ignore case %s");
		LABELS.put("nbOpIfEmpty", "%s or if empty %s");
		LABELS.put("nbOpTextTernary", "if %b then text %s else %s");
		LABELS.put("setVarByte", "set Byte: %m.varByte to %d");
		LABELS.put("setVarShort", "set Short: %m.varShort to %d");
		LABELS.put("nbPNand", "%b nand %b");
		LABELS.put("nbPNor", "%b nor %b");
		LABELS.put("nbPXnor", "%b xnor %b");
		LABELS.put("nbPImplies", "%b implies %b");
		LABELS.put("nbPGte", "%d >= %d");
		LABELS.put("nbPLte", "%d <= %d");
		LABELS.put("nbPNeq", "%d != %d");
		LABELS.put("nbPEven", "%d is even");
		LABELS.put("nbPOdd", "%d is odd");
		LABELS.put("nbPPositive", "%d is positive");
		LABELS.put("nbPNegative", "%d is negative");
		LABELS.put("nbPZero", "%d is zero");
		LABELS.put("nbPWhole", "%d equals floor of %d");
		LABELS.put("nbPNear", "%d near %d tolerance %d");
		LABELS.put("nbPTextNeq", "%s not equals %s");
		LABELS.put("nbPTextEmpty", "%s is empty");
		LABELS.put("nbPTextBlank", "%s is blank");
		LABELS.put("nbPStarts", "%s starts with %s");
		LABELS.put("nbPEnds", "%s ends with %s");
		LABELS.put("nbPMatches", "%s matches regex %s");
		LABELS.put("nbPDigits", "%s has only digits");
		LABELS.put("nbPIsNull", "%s is null");
		LABELS.put("nbPNumTernary", "if %b then number %d else text %s");
		LABELS.put("nbPCompare", "compare %d with %d");
		LABELS.put("nbQCbrt", "cube root %d");
		LABELS.put("nbQHypot", "hypotenuse %d %d");
		LABELS.put("nbQExp", "e power %d");
		LABELS.put("nbQLn", "ln %d");
		LABELS.put("nbQLog10", "log10 %d");
		LABELS.put("nbQLogBase", "log %d base %d");
		LABELS.put("nbQSinh", "sinh %d");
		LABELS.put("nbQCosh", "cosh %d");
		LABELS.put("nbQTanh", "tanh %d");
		LABELS.put("nbQAtan2", "atan2 y %d x %d");
		LABELS.put("nbQRad", "radians of %d");
		LABELS.put("nbQDeg", "degrees of %d");
		LABELS.put("nbQSign", "sign of %d");
		LABELS.put("nbQSquare", "square %d");
		LABELS.put("nbQCube", "cube %d");
		LABELS.put("nbQRoot", "%d root degree %d");
		LABELS.put("nbQPercent", "%d percent of %d");
		LABELS.put("nbQPercentOf", "%d as percent of %d");
		LABELS.put("nbQAvg", "average %d %d");
		LABELS.put("nbQAvg3", "average %d %d %d");
		LABELS.put("nbQMax3", "max %d %d %d");
		LABELS.put("nbQMin3", "min %d %d %d");
		LABELS.put("nbQDiff", "difference %d %d");
		LABELS.put("nbQFraction", "fraction part of %d");
		LABELS.put("nbQTrunc", "truncate %d");
		LABELS.put("nbQGcd", "gcd %d %d");
		LABELS.put("nbQReciprocal", "reciprocal %d");
		LABELS.put("nbQRint", "nearest even of %d");
		LABELS.put("nbRExists", "file %s exists");
		LABELS.put("nbRIsFile", "%s is a file");
		LABELS.put("nbRIsDir", "%s is a folder");
		LABELS.put("nbRCanRead", "%s is readable");
		LABELS.put("nbRCanWrite", "%s is writable");
		LABELS.put("nbRHidden", "%s is hidden");
		LABELS.put("nbRDelete", "delete file or empty folder %s");
		LABELS.put("nbRMkdirs", "create folders %s");
		LABELS.put("nbRRename", "rename %s to %s");
		LABELS.put("nbRSize", "size in bytes of %s");
		LABELS.put("nbRModified", "last modified of %s");
		LABELS.put("nbRFree", "free space at %s");
		LABELS.put("nbRTotal", "total space at %s");
		LABELS.put("nbRName", "file name of %s");
		LABELS.put("nbRParent", "parent folder of %s");
		LABELS.put("nbRAbs", "absolute path of %s");
		LABELS.put("nbRJoin", "join folder %s with %s");
		LABELS.put("nbRExt", "extension of %s");
		LABELS.put("nbRBase", "name without extension of %s");
		LABELS.put("nbRCount", "item count in folder %s");
		LABELS.put("nbRFilesDir", "app files folder");
		LABELS.put("nbRCacheDir", "app cache folder");
		LABELS.put("nbRExtDir", "app external folder");
		LABELS.put("nbRWrite", "write file %s text %s");
		LABELS.put("nbRAppend", "append file %s text %s");
		LABELS.put("nbRAppendLine", "append to file %s line %s");
		LABELS.put("nbRFirstLine", "first line of %s");
		LABELS.put("nbRLines", "line count of %s");
		LABELS.put("addVarInt32", "increase Int: %m.varInt32 by %d");
		LABELS.put("subVarInt32", "decrease Int: %m.varInt32 by %d");
		LABELS.put("addVarFloat", "increase Float: %m.varFloat by %d");
		LABELS.put("subVarFloat", "decrease Float: %m.varFloat by %d");
		LABELS.put("addVarLong", "increase Long: %m.varLong by %d");
		LABELS.put("subVarLong", "decrease Long: %m.varLong by %d");
		LABELS.put("addVarByte", "increase Byte: %m.varByte by %d");
		LABELS.put("subVarByte", "decrease Byte: %m.varByte by %d");
		LABELS.put("addVarShort", "increase Short: %m.varShort by %d");
		LABELS.put("subVarShort", "decrease Short: %m.varShort by %d");
		LABELS.put("nbOpTernary", "if %b then %d else %d");
		LABELS.put("nbOpBitAnd", "%d bitwise and %d");
		LABELS.put("nbOpBitOr", "%d bitwise or %d");
		LABELS.put("nbOpBitXor", "%d bitwise xor %d");
		LABELS.put("nbOpBitNot", "bitwise not %d");
		LABELS.put("nbOpShl", "%d shift left %d");
		LABELS.put("nbOpShr", "%d shift right %d");
		LABELS.put("nbOpInstanceOf", "%s is %s");
		LABELS.put("nbOpParseNumber", "number from %s");
		LABELS.put("nbOpNumberFormat", "%d decimals of %d");
		LABELS.put("nbResString", "string value %s");
		LABELS.put("nbResDimen", "dimen value %s");
		LABELS.put("nbResColor", "colour value %s");
		LABELS.put("nbResInteger", "integer value %s");
		LABELS.put("nbResBool", "bool value %s");
		LABELS.put("nbCvGetNum", "custom number %s");
		LABELS.put("nbCvGetStr", "custom text %s");
		LABELS.put("nbCvGetBool", "custom boolean %s");
		LABELS.put("nbCvSet", "set %s to %s");
		LABELS.put("setVarInt32", "set Int: %m.varInt32 to %d");
		LABELS.put("setVarFloat", "set Float: %m.varFloat to %d");
		LABELS.put("setVarLong", "set Long: %m.varLong to %d");
		LABELS.put("setVarChar", "set Char: %m.varChar to %s");
	}

	private static final Def[] G27 = new Def[] {
		d("nbPNand", "b", "(!((%b) && (%b)))", 0xFFAD1457),
		d("nbPNor", "b", "(!((%b) || (%b)))", 0xFFAD1457),
		d("nbPXnor", "b", "((%b) == (%b))", 0xFFAD1457),
		d("nbPImplies", "b", "(!(%b) || (%b))", 0xFFAD1457),
		d("nbPGte", "b", "((%d) >= (%d))", 0xFFAD1457),
		d("nbPLte", "b", "((%d) <= (%d))", 0xFFAD1457),
		d("nbPNeq", "b", "((%d) != (%d))", 0xFFAD1457),
		d("nbPEven", "b", "(Math.IEEEremainder((double)(%d), 2) == 0)", 0xFFAD1457),
		d("nbPOdd", "b", "(Math.abs(Math.IEEEremainder((double)(%d), 2)) == 1)", 0xFFAD1457),
		d("nbPPositive", "b", "((%d) > 0)", 0xFFAD1457),
		d("nbPNegative", "b", "((%d) < 0)", 0xFFAD1457),
		d("nbPZero", "b", "((%d) == 0)", 0xFFAD1457),
		d("nbPWhole", "b", "((double)(%d) == Math.floor((double)(%d)))", 0xFFAD1457),
		d("nbPNear", "b", "(Math.abs((%d) - (%d)) <= (%d))", 0xFFAD1457),
		d("nbPTextNeq", "b", "(!String.valueOf(%s).equals(String.valueOf(%s)))", 0xFFAD1457),
		d("nbPTextEmpty", "b", "(String.valueOf(%s).length() == 0)", 0xFFAD1457),
		d("nbPTextBlank", "b", "(String.valueOf(%s).trim().length() == 0)", 0xFFAD1457),
		d("nbPStarts", "b", "(String.valueOf(%s).startsWith(String.valueOf(%s)))", 0xFFAD1457),
		d("nbPEnds", "b", "(String.valueOf(%s).endsWith(String.valueOf(%s)))", 0xFFAD1457),
		d("nbPMatches", "b", "(String.valueOf(%s).matches(String.valueOf(%s)))", 0xFFAD1457),
		d("nbPDigits", "b", "(String.valueOf(%s).matches(\"[0-9]+\"))", 0xFFAD1457),
		d("nbPIsNull", "b", "((Object)(%s) == null)", 0xFFAD1457),
		d("nbPNumTernary", "s", "((%b) ? String.valueOf(%d) : String.valueOf(%s))", 0xFFAD1457),
		d("nbPCompare", "d", "((double)(Double.compare((double)(%d), (double)(%d))))", 0xFFAD1457),
	};

	private static final Def[] G28 = new Def[] {
		d("nbQCbrt", "d", "((double)(Math.cbrt(%d)))", 0xFF00838F),
		d("nbQHypot", "d", "((double)(Math.hypot(%d, %d)))", 0xFF00838F),
		d("nbQExp", "d", "((double)(Math.exp(%d)))", 0xFF00838F),
		d("nbQLn", "d", "((double)(Math.log(%d)))", 0xFF00838F),
		d("nbQLog10", "d", "((double)(Math.log10(%d)))", 0xFF00838F),
		d("nbQLogBase", "d", "((double)(Math.log(%d) / Math.log(%d)))", 0xFF00838F),
		d("nbQSinh", "d", "((double)(Math.sinh(%d)))", 0xFF00838F),
		d("nbQCosh", "d", "((double)(Math.cosh(%d)))", 0xFF00838F),
		d("nbQTanh", "d", "((double)(Math.tanh(%d)))", 0xFF00838F),
		d("nbQAtan2", "d", "((double)(Math.atan2(%d, %d)))", 0xFF00838F),
		d("nbQRad", "d", "((double)(Math.toRadians(%d)))", 0xFF00838F),
		d("nbQDeg", "d", "((double)(Math.toDegrees(%d)))", 0xFF00838F),
		d("nbQSign", "d", "((double)(Math.signum((double)(%d))))", 0xFF00838F),
		d("nbQSquare", "d", "((double)(Math.pow(%d, 2)))", 0xFF00838F),
		d("nbQCube", "d", "((double)(Math.pow(%d, 3)))", 0xFF00838F),
		d("nbQRoot", "d", "((double)(Math.pow(%d, 1.0 / (%d))))", 0xFF00838F),
		d("nbQPercent", "d", "((double)((%d) * (%d) / 100.0))", 0xFF00838F),
		d("nbQPercentOf", "d", "((double)((%d) * 100.0 / (%d)))", 0xFF00838F),
		d("nbQAvg", "d", "((double)(((%d) + (%d)) / 2.0))", 0xFF00838F),
		d("nbQAvg3", "d", "((double)(((%d) + (%d) + (%d)) / 3.0))", 0xFF00838F),
		d("nbQMax3", "d", "((double)(Math.max(%d, Math.max(%d, %d))))", 0xFF00838F),
		d("nbQMin3", "d", "((double)(Math.min(%d, Math.min(%d, %d))))", 0xFF00838F),
		d("nbQDiff", "d", "((double)(Math.abs((%d) - (%d))))", 0xFF00838F),
		d("nbQFraction", "d", "((double)(new java.math.BigDecimal(String.valueOf(%d)).remainder(java.math.BigDecimal.ONE).doubleValue()))", 0xFF00838F),
		d("nbQTrunc", "d", "((double)(new java.math.BigDecimal(String.valueOf(%d)).setScale(0, java.math.RoundingMode.DOWN).doubleValue()))", 0xFF00838F),
		d("nbQGcd", "d", "((double)(java.math.BigInteger.valueOf((long)(%d)).gcd(java.math.BigInteger.valueOf((long)(%d))).doubleValue()))", 0xFF00838F),
		d("nbQReciprocal", "d", "((double)(1.0 / (%d)))", 0xFF00838F),
		d("nbQRint", "d", "((double)(Math.rint(%d)))", 0xFF00838F),
	};

	private static final Def[] G29 = new Def[] {
		d("nbRExists", "b", "new java.io.File(%s).exists()", 0xFF5D4037),
		d("nbRIsFile", "b", "new java.io.File(%s).isFile()", 0xFF5D4037),
		d("nbRIsDir", "b", "new java.io.File(%s).isDirectory()", 0xFF5D4037),
		d("nbRCanRead", "b", "new java.io.File(%s).canRead()", 0xFF5D4037),
		d("nbRCanWrite", "b", "new java.io.File(%s).canWrite()", 0xFF5D4037),
		d("nbRHidden", "b", "new java.io.File(%s).isHidden()", 0xFF5D4037),
		d("nbRDelete", "b", "new java.io.File(%s).delete()", 0xFF5D4037),
		d("nbRMkdirs", "b", "new java.io.File(%s).mkdirs()", 0xFF5D4037),
		d("nbRRename", "b", "new java.io.File(%s).renameTo(new java.io.File(%s))", 0xFF5D4037),
		d("nbRSize", "d", "((double)(new java.io.File(%s).length()))", 0xFF5D4037),
		d("nbRModified", "d", "((double)(new java.io.File(%s).lastModified()))", 0xFF5D4037),
		d("nbRFree", "d", "((double)(new java.io.File(%s).getFreeSpace()))", 0xFF5D4037),
		d("nbRTotal", "d", "((double)(new java.io.File(%s).getTotalSpace()))", 0xFF5D4037),
		d("nbRName", "s", "new java.io.File(%s).getName()", 0xFF5D4037),
		d("nbRParent", "s", "String.valueOf(new java.io.File(%s).getParent())", 0xFF5D4037),
		d("nbRAbs", "s", "new java.io.File(%s).getAbsolutePath()", 0xFF5D4037),
		d("nbRJoin", "s", "new java.io.File(%s, %s).getPath()", 0xFF5D4037),
		d("nbRExt", "s", "((java.util.function.Function<String, String>)(n -> n.lastIndexOf(46) < 0 ? \"\" : n.substring(n.lastIndexOf(46) + 1))).apply(new java.io.File(%s).getName())", 0xFF5D4037),
		d("nbRBase", "s", "((java.util.function.Function<String, String>)(n -> n.lastIndexOf(46) < 1 ? n : n.substring(0, n.lastIndexOf(46)))).apply(new java.io.File(%s).getName())", 0xFF5D4037),
		d("nbRCount", "d", "((java.util.function.ToDoubleFunction<java.io.File>)(d -> d.list() == null ? 0 : d.list().length)).applyAsDouble(new java.io.File(%s))", 0xFF5D4037),
		d("nbRFilesDir", "s", "getFilesDir().getAbsolutePath()", 0xFF5D4037),
		d("nbRCacheDir", "s", "getCacheDir().getAbsolutePath()", 0xFF5D4037),
		d("nbRExtDir", "s", "String.valueOf(getExternalFilesDir(null))", 0xFF5D4037),
		d("nbRWrite", " ", "((java.util.function.BiConsumer<String, String>)((p, t) -> { try { try (java.io.FileWriter w = new java.io.FileWriter(p)) { w.write(t); } } catch (java.io.IOException e) { e.printStackTrace(); } })).accept(%s, %s);", 0xFF5D4037),
		d("nbRAppend", " ", "((java.util.function.BiConsumer<String, String>)((p, t) -> { try { try (java.io.FileWriter w = new java.io.FileWriter(p, true)) { w.write(t); } } catch (java.io.IOException e) { e.printStackTrace(); } })).accept(%s, %s);", 0xFF5D4037),
		d("nbRAppendLine", " ", "((java.util.function.BiConsumer<String, String>)((p, t) -> { try { try (java.io.FileWriter w = new java.io.FileWriter(p, true)) { w.write(t); w.write(10); } } catch (java.io.IOException e) { e.printStackTrace(); } })).accept(%s, %s);", 0xFF5D4037),
		d("nbRFirstLine", "s", "((java.util.function.Function<String, String>)(p -> { try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(p))) { String s = r.readLine(); return s == null ? \"\" : s; } catch (java.io.IOException e) { return \"\"; } })).apply(%s)", 0xFF5D4037),
		d("nbRLines", "d", "((java.util.function.Function<String, Double>)(p -> { try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(p))) { double n = 0; while (r.readLine() != null) n++; return n; } catch (java.io.IOException e) { return 0.0; } })).apply(%s)", 0xFF5D4037),
	};

	/** Palette section headers, isi order me. */
	private static final String[] GROUP_NAMES = new String[] {
		"Text", "Numbers", "List & Map", "Time & File", "Device & UI", "Convert & Logic", "Number tools", "Text tools", "Async & Android", "Date, File & UI+", "Final tools", "TimePickerDialog", "DatePickerDialog", "Progress Dialog", "Notification", "Fragment Adapter", "Cloud Messaging", "Google Login", "Phone Auth", "Async Task", "Text to Speech", "Speech to Text", "Firebase Auth", "Firebase Database", "Operator+", "Resource values", "Custom variable", "Operator Pro", "Math Pro", "File Pro"
	};

	private static final int[] GROUP_COLOURS = new int[] {
		0xFF1565C0, 0xFF2E7D32, 0xFF6A1B9A, 0xFF00695C, 0xFFEF6C00, 0xFFAD1457, 0xFF2E7D32, 0xFF1565C0, 0xFF00838F, 0xFF5D4037, 0xFF37474F, 0xFF26A69A, 0xFF00897B, 0xFF00695C, 0xFF5E35B1, 0xFF1976D2, 0xFFF4511E, 0xFF1976D2, 0xFFD81B60, 0xFF546E7A, 0xFF8E24AA, 0xFFAD1457, 0xFFFFA000, 0xFFFF6F00, 0xFFAD1457, 0xFF00695C, 0xFF6D4C41, 0xFFAD1457, 0xFF00838F, 0xFF5D4037
	};

	private static final int[] GROUP_CATEGORY = new int[] {
		-2, 4, -2, -2, -2, -2, 4, -2, -2, -2, -2, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 3, 3, 0, 3, 4, 5
	};

	/** ComponentBean type jis par ye group dikhta hai, 0 = hamesha. */
	private static final int[] GROUP_REQUIRED = new int[] {
		0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 25, 24, 23, 26, 27, 30, 31, 28, 36, 18, 19, 12, 6, 0, 0, 0, 0, 0, 0
	};

	private static final Def[][] GROUPS = new Def[][] {
		G0, G1, G2, G3, G4, G5, G6, G7, G8, G9, G10, G11, G12, G13, G14, G15, G16, G17, G18, G19, G20, G21, G22, G23, G24, G25, G26, G27, G28, G29
	};

	/** Saare blocks, ek flat list. */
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

	/** Ek palette category ke blocks, har group ka section header ke saath. */
	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex) {
		addToPalette(owner, paletteIndex, null, null);
	}

	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex,
			java.util.HashSet<Integer> present) {
		addToPalette(owner, paletteIndex, present, null);
	}

	/**
	 * @param present project me maujood ComponentBean types; jis group ka component nahi
	 *                hai woh group chhup jata hai (jaise asli editor me).
	 */
	public static void addToPalette(LogicEditorHelpers owner, int paletteIndex,
			java.util.HashSet<Integer> present, java.util.HashSet<Integer> presentViews) {
		if (owner == null) return;
		for (int g = 0; g < GROUPS.length; g++) {
			if (GROUP_CATEGORY[g] != paletteIndex) continue;
			int need = GROUP_REQUIRED[g];
			if (need != 0 && (present == null || !present.contains(Integer.valueOf(need)))) continue;
			try {
				owner.a(GROUP_NAMES[g], GROUP_COLOURS[g]);
			} catch (Throwable ignore) {
			}
			for (int i = 0; i < GROUPS[g].length; i++) {
				Def def = GROUPS[g][i];
				try {
					register(def, owner.getApplicationContext());
					owner.b(def.type, def.opcode);
				} catch (Throwable ignore) {
				}
			}
		}
	}

	// ── 680 unit converter blocks (table se bante hain) ──
	private static final String[] UNIT_NAMES = {"Length", "Mass", "Time", "Area", "Volume", "Speed", "Data", "Temperature", "Pressure", "Energy", "Power", "Angle", "Frequency", "Force", "Density"};
	/** "name:factor[:offset]" ; base = value * factor + offset */
	private static final String[] UNITS = {
		"metre:1,kilometre:1000,centimetre:0.01,millimetre:0.001,micrometre:1.0E-6,nanometre:1.0E-9,mile:1609.344,yard:0.9144,foot:0.3048,inch:0.0254,nautical mile:1852,light year:9.4607304725808E15",
		"kilogram:1,gram:0.001,milligram:1.0E-6,microgram:1.0E-9,tonne:1000,pound:0.45359237,ounce:0.028349523125,stone:6.35029318,carat:0.0002,quintal:100",
		"second:1,millisecond:0.001,microsecond:1.0E-6,nanosecond:1.0E-9,minute:60,hour:3600,day:86400,week:604800,year:31536000",
		"sq metre:1,sq kilometre:1000000,sq centimetre:1.0E-4,sq foot:0.09290304,sq inch:6.4516E-4,sq yard:0.83612736,acre:4046.8564224,hectare:10000",
		"litre:1,millilitre:0.001,cubic metre:1000,cubic centimetre:0.001,cubic foot:28.316846592,cubic inch:0.016387064,US gallon:3.785411784,US quart:0.946352946,US pint:0.473176473,US cup:0.2365882365",
		"metre per sec:1,km per hour:0.2777777777777778,miles per hour:0.44704,knot:0.5144444444444445,feet per sec:0.3048,cm per sec:0.01",
		"byte:1,bit:0.125,KB:1000,MB:1.0E6,GB:1.0E9,TB:1.0E12,KiB:1024,MiB:1048576",
		"celsius:1:0,fahrenheit:0.5555555555555556:-17.77777777777778,kelvin:1:-273.15,rankine:0.5555555555555556:-273.15",
		"pascal:1,kilopascal:1000,bar:100000,psi:6894.757293168,atm:101325,mmHg:133.322387415,hectopascal:100",
		"joule:1,kilojoule:1000,calorie:4.184,kilocalorie:4184,watt hour:3600,kilowatt hour:3600000,BTU:1055.05585262",
		"watt:1,kilowatt:1000,megawatt:1000000,horsepower:745.69987158227,milliwatt:0.001",
		"degree:1,radian:57.29577951308232,gradian:0.9,turn:360",
		"hertz:1,kilohertz:1000,megahertz:1.0E6,gigahertz:1.0E9",
		"newton:1,kilonewton:1000,pound force:4.4482216152605,kilogram force:9.80665",
		"kg per cubic metre:1,g per cubic cm:1000"
	};
	private static Def[] conv;

	public static synchronized Def[] converters() {
		if (conv != null) return conv;
		ArrayList<Def> out = new ArrayList<Def>();
		for (int f = 0; f < UNITS.length; f++) {
			String[] u = UNITS[f].split(",");
			for (int i = 0; i < u.length; i++) {
				for (int j = 0; j < u.length; j++) {
					if (i == j) continue;
					String[] a = u[i].split(":");
					String[] b = u[j].split(":");
					double to = Double.parseDouble(b[1]);
					double k = Double.parseDouble(a[1]) / to;
					double off = ((a.length > 2 ? Double.parseDouble(a[2]) : 0) - (b.length > 2 ? Double.parseDouble(b[2]) : 0)) / to;
					String op = "nbU" + f + "_" + i + "_" + j;
					LABELS.put(op, "%d " + a[0] + " to " + b[0]);
					out.add(d(op, "d", "((double)((%d) * (" + k + ") + (" + off + ")))", 0xFF00838F));
				}
			}
		}
		conv = out.toArray(new Def[out.size()]);
		return conv;
	}

	public static void registerConverters(android.content.Context context) {
		for (Def def : converters()) register(def, context);
	}

	private static void show(LogicEditorHelpers owner, Def def) {
		register(def, owner.getApplicationContext());
		owner.b(def.type, def.opcode);
	}

	public static void showConverters(LogicEditorHelpers owner, int family) {
		owner.a(UNIT_NAMES[family] + " converters", 0xFF00838F);
		for (Def def : converters()) {
			if (def.opcode.startsWith("nbU" + family + "_")) show(owner, def);
		}
	}

	public static String[] converterFamilies() {
		return UNIT_NAMES.clone();
	}

	/** Label me saare shabd match hone chahiye; zyada se zyada 60 result. */
	public static int search(LogicEditorHelpers owner, String query) {
		String[] words = query.toLowerCase(java.util.Locale.US).trim().split("\\s+");
		converters();
		ArrayList<Def> pool = new ArrayList<Def>();
		for (int g = 0; g < GROUPS.length; g++) {
			if (GROUP_REQUIRED[g] == 0) java.util.Collections.addAll(pool, GROUPS[g]);
		}
		java.util.Collections.addAll(pool, converters());
		owner.a("Search: " + query, 0xFF546E7A);
		int found = 0;
		for (Def def : pool) {
			register(def, owner.getApplicationContext());
			String label = String.valueOf(kq.BL_PROFESSIONAL_LABELS.get(def.opcode)).toLowerCase(java.util.Locale.US);
			boolean ok = true;
			for (String w : words) ok &= label.contains(w);
			if (ok && found < 60) {
				owner.b(def.type, def.opcode);
				found++;
			}
		}
		return found;
	}

	/** Saare code templates generator ko de do. */
	public static void registerCode(hb generator) {
		if (generator == null) return;
		for (Def def : converters()) generator.putCustomSpec(def.opcode, def.code);
		for (int g = 0; g < GROUPS.length; g++) {
			for (int i = 0; i < GROUPS[g].length; i++) {
				try {
					generator.putCustomSpec(GROUPS[g][i].opcode, GROUPS[g][i].code);
				} catch (Throwable ignore) {
				}
			}
		}
		for (int i = 0; i < VAR_TYPE_DEFS.length; i++) {
			try {
				generator.putCustomSpec(VAR_TYPE_DEFS[i].opcode, VAR_TYPE_DEFS[i].code);
			} catch (Throwable ignore) {
			}
		}
	}

	/**
	 * Ek block ko teen tables me register karta hai:
	 * et (colour), eu (spec + slot types) aur kq (label — strings_block.xml se,
	 * isliye device language follow karta hai).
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
			eu.registerParams(def.opcode, paramsOf(def));
		} catch (Throwable ignore) {
		}
		putLabel(def, context);
	}

	/**
	 * Container blocks: slot index (0-based, template order) jo statement body hai,
	 * user ka value nahi. Editor usko block ke andar ka stack banata hai.
	 */
	private static final java.util.HashMap<String, int[]> BODY_SLOTS =
			new java.util.HashMap<String, int[]>();

	static {
		BODY_SLOTS.put("nbLxThread", new int[]{0});
		BODY_SLOTS.put("nbLxTry", new int[]{0});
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
	 * Ek block ke slot types, template order me: {@code %d} number, {@code %b} boolean,
	 * {@code %m.x / %v.x / %c.x} component, {@code %s} text.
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
			if (text == null) text = LABELS.get(def.opcode);
			kq.BL_PROFESSIONAL_LABELS.put(def.opcode, text != null ? text : def.opcode);
		} catch (Throwable ignore) {
		}
	}

	/**
	 * Naye variable types ke set blocks ko tables me register karta hai (colour, spec, params, label).
	 * Palette me block add karna caller ka kaam hai, kyunki wo {@code LogicEditorPalette.k()} se hota hai
	 * (jaise {@code setVarBoolean} / {@code setVarInt}).
	 */
	public static void registerVarTypeSetBlocks(android.content.Context context) {
		for (int i = 0; i < VAR_TYPE_DEFS.length; i++) {
			register(VAR_TYPE_DEFS[i], context);
		}
	}
}
