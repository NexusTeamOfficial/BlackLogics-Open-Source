package com.nexusteam.blacklogics.ui;
import com.nexusteam.internal.StringResourceManager;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;

import androidx.annotation.NonNull;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.SourceCodeData;
import com.nexusteam.blacklogics.model.SourceCodeConfig;
import com.nexusteam.blacklogics.utils.SourceCodeHelper;

import io.github.rosemoe.sora.widget.CodeEditor;

import static com.nexusteam.blacklogics.utils.BlackLogicsUtil.getDip;

/**
 * Kept so every existing call site compiles unchanged.
 *
 * <p>Read-only code now opens {@link SourceCodeActivity} — a full screen with a toolbar, copy,
 * word wrap and text-size controls — instead of an alert wrapping the editor.</p>
 *
 * <p>{@link #showEditable} still uses a dialog on purpose: it hands the edited text back through
 * an {@link EditableCallback}, and a callback cannot survive an activity boundary. Turning it
 * into a screen would change the API for every caller, so it stays inline.</p>
 */
public class SourceCodeDialog {

	private static MaterialAlertDialogBuilder createDialogBuilder(Context context) {
		return new MaterialAlertDialogBuilder(
		context,
		com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog);
	}

	public static void show(@NonNull Context context, String code) {
		show(context, SourceCodeHelper.createDefaultSourceCodeData(code),
		SourceCodeHelper.getDefaultConfig());
	}

	public static void show(@NonNull Context context, String code, String language) {
		show(context, SourceCodeHelper.createSourceCodeData(code, language),
		SourceCodeHelper.getDefaultConfig());
	}

	public static void show(@NonNull Context context, SourceCodeData data) {
		show(context, data, SourceCodeHelper.getDefaultConfig());
	}

	/** Read-only viewer — now a full activity. */
	public static void show(@NonNull Context context, SourceCodeData data,
	@NonNull SourceCodeConfig config) {
		Intent intent = new Intent(context, SourceCodeActivity.class);
		intent.putExtra(SourceCodeActivity.EXTRA_CODE, data.getCode());
		intent.putExtra(SourceCodeActivity.EXTRA_LANGUAGE, data.getLanguage());
		intent.putExtra(SourceCodeActivity.EXTRA_TITLE, data.getTitle());
		intent.putExtra(SourceCodeActivity.EXTRA_EDITABLE, false);
		if (!(context instanceof Activity)) {
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		}
		context.startActivity(intent);
	}

	public static void showWithTitle(@NonNull Context context, String code, String title) {
		SourceCodeData data = SourceCodeHelper.createDefaultSourceCodeData(code);
		data.setTitle(title);
		show(context, data, SourceCodeHelper.getDefaultConfig());
	}

	/** Editable code — stays a dialog, see the class comment. */
	public static void showEditable(@NonNull Context context, String code,
	final EditableCallback callback) {
		SourceCodeData data = SourceCodeHelper.createDefaultSourceCodeData(code);
		data.setEditable(true);
		data.setTitle(StringResourceManager.a().a(context, R.string.ui_edit_code));
		showEditableDialog(context, data, SourceCodeHelper.getDefaultConfig(), callback);
	}

	private static void showEditableDialog(@NonNull final Context context,
	@NonNull final SourceCodeData data,
	@NonNull final SourceCodeConfig config,
	final EditableCallback callback) {
		final CodeEditor codeEditor = SourceCodeHelper.createCodeEditor(context, data, config);

		MaterialAlertDialogBuilder builder = createDialogBuilder(context);

		builder.setTitle(data.getTitle())
		.setIcon(R.drawable.code_icon)
		.setPositiveButton(StringResourceManager.a().a(context, R.string.common_word_save),
		new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int which) {
				if (callback != null) {
					callback.onSave(codeEditor.getText().toString());
				}
			}
		})
		.setNegativeButton(StringResourceManager.a().a(context, R.string.cancel), null)
		.setView(codeEditor,
		(int) getDip(context, 24),
		(int) getDip(context, 8),
		(int) getDip(context, 24),
		(int) getDip(context, 8));

		builder.show();
	}

	public interface EditableCallback {
		void onSave(String modifiedCode);
	}
}
