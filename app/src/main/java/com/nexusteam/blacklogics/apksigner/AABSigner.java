package com.nexusteam.blacklogics.apksigner;

import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.sdk.project.keystore.JarSigner;
import com.nexusteam.sdk.project.keystore.KeystoreUtil;
import com.nexusteam.sdk.project.keystore.ProjectKeystoreHandler;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import java.io.File;
import java.util.zip.ZipFile;

/**
 * AAB signer (pure Java, jarsigner binary ki zarurat nahi).
 *
 * Mode.AUTO    : project keystore (agar set + enabled) warna test key
 * Mode.PROJECT : sirf project keystore, na ho to error
 * Mode.TEST    : hamesha test key
 *
 * Pehle wala version "jarsigner" command chalata tha jo Android pe hota hi nahi,
 * aur file exist karne ko hi "signed" maan leta tha - isliye AAB asal me unsigned rehta tha.
 */
public class AABSigner {

	public static class Mode {
		public static final int TEST = 0;
		public static final int PROJECT = 1;
		public static final int AUTO = 2;
	}

	private final Project mProject;
	private final String mAabInputPath;
	private final String mAabOutputPath;
	private final int mMode;

	private String mSignerInfo = "";
	private boolean mUsedProjectKey = false;

	public AABSigner(Project project, String inputPath, String outputPath, int mode) {
		mProject = project;
		mAabInputPath = inputPath;
		mAabOutputPath = outputPath;
		mMode = mode;
	}

	/** sign() ke baad: kaunsi key use hui (alias + SHA-256 fingerprint) */
	public String getSignerInfo() {
		return mSignerInfo;
	}

	public boolean isUsedProjectKey() {
		return mUsedProjectKey;
	}

	public void sign() throws Exception {
		log("Starting AAB sign: " + mAabInputPath);

		File input = new File(mAabInputPath);
		if (!input.exists() || input.length() < 1000) {
			throw new CompilerException("AAB input not found or invalid: " + mAabInputPath);
		}

		File output = new File(mAabOutputPath);
		File parent = output.getParentFile();
		if (parent != null && !parent.exists()) {
			parent.mkdirs();
		}

		KeystoreUtil.KeyMaterial km = resolveKey();

		String label = mUsedProjectKey ? "project keystore" : "test key (NOT for Play Store)";
		mSignerInfo = label + " | alias=" + km.alias
		+ " | SHA-256=" + KeystoreUtil.fingerprint(km.chain[0], "SHA-256");
		log("Signing with " + mSignerInfo);

		File temp = new File(input.getParentFile(), "aab_sign_temp.aab");
		if (temp.exists()) {
			temp.delete();
		}

		try {
			JarSigner.sign(input, temp, km.key, km.chain, km.alias);

			// sanity: signed file khulti hai aur signature files hain
			ZipFile zf = new ZipFile(temp);
			try {
				if (zf.getEntry("META-INF/MANIFEST.MF") == null) {
					throw new CompilerException("Signed AAB me META-INF/MANIFEST.MF nahi mila");
				}
			} finally {
				zf.close();
			}

			if (output.exists()) {
				output.delete();
			}
			if (!temp.renameTo(output)) {
				throw new CompilerException("Signed AAB save nahi ho paya: " + mAabOutputPath);
			}
		} finally {
			if (temp.exists()) {
				temp.delete();
			}
		}

		log("AAB signed -> " + mAabOutputPath + " (" + output.length() + " bytes)");
	}

	private KeystoreUtil.KeyMaterial resolveKey() throws Exception {
		ProjectKeystoreHandler h = new ProjectKeystoreHandler(mProject.getId());

		boolean useProject = (mMode == Mode.PROJECT)
		|| (mMode == Mode.AUTO && h.isUseProjectKeystore());

		if (useProject) {
			if (!h.hasKeystore()) {
				throw new CompilerException(
				"Project keystore set nahi hai. Keystore Manager me import ya create karo.");
			}
			mUsedProjectKey = true;
			return h.loadKeyMaterial();
		}

		mUsedProjectKey = false;
		return ProjectKeystoreHandler.loadDebugKey();
	}

	private void log(String msg) {
		if (mProject != null && mProject.getLogger() != null) {
			mProject.getLogger().d("AABSigner", msg);
		}
	}
}
