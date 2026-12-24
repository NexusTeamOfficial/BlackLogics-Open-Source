package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.widget.TextView;
import android.widget.RelativeLayout.LayoutParams;
import com.nexusteam.internal.beans.BlockBean;
import java.util.ArrayList;

/**
 * fp = COLLAPSED BLOCK PLACEHOLDER (a block that only shows a single text label
 * and carries a list of BlockBeans, e.g. a custom / more-block preview).
 *
 * Class name and non-private member names are unchanged on purpose (used by other classes).
 */
public class fp extends fm {
   // NOTE: no field initializers here on purpose. fm's constructor calls a() (overridden below)
   // which assigns labelView BEFORE this class' field initializers would run.
   private ArrayList<BlockBean> blocks;
   private TextView labelView;

   public fp(Context context, String type, String menuName, String opCode, String spec, ArrayList<BlockBean> blocks) {
      super(context, -1, spec, type, menuName, opCode);
      this.blocks = blocks;
      this.r = 2;
   }

   private TextView createLabel(String text) {
      TextView label = new TextView(this.v);
      String shownText = text;
      if (this.x != null && this.x.length() > 0) {
         StringBuilder builder = new StringBuilder();
         builder.append(this.x);
         builder.append(" : ");
         builder.append(text);
         shownText = builder.toString();
      }

      label.setText(shownText);
      label.setTextSize(10.0F);
      label.setPadding(0, 0, 0, 0);
      label.setGravity(16);
      label.setTextColor(-1);
      label.setTypeface((Typeface)null, 1);
      LayoutParams params = new LayoutParams(-2, this.ae);
      params.setMargins(0, 0, 0, 0);
      label.setLayoutParams(params);
      return label;
   }

   /** returns {textWidth, textHeight} */
   private int[] measureLabel(TextView label) {
      Rect bounds = new Rect();
      TextPaint paint = label.getPaint();
      paint.getTextBounds(label.getText().toString(), 0, label.getText().length(), bounds);
      return new int[]{bounds.width(), bounds.height()};
   }

   protected void a() {
      this.setDrawingCacheEnabled(false);
      this.d = (int)((float)this.d * this.ab);
      this.e = (int)((float)this.e * this.ab);
      this.f = (int)((float)this.f * this.ab);
      this.g = (int)((float)this.g * this.ab);
      this.h = (int)((float)this.h * this.ab);
      switch (this.w) {
      case "a":
      case "b":
      case "d":
      case "l":
      case "p":
      case "s":
      case "v":
         this.j = true;
         break;
      case "f":
         this.k = true;
         break;
      case "h":
         this.i = true;
         break;
      default:
         break;
      }

      this.labelView = this.createLabel(this.a);
      this.addView(this.labelView);
      this.z = this.getResources().getColor(com.nexusteam.blacklogics.R.color.scolor_red_02);
      this.b();
   }

   public void b() {
      this.labelView.setX((float)this.R);
      this.labelView.setY((float)this.P);
      int[] textSize = this.measureLabel(this.labelView);
      int textWidth = textSize[0];
      int textHeight = textSize[1];
      int width = this.R + textWidth + this.S;
      if (this.x != null && this.x.length() > 0) {
         width = (int)((float)width + this.ab * 8.0F);
      }

      if (this.w.equals("b") || this.w.equals("d") || this.w.equals("s") || this.w.equals("a")) {
         width = Math.max(width, this.d);
      }

      if (this.w.equals(" ") || this.w.equals("") || this.w.equals("o")) {
         width = Math.max(width, this.e);
      }

      if (this.w.equals("c") || this.w.equals("e")) {
         width = Math.max(width, this.g);
      }

      int height = Math.max(this.P + this.ae + this.Q, this.P + textHeight + this.Q);
      this.a((float)width, (float)height, true);
   }

   public ArrayList<BlockBean> getData() {
      return this.blocks;
   }
}
