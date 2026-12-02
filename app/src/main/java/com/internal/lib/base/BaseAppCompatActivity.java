package com.nexusteam.internal.lib.base;
import com.nexusteam.blacklogics.R;

import android.os.Build;
import com.nexusteam.internal.dt;
import com.nexusteam.internal.jp;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.jz;
import com.nexusteam.internal.ka;
import com.nexusteam.internal.mc;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Environment;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.analytics.Tracker;
import java.util.ArrayList;
import java.util.Iterator;

public class BaseAppCompatActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity {
	protected Tracker J;
	@Deprecated
	public Context K;
	protected jz L;
	public ka M;
	public jp N;
	public dt O;
	
	private ArrayList<jq> f1571a;
	
	protected void onCreate(Bundle bundle) {
		super.onCreate(bundle);
		this.K = getApplicationContext();
		this.N = new jp(getApplicationContext());
		this.O = new dt(getApplicationContext());
		
		
		
		this.f1571a = new ArrayList<>();
		this.L = new jz(this);
		mc.a(getApplicationContext(), false);
		this.M = new ka(this);
	}
	
	public void a(jq jqVar) {
		this.f1571a.add(jqVar);
	}
	
	public void m() {
		if (this.L != null && !this.L.isShowing() && !isFinishing()) {
			this.L.show();
		}
	}
	public boolean n() {
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			return Environment.isExternalStorageManager();
		} else {
			return ContextCompat.checkSelfPermission(this,
			android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
			== PackageManager.PERMISSION_GRANTED;
		}
	}
	
	public void a(DialogInterface.OnCancelListener onCancelListener) {
		if (this.M != null && !this.M.isShowing()) {
			this.M.setOnCancelListener(onCancelListener);
			this.M.show();
		}
	}
	
	public void d(String str) {
		if (this.M != null && this.M.isShowing()) {
			this.M.a(str);
		}
	}
	
	public void o() {
		try {
			if (this.L != null && this.L.isShowing()) {
				this.L.dismiss();
			}
		} catch (Exception unused) {
			this.L = null;
			this.L = new jz(this);
		}
	}
	
	public void p() {
		try {
			if (this.M != null && this.M.isShowing()) {
				this.M.dismiss();
			}
		} catch (Exception unused) {
			this.M = null;
			this.M = new ka(this);
		}
	}
	
	protected void onResume() {
		super.onResume();
		if (this.L != null && this.L.isShowing()) {
			this.L.b();
		}
	}
	
	protected void onPause() {
		if (this.L != null && this.L.isShowing()) {
			this.L.a();
		}
		super.onPause();
	}
	
	protected void onDestroy() {
		q();
		if (this.L != null && this.L.isShowing()) {
			this.L.c();
		}
		super.onDestroy();
	}
	
	public void q() {
		Iterator<jq> it = this.f1571a.iterator();
		while (it.hasNext()) {
			jq next = it.next();
			if (next.getStatus() != AsyncTask.Status.FINISHED && !next.isCancelled()) {
				next.cancel(true);
			}
		}
		this.f1571a.clear();
	}
}
