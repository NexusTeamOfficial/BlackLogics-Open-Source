package com.nexusteam.blacklogics.tools;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;


import com.nexusteam.blacklogics.R;

import a.a.a.GB;
import a.a.a.rB;
import a.a.a.xB;

public class CollectErrorActivity extends Activity {
    
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent != null) {
            final String error = intent.getStringExtra("error");
            
            new AlertDialog.Builder(this)
            .setTitle(xB.b().a(getApplicationContext(), R.string.common_error_an_error_occurred))
            .setMessage(StringResourceManager.a().a((Context) this, R.string.ui_an_error_occurred_while_running_application))
            .setPositiveButton(StringResourceManager.a().a((Context) this, R.string.ui_send), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String log = "SKETCHWARE ver=" + GB.d(getApplicationContext())
                    + "\nLocale=" + GB.g(getApplicationContext())
                    + "\nVERSION.RELEASE : " + Build.VERSION.RELEASE
                    + "\nBOARD : " + Build.BOARD
                    + "\nBOOTLOADER : " + Build.BOOTLOADER
                    + "\nBRAND : " + Build.BRAND
                    + "\nCPU_ABI : " + Build.CPU_ABI
                    + "\nCPU_ABI2 : " + Build.CPU_ABI2
                    + "\nDISPLAY : " + Build.DISPLAY
                    + "\nFINGERPRINT : " + Build.FINGERPRINT
                    + "\nHARDWARE : " + Build.HARDWARE
                    + "\nMANUFACTURER : " + Build.MANUFACTURER
                    + "\nMODEL : " + Build.MODEL
                    + "\r\n" + error;
                    new a().execute(log);
                }
            })
            .setNegativeButton(StringResourceManager.a().a((Context) this, R.string.ui_no), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    finish();
                }
            })
            .show();
            
        }
    }
    
    class a extends AsyncTask<String, String, String> {
        
        public String doInBackground(String... strArr) {
            new rB().a(strArr[0]);
            return null;
        }
        
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            finish();
        }
    }
}
