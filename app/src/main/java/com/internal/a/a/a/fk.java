package com.nexusteam.internal;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nexusteam.blacklogics.R;

/* JADX INFO: loaded from: classes.dex */
public class fk extends FrameLayout {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    View f141a;
    View b;
    TextView c;
    TextView d;
    public LinearLayout e;
    public LinearLayout f;
    public View g;
    TextView h;
    AnimatorSet i;
    AnimatorSet j;
    AnimatorSet k;
    AnimatorSet l;
    public fj m;
    public fj n;
    public fj o;
    private Context p;

    public fk(Context context) {
        super(context);
        a(context);
    }

    private void a(Context context) {
        this.p = context;
        kp.a(context, this, R.layout.fr_logic_list_item_buttons);
        this.f = (LinearLayout) findViewById(R.id.project_buttons);
        this.e = (LinearLayout) findViewById(R.id.ll_warning);
        this.g = findViewById(R.id.confirm_layout);
        this.f141a = findViewById(R.id.confirm_yes);
        this.b = findViewById(R.id.confirm_no);
        this.h = (TextView) findViewById(R.id.tv_warning_message);
        this.c = (TextView) findViewById(R.id.confirm_yes_text);
        this.c.setText(kq.a().a(getContext(), R.string.common_word_continue));
        this.d = (TextView) findViewById(R.id.confirm_no_text);
        this.d.setText(kq.a().a(getContext(), R.string.common_word_cancel));
        this.g.setVisibility(4);
        this.e.setVisibility(8);
        this.h.setText(kq.a().a(getContext(), R.string.common_message_confirm));
        this.m = a(0, R.drawable.ic_reset_color_32dp, kq.a().a(context, R.string.common_word_reset));
        this.n = a(1, R.drawable.delete_96, kq.a().a(context, R.string.common_word_delete));
        this.o = a(2, R.drawable.ic_bookmark_red_48dp, kq.a().a(context, R.string.logic_list_menu_add_to_collection));
        this.o.setVisibility(8);
        this.f.addView(this.m);
        this.f.addView(this.n);
        this.f.addView(this.o);
        this.i = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_top_in);
        this.j = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_top_out);
        this.k = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_bottom_in);
        this.l = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_bottom_out);
    }

    public void setButtonOnClickListener(View.OnClickListener onClickListener) {
        this.f141a.setOnClickListener(onClickListener);
        this.b.setOnClickListener(onClickListener);
        this.m.setOnClickListener(onClickListener);
        this.n.setOnClickListener(onClickListener);
        this.o.setOnClickListener(onClickListener);
    }

    private fj a(int i, int i2, String str) {
        fj fjVar = new fj(this.p);
        fjVar.f140a = i;
        fjVar.c.setImageResource(i2);
        fjVar.d.setText(str);
        return fjVar;
    }

    public void a() {
        this.j.setTarget(this.f);
        this.i.setTarget(this.g);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(this.j).with(this.i);
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: a.a.a.fk.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                fk.this.e.setVisibility(0);
                fk.this.g.setVisibility(0);
                fk.this.n.setEnabled(false);
                fk.this.b.setEnabled(false);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                fk.this.n.setEnabled(false);
                fk.this.b.setEnabled(true);
                fk.this.f.setVisibility(4);
            }
        });
        animatorSet.start();
    }

    public void b() {
        this.k.setTarget(this.f);
        this.l.setTarget(this.g);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(this.k).with(this.l);
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: a.a.a.fk.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                fk.this.e.setVisibility(8);
                fk.this.f.setVisibility(0);
                fk.this.n.setEnabled(false);
                fk.this.b.setEnabled(false);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                fk.this.n.setEnabled(true);
                fk.this.b.setEnabled(false);
                fk.this.g.setVisibility(4);
            }
        });
        animatorSet.start();
    }

    public void c() {
        this.n.setVisibility(0);
    }

    public void d() {
        this.n.setVisibility(8);
    }

    public void e() {
        this.o.setVisibility(0);
    }

    public void f() {
        this.o.setVisibility(8);
    }
}
