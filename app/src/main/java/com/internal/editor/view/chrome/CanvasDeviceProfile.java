package com.nexusteam.internal.editor.view.chrome;

/**
 * One entry of the canvas device-preview switcher (Phone / Tablet / Desktop ...).
 *
 * <p>The design canvas used to be locked to the metrics of the phone the editor runs on
 * ({@code getResources().getDisplayMetrics()}), so a layout could never be checked on a tablet or
 * a desktop frame. A profile replaces those metrics with a fixed dp size, and the existing fit
 * logic in {@code ViewEditor.a()} scales that frame into the free canvas area.</p>
 *
 * <p>Pure Java on purpose: no Android imports, so the geometry stays unit-testable.</p>
 */
public final class CanvasDeviceProfile {

	public static final int KIND_AUTO = 0;
	public static final int KIND_PHONE = 1;
	public static final int KIND_TABLET = 2;
	public static final int KIND_DESKTOP = 3;

	/** Suffix appended to the persisted id when the frame is rotated to landscape. */
	private static final String LANDSCAPE_SUFFIX = "#land";

	private static final CanvasDeviceProfile[] ALL = new CanvasDeviceProfile[]{
			new CanvasDeviceProfile("auto", KIND_AUTO, 0, 0, 0, 0, 0,
					"Auto", "ऑटो"),
			new CanvasDeviceProfile("phone_s", KIND_PHONE, 360, 800, 24, 48, 24,
					"Phone 360 × 800", "फ़ोन 360 × 800"),
			new CanvasDeviceProfile("phone_l", KIND_PHONE, 412, 915, 24, 48, 24,
					"Phone 412 × 915", "फ़ोन 412 × 915"),
			new CanvasDeviceProfile("tablet_7", KIND_TABLET, 600, 960, 24, 48, 24,
					"Tablet 7\" 600 × 960", "टैबलेट 7\" 600 × 960"),
			new CanvasDeviceProfile("tablet_10", KIND_TABLET, 800, 1280, 24, 48, 24,
					"Tablet 10\" 800 × 1280", "टैबलेट 10\" 800 × 1280"),
			new CanvasDeviceProfile("desktop", KIND_DESKTOP, 1280, 800, 24, 48, 24,
					"Desktop 1280 × 800", "डेस्कटॉप 1280 × 800")
	};

	private final String id;
	private final int kind;
	private final int widthDp;
	private final int heightDp;
	private final int statusBarDp;
	private final int toolbarDp;
	private final int navBarDp;
	private final String labelEn;
	private final String labelHi;
	private final boolean landscape;

	private CanvasDeviceProfile(String id, int kind, int widthDp, int heightDp,
			int statusBarDp, int toolbarDp, int navBarDp, String labelEn, String labelHi) {
		this(id, kind, widthDp, heightDp, statusBarDp, toolbarDp, navBarDp, labelEn, labelHi, false);
	}

	private CanvasDeviceProfile(String id, int kind, int widthDp, int heightDp,
			int statusBarDp, int toolbarDp, int navBarDp, String labelEn, String labelHi,
			boolean landscape) {
		this.id = id;
		this.kind = kind;
		this.widthDp = widthDp;
		this.heightDp = heightDp;
		this.statusBarDp = statusBarDp;
		this.toolbarDp = toolbarDp;
		this.navBarDp = navBarDp;
		this.labelEn = labelEn;
		this.labelHi = labelHi;
		this.landscape = landscape;
	}

	/** Every preset, in the order the picker shows them. */
	public static CanvasDeviceProfile[] all() {
		CanvasDeviceProfile[] copy = new CanvasDeviceProfile[ALL.length];
		System.arraycopy(ALL, 0, copy, 0, ALL.length);
		return copy;
	}

	/** The "use this phone's real metrics" entry — the old behaviour. */
	public static CanvasDeviceProfile auto() {
		return ALL[0];
	}

	public static CanvasDeviceProfile phone() {
		return ALL[1];
	}

	/** Default preset for one {@code KIND_*} — used by the three segments of the switcher. */
	public static CanvasDeviceProfile forKind(int kind) {
		for (int i = 0; i < ALL.length; i++) {
			if (ALL[i].kind == kind) return ALL[i];
		}
		return ALL[1];
	}

	/** A free width/height frame, clamped to something a phone can still render. */
	public static CanvasDeviceProfile custom(int widthDp, int heightDp) {
		int w = Math.max(240, Math.min(2000, widthDp));
		int h = Math.max(240, Math.min(2400, heightDp));
		return new CanvasDeviceProfile("custom", KIND_PHONE, w, h, 24, 48, 24,
				"Custom " + w + " × " + h, "कस्टम " + w + " × " + h);
	}

	public boolean isCustom() {
		return "custom".equals(id);
	}

	/** Never null: an unknown id falls back to {@link #auto()}. */
	public static CanvasDeviceProfile byId(String value) {
		if (value == null) return auto();
		String id = value.trim();
		boolean landscape = false;
		if (id.endsWith(LANDSCAPE_SUFFIX)) {
			landscape = true;
			id = id.substring(0, id.length() - LANDSCAPE_SUFFIX.length());
		}
		for (int i = 0; i < ALL.length; i++) {
			if (ALL[i].id.equals(id)) {
				return landscape ? ALL[i].withLandscape(true) : ALL[i];
			}
		}
		return auto();
	}

	public String id() {
		return id;
	}

	/** {@link #id()} plus the rotation suffix — the value that goes into SharedPreferences. */
	public String persistId() {
		return landscape ? id + LANDSCAPE_SUFFIX : id;
	}

	public int kind() {
		return kind;
	}

	public boolean isAuto() {
		return kind == KIND_AUTO;
	}

	public boolean isLandscape() {
		return landscape;
	}

	/** True for the frames that are wider than they are tall. */
	public boolean isWide() {
		return effectiveWidthDp() > effectiveHeightDp();
	}

	public int widthDp() {
		return effectiveWidthDp();
	}

	public int heightDp() {
		return effectiveHeightDp();
	}

	private int effectiveWidthDp() {
		return landscape ? heightDp : widthDp;
	}

	private int effectiveHeightDp() {
		return landscape ? widthDp : heightDp;
	}

	/** Simulated status-bar height of the frame (px). */
	public int statusBarPx(float density) {
		return Math.max(1, Math.round(statusBarDp * density));
	}

	/** Simulated app-toolbar height of the frame (px). */
	public int toolbarPx(float density) {
		return Math.max(1, Math.round(toolbarDp * density));
	}

	/** Simulated navigation-bar height of the frame (px). */
	public int navBarPx(float density) {
		return Math.max(1, Math.round(navBarDp * density));
	}

	/** Frame width in pixels. {@link #isAuto()} returns 0: the caller uses the real display. */
	public int widthPx(float density) {
		if (isAuto()) return 0;
		return Math.max(1, Math.round(effectiveWidthDp() * density));
	}

	/** Frame height in pixels. {@link #isAuto()} returns 0: the caller uses the real display. */
	public int heightPx(float density) {
		if (isAuto()) return 0;
		return Math.max(1, Math.round(effectiveHeightDp() * density));
	}

	public CanvasDeviceProfile withLandscape(boolean value) {
		if (isAuto() || value == landscape) return this;
		return new CanvasDeviceProfile(id, kind, widthDp, heightDp, statusBarDp, toolbarDp,
				navBarDp, labelEn, labelHi, value);
	}

	public CanvasDeviceProfile rotated() {
		return withLandscape(!landscape);
	}

	public String label(boolean hindi) {
		return hindi ? labelHi : labelEn;
	}

	/** "360 × 800 dp" — shown under the switcher so the user knows the frame size. */
	public String dimensions(boolean hindi) {
		if (isAuto()) return hindi ? "यह डिवाइस" : "this device";
		return effectiveWidthDp() + " × " + effectiveHeightDp() + " dp";
	}

	/** Short tag for the segmented control: "Phone", "Tablet", "Desktop", "Auto". */
	public String shortLabel(boolean hindi) {
		switch (kind) {
			case KIND_PHONE:
				return hindi ? "फ़ोन" : "Phone";
			case KIND_TABLET:
				return hindi ? "टैबलेट" : "Tablet";
			case KIND_DESKTOP:
				return hindi ? "डेस्कटॉप" : "Desktop";
			default:
				return hindi ? "ऑटो" : "Auto";
		}
	}

	@Override
	public String toString() {
		return label(false) + (landscape ? " (landscape)" : "");
	}
}
