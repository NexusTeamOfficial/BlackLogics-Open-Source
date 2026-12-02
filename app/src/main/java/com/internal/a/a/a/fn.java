package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.widget.TextView;
import android.widget.RelativeLayout.LayoutParams;

/**
 * fn = BLOCK ARGUMENT FIELD (the small rounded/boolean/string slot inside a block).
 * type "b" = boolean slot, "d" = number slot, "n" = number (no menu), "s" = string slot,
 * "m" = dropdown (menu) slot.
 *
 * Class name and non-private member names are unchanged on purpose (used by other classes).
 */
public class fn extends fo {
   private Context context;
   /** current value for slots that have no text label (boolean / number-less types) */
   private Object argValue = "";
   /** the text label that shows the value */
   private TextView valueLabel;
   /** the "type :" label shown in front of a dropdown value */
   private TextView typeLabel;
   private int minLabelWidth = 20;
   private int labelPadding = 4;
   private int typeMargin = 2;
   private int leftMargin = 0;
   private int rightMargin = 0;

   public fn(Context context, String type, String menuName) {
      super(context, type, menuName, true);
      this.context = context;
      this.initByType(context);
   }

   private TextView createValueLabel(String text) {
      TextView label = new TextView(this.context);
      label.setText(text);
      label.setTextSize(9.0F);
      LayoutParams params = new LayoutParams(this.minLabelWidth, this.ae);
      params.setMargins(this.leftMargin, 0, this.rightMargin, 0);
      label.setPadding(0, 0, 0, 0);
      label.setLayoutParams(params);
      label.setBackgroundColor(0);
      label.setSingleLine();
      label.setGravity(17);
      if (!this.w.equals("m")) {
         label.setTextColor(-268435456);
      } else {
         label.setTextColor(-251658241);
      }

      return label;
   }

   private void initByType(Context context) {
      switch (this.w) {
      case "b":
         this.z = 1342177280;
         this.minLabelWidth = 25;
         break;
      case "d":
         this.z = -657931;
         break;
      case "n":
         this.z = -3155748;
         break;
      case "s":
         this.z = -1;
         break;
      case "m":
         this.z = 805306368;
         break;
      default:
         break;
      }

      this.minLabelWidth = (int)((float)this.minLabelWidth * this.ab);
      this.labelPadding = (int)((float)this.labelPadding * this.ab);
      this.typeMargin = (int)((float)this.typeMargin * this.ab);
      this.leftMargin = this.typeMargin;
      if (this.w.equals("m") && this.formatTypeName(this.x).length() >= 0) {
         this.typeLabel = this.createTypeLabel(this.x);
         this.addView(this.typeLabel);
         this.leftMargin = this.getDropdownTypeWidth();
      }

      boolean hasValueLabel = this.w.equals("m") || this.w.equals("d") || this.w.equals("n") || this.w.equals("s");
      if (hasValueLabel) {
         this.valueLabel = this.createValueLabel("");
         this.addView(this.valueLabel);
      }

      this.a((float)(this.minLabelWidth + this.leftMargin), (float)this.ae, false);
   }

   private TextView createTypeLabel(String menuName) {
      TextView label = new TextView(this.context);
      label.setText(this.formatTypeName(menuName));
      label.setTextSize(8.0F);
      label.setTypeface((Typeface)null, 1);
      LayoutParams params = new LayoutParams(-2, this.ae);
      params.setMargins(this.typeMargin, 0, this.typeMargin, 0);
      label.setPadding(0, 0, 0, 0);
      label.setLayoutParams(params);
      label.setBackgroundColor(0);
      label.setSingleLine();
      label.setGravity(17);
      label.setTextColor(-1);
      return label;
   }

   /** menu name -> display text, e.g. "Button" -> "Button : " */
   private String formatTypeName(String menuName) {
      String displayName = et.a(menuName);
      if (displayName == null || displayName.length() == 0) {
         // et.a() returns "" for some menus (view, viewgroup, …) — fall back to the menu
         // name so the slot still tells you what kind of value it wants.
         displayName = menuName == null ? "" : menuName.trim();
         if (displayName.length() > 1) {
            displayName = Character.toUpperCase(displayName.charAt(0)) + displayName.substring(1);
         }
      }
      if (displayName.length() > 0) {
         StringBuilder builder = new StringBuilder();
         builder.append(displayName);
         builder.append(" : ");
         displayName = builder.toString();
      }

      return displayName;
   }

   private int getDropdownTypeWidth() {
      Rect bounds = new Rect();
      TextPaint paint = this.typeLabel.getPaint();
      String text = this.formatTypeName(this.x);
      paint.getTextBounds(text, 0, text.length(), bounds);
      return bounds.width() + this.typeMargin * 2;
   }

   private int getLabelWidth() {
      Rect bounds = new Rect();
      TextPaint paint = this.valueLabel.getPaint();
      paint.getTextBounds(this.valueLabel.getText().toString(), 0, this.valueLabel.getText().length(), bounds);
      return bounds.width() + this.labelPadding;
   }

   public Object getArgValue() {
      // Return the stored value (not the label text): the label shows a cleaned-up version.
      return this.argValue == null ? "" : this.argValue;
   }

   public String getMenuName() {
      return this.x;
   }

   public void setArgValue(Object value) {
      this.argValue = value;
      if (this.w.equals("d") || this.w.equals("m") || this.w.equals("s")) {
         if (this.valueLabel == null) {
            return;
         }
         String display = value == null ? "" : value.toString();
         // "@+id/button1" -> "button1": the slot must show the name the code uses.
         if (display.startsWith("@+id/")) {
            display = display.substring(5);
         } else if (display.startsWith("@id/")) {
            display = display.substring(4);
         } else if (display.startsWith("@+android:id/")) {
            display = display.substring(13);
         } else if (display.startsWith("@android:id/")) {
            display = display.substring(12);
         }
         this.valueLabel.setText(display);
         // Wrap the text instead of a measured pixel width — a measured width used to clip
         // the widget name so the parameter looked empty.
         LayoutParams params = (LayoutParams) this.valueLabel.getLayoutParams();
         params.width = -2;
         this.valueLabel.setLayoutParams(params);
         int width = Math.max(this.minLabelWidth, this.getLabelWidth());
         this.a((float)(width + this.leftMargin), (float)this.ae, true);
         // let the whole block re-measure so the slot grows with the text
         try {
            if (getParent() instanceof android.view.View) {
               ((android.view.View) getParent()).requestLayout();
            }
         } catch (Throwable ignore) {}
      }

   }
}
