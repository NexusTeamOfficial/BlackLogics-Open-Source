package com.nexusteam.internal;

import android.content.Context;
import java.util.Random;

public class ds {

    private kv f95a;
    private int b;
    private int c;

    /**
     * The field initialiser used to read {@code f95a} before the constructor assigned it,
     * so every construction threw a NullPointerException. The read now happens after the
     * SharedPreferences wrapper exists.
     */
    public ds(Context context) {
        this.f95a = new kv(context, "U1");
        this.b = this.f95a.e("U1I0");
        this.c = (this.b <= 3 ? this.b : 3) * 20;
    }

    public boolean a() {
        return new Random().nextInt(100) < this.c;
    }
}
