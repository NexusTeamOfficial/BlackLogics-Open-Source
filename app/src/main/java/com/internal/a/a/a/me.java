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

/**
 * Project options menu widget.
 *
 * Shows a row of action buttons (Settings, Publish, Sign/Export, Delete, New)
 * and a confirmation overlay used when the user taps Delete.
 *
 * Public fields {@code o} and {@code p} are kept with their original names
 * because they are accessed from outside this class.
 */
public class me extends FrameLayout {

    // ---- Confirmation overlay views ----
    private TextView confirmTitle;
    private View confirmYesButton;
    private View confirmNoButton;
    private TextView confirmYesText;
    private TextView confirmNoText;

    // ---- Animators ----
    private AnimatorSet flipTopIn;       // buttons -> confirm (buttons out)
    private AnimatorSet flipTopOut;      // confirm -> buttons (confirm out)
    private AnimatorSet flipBottomIn;    // confirm -> buttons (buttons in)
    private AnimatorSet flipBottomOut;   // buttons -> confirm (confirm in)

    // ---- Action buttons ----
    private md settingsButton;
    private md publishButton;
    private md signButton;
    private md deleteButton;
    private md newButton;

    // ---- Public container views (names must stay o / p — accessed externally) ----
    public View o;                       // = confirm_layout
    public LinearLayout p;               // = project_buttons

    private Context context;

    public me(Context context) {
        super(context);
        init(context);
    }

    private void init(Context context) {
        this.context = context;
        ViewHelper.a(context, this, R.layout.myproject_buttons);

        bindViews();
        setupConfirmTexts();
        createActionButtons();
        loadAnimators();
    }

    /** Find and store references to the views defined in myproject_buttons.xml. */
    private void bindViews() {
        p = findViewById(R.id.project_buttons);
        o = findViewById(R.id.confirm_layout);
        confirmTitle     = findViewById(R.id.confirm_title);
        confirmYesButton = findViewById(R.id.confirm_yes);
        confirmNoButton  = findViewById(R.id.confirm_no);
        confirmYesText   = findViewById(R.id.confirm_yes_text);
        confirmNoText    = findViewById(R.id.confirm_no_text);
    }

    /** Set the localized text for the delete-confirmation overlay. */
    private void setupConfirmTexts() {
        confirmTitle.setText(StringResourceManager.a().a(getContext(),
                R.string.myprojects_confirm_project_delete));

        confirmYesText.setText(StringResourceManager.a().a(context,
                R.string.common_word_delete));

        confirmNoText.setText(StringResourceManager.a().a(context,
                R.string.common_word_cancel));

        o.setVisibility(View.INVISIBLE);
    }

    /** Create the action buttons and add them to the container. */
    private void createActionButtons() {
        settingsButton = createActionButton(0, R.drawable.settings_96,
                R.string.myprojects_list_menu_title_settings);

        publishButton  = createActionButton(1, R.drawable.google_play_48,
                R.string.myprojects_list_menu_title_publish);

        signButton     = createActionButton(2, R.drawable.ic_export_grey_48dp,
                R.string.myprojects_list_menu_title_sign_export);

        deleteButton   = createActionButton(3, R.drawable.ic_delete_grey_48dp,
                R.string.myprojects_list_menu_title_delete);

        // New button (id = 4) — handled by MyProjectsActivity's click listener.
        newButton      = createActionButton(4, R.drawable.icon_settings_round_grey,
                "Settings");
        p.addView(settingsButton);
        p.addView(publishButton);
        p.addView(signButton);
        p.addView(deleteButton);
        p.addView(newButton);
    }

    /** Load the flip animators used for switching between buttons and confirm state. */
    private void loadAnimators() {
        flipTopIn     = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_top_in);
        flipTopOut    = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_top_out);
        flipBottomIn  = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_bottom_in);
        flipBottomOut = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.flip_bottom_out);
    }

    /** Helper to build a single action button from a string resource. */
    private md createActionButton(int actionId, int iconRes, int labelRes) {
        String label = StringResourceManager.a().a(context, labelRes);
        return createActionButton(actionId, iconRes, label);
    }

    /** Helper to build a single action button from a raw label string. */
    private md createActionButton(int actionId, int iconRes, String label) {
        md button = new md(this.context);
        button.f375a = actionId;
        button.c.setImageResource(iconRes);
        button.d.setText(label);
        return button;
    }

    /** Register the same click listener for every button (actions + confirm). */
    public void setButtonOnClickListener(OnClickListener listener) {
        confirmYesButton.setOnClickListener(listener);
        confirmNoButton.setOnClickListener(listener);

        settingsButton.setOnClickListener(listener);
        publishButton.setOnClickListener(listener);
        signButton.setOnClickListener(listener);
        deleteButton.setOnClickListener(listener);
        newButton.setOnClickListener(listener);
    }

    /**
     * Animate from "buttons" state to "confirm" state.
     * (Called when the user taps Delete.)
     */
    public void a() {
        flipTopOut.setTarget(p);
        flipTopIn.setTarget(o);

        AnimatorSet set = new AnimatorSet();
        set.play(flipTopOut).with(flipTopIn);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                o.setVisibility(View.VISIBLE);
                deleteButton.setEnabled(false);
                confirmNoButton.setEnabled(false);
                newButton.setEnabled(false);
            }

            @Override
            public void onAnimationEnd(Animator animator) {
                deleteButton.setEnabled(false);
                confirmNoButton.setEnabled(true);
                newButton.setEnabled(false);
                p.setVisibility(View.INVISIBLE);
            }
        });
        set.start();
    }

    /**
     * Animate from "confirm" state back to "buttons" state.
     * (Called when the user cancels the delete confirmation.)
     */
    public void b() {
        flipBottomIn.setTarget(p);
        flipBottomOut.setTarget(o);

        AnimatorSet set = new AnimatorSet();
        set.play(flipBottomIn).with(flipBottomOut);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                p.setVisibility(View.VISIBLE);
                deleteButton.setEnabled(false);
                confirmNoButton.setEnabled(false);
                newButton.setEnabled(false);
            }

            @Override
            public void onAnimationEnd(Animator animator) {
                deleteButton.setEnabled(true);
                confirmNoButton.setEnabled(false);
                newButton.setEnabled(true);
                o.setVisibility(View.INVISIBLE);
            }
        });
        set.start();
    }
}