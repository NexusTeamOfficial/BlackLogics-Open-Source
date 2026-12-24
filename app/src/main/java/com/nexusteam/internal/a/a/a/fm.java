package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.view.View;
import android.widget.TextView;
import android.widget.RelativeLayout.LayoutParams;
import com.nexusteam.internal.beans.BlockBean;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * fm = BLOCK VIEW (one draggable logic block, e.g. "set text", "if", "repeat").
 *
 * Blocks form a tree/list through TAGS (the block id is stored in setTag):
 *   l = id of the NEXT block (stacked below)      m = id of substack 1 (inside C block)
 *   n = id of substack 2 (else part)              ac = parent block (from fo)
 *
 * Class name and non-private member names are unchanged on purpose (other classes use them).
 */
public class fm extends fo {
   /** spec text, e.g. "set %m.view text to %s" */
   public String a;
   /** the "else" label shown inside if-else blocks */
   private TextView elseLabel = null;
   /** opcode of the block, e.g. "setText", "getVar", "definedFunc" */
   public String b;
   /** child views that are parameters: fn (fields) and fm (nested reporter blocks) */
   public ArrayList<View> c;
   /** min widths per block type (scaled by density) */
   protected int d = 30;
   protected int e = 50;
   protected int f = 90;
   protected int g = 90;
   /** gap between spec parts */
   protected int h = 4;
   /** true = block has substack 1 (C-shape, type h) */
   public boolean i = false;
   /** true = block can have a next block below (stack-like types) */
   public boolean j = false;
   /** true = block ends a stack (no block can be placed below, type f) */
   public boolean k = false;
   /** tag (id) of NEXT block, -1 = none */
   public int l = -1;
   /** tag (id) of substack 1 first block, -1 = none */
   public int m = -1;
   /** tag (id) of substack 2 first block, -1 = none */
   public int n = -1;
   /** parts (views) built from the spec: labels, fn fields, icons */
   public ArrayList<View> o = new ArrayList();
   /** kind of each part in {@link #o}: "label", "icon" or the menu name for fn */
   public ArrayList<String> p = new ArrayList();
   /** nesting depth of reporter blocks inside this block */
   public int q = 0;
   /** block category/type number (getBlockType / setBlockType) */
   protected int r = 0;
   /** the editor canvas this block lives in */
   public fq s = null;
   /** previous parameter type (kept when a nested block is replaced) */
   public String t;
   /** previous parameter menu (kept when a nested block is replaced) */
   public String u;
   public boolean isCustomBlock = false;
   public int originalId = -1;

   public fm(Context context, int id, String spec, String type, String opCode) {
      super(context, type, false);
      this.setTag(id);
      this.a = spec;
      this.b = opCode;
      this.a();
      this.isCustomBlock = (id < 0);
      this.originalId = id;
   }

   public fm(Context context, int id, String spec, String type, String menuName, String opCode) {
      super(context, type, menuName, false);
      this.setTag(id);
      this.a = spec;
      this.b = opCode;
      this.a();
      this.isCustomBlock = (id < 0);
      this.originalId = id;
   }

   private int getTextWidth(TextView textView) {
      Rect bounds = new Rect();
      TextPaint paint = textView.getPaint();
      paint.getTextBounds(textView.getText().toString(), 0, textView.getText().length(), bounds);
      return bounds.width();
   }

   private TextView createLabelView(String text) {
      TextView label = new TextView(this.v);
      String shownText = text;
      if (this.b.equals("getVar") || this.b.equals("getArg")) {
         if (this.x != null && this.x.length() > 0) {
            StringBuilder builder = new StringBuilder();
            builder.append(this.x);
            builder.append(" : ");
            builder.append(text);
            shownText = builder.toString();
         }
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

   /** split the spec into parts and create a view for each (fills o and p) */
   private void buildSpecViews(String spec, int color) {
      ArrayList tokens = kx.d(spec);
      this.o = new ArrayList();
      this.p = new ArrayList();

      for (int index = 0; index < tokens.size(); ++index) {
         View part = this.createSpecPart((String)tokens.get(index), color);
         if (part instanceof fo) {
            ((fo)part).ac = this;
         }

         this.o.add(part);
         String kind = "icon";
         if (part instanceof fn) {
            kind = (String)tokens.get(index);
         }

         if (part instanceof TextView) {
            kind = "label";
         }

         this.p.add(kind);
      }

   }

   /** one spec token -> view: %b %d %m.x %s become fn fields, anything else a label */
   private View createSpecPart(String token, int color) {
      if (token.length() >= 2 && token.charAt(0) == '%') {
         char kind = token.charAt(1);
         if (kind == 'b') {
            return new fn(this.v, "b", "");
         }

         if (kind == 'd') {
            return new fn(this.v, "d", "");
         }

         if (kind == 'm') {
            // guard: a spec token like "%m" (no menu name) used to crash here
            // a bare "%m" has no menu name: fall back to a generic view picker
            String menuName = token.length() > 3 ? token.substring(3) : "view";
            return new fn(this.v, "m", menuName);
         }

         if (kind == 's') {
            String menuName;
            if (token.length() > 3) {
               menuName = token.substring(3);
            } else {
               menuName = "";
            }

            return new fn(this.v, "s", menuName);
         }
      }

      return this.createLabelView(kx.c(token));
   }

   /** put a displaced block after "block" (or into substack 1 when this has an empty one) */
   private void attachDisplacedBlock(fm block) {
      if (this.i() && -1 == this.m) {
         this.d(block);
      } else {
         fm last = this.d();
         last.l = (Integer)block.getTag();
         block.ac = last;
      }

   }

   /** place the "else" label */
   private void layoutElseLabel() {
      if (this.elseLabel != null) {
         this.elseLabel.bringToFront();
         this.elseLabel.setX((float)this.R);
         this.elseLabel.setY((float)(this.l() - this.I));
      }

   }

   /** rebuild c = the parameter views (fn + nested fm) of o */
   private void collectParamViews() {
      this.c = new ArrayList();

      for (int index = 0; index < this.o.size(); ++index) {
         View part = (View)this.o.get(index);
         if (part instanceof fm || part instanceof fn) {
            this.c.add(part);
         }
      }

   }

   /** init: scale min widths, set flags from block type, resolve spec, set colour */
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

      if (!this.i) {
         if (!this.b.equals("definedFunc") && !this.b.equals("getVar") && !this.b.equals("getArg")) {
            if (this.a == null || this.a.trim().length() == 0) {
               String resolved = kq.a().a(this.getContext(), this.b);
               if (resolved != null && resolved.trim().length() > 0) {
                  this.a = resolved;
               }
            }
         }
      }

      this.setSpec(this.a);
      this.z = et.a(this.b, this.w);
   }

   /** make "block" the NEXT block of this one (pushing the old next block below it) */
   public void a(fm block) {
      View oldNext = this.s.findViewWithTag(this.l);
      if (oldNext != null) {
         ((fm)oldNext).ac = null;
      }

      block.ac = this;
      this.l = (Integer)block.getTag();
      if (oldNext != null) {
         block.attachDisplacedBlock((fm)oldNext);
      }

   }

   /** replace parameter part "oldPart" with block "newBlock" (drop a reporter into a slot) */
   public void a(fo oldPart, fm newBlock) {
      int index = this.o.indexOf(oldPart);
      if (index >= 0) {
         boolean oldIsBlock = oldPart instanceof fm;
         if (oldIsBlock) {
            fm oldBlock = (fm)oldPart;
            newBlock.t = oldBlock.t;
            newBlock.u = oldBlock.u;
         } else if (oldPart instanceof fn) {
            newBlock.t = oldPart.w;
            newBlock.u = oldPart.x;
         }

         if (!oldIsBlock) {
            this.removeView(oldPart);
         }

         this.o.set(index, newBlock);
         newBlock.ac = this;
         this.collectParamViews();
         this.e();
         if (oldPart != newBlock && oldIsBlock) {
            oldPart.ac = null;
            oldPart.setX(this.getX() + (float)this.getWidthSum() + 10.0F);
            oldPart.setY(this.getY() + 5.0F);
            ((fm)oldPart).b();
         }

      }
   }

   /** layout: position every part, the substacks and the next block */
   public void b() {
      this.bringToFront();
      int cursorX = this.R;

      for (int index = 0; index < this.o.size(); ++index) {
         View part = (View)this.o.get(index);
         part.bringToFront();
         boolean partIsBlock = part instanceof fm;
         if (partIsBlock) {
            part.setX(this.getX() + (float)cursorX);
         } else {
            part.setX((float)cursorX);
         }

         int partWidth;
         if (((String)this.p.get(index)).equals("label")) {
            partWidth = this.getTextWidth((TextView)part);
         } else {
            partWidth = 0;
         }

         if (part instanceof fn) {
            partWidth = ((fn)part).getW();
         }

         if (partIsBlock) {
            partWidth = ((fm)part).getWidthSum();
         }

         cursorX += partWidth + this.h;
         if (partIsBlock) {
            fm nested = (fm)part;
            part.setY(this.getY() + (float)this.P + (float)((this.q - nested.q - 1) * this.T));
            nested.b();
         } else {
            part.setY((float)(this.P + this.q * this.T));
         }
      }

      int width = cursorX;
      if (this.w.equals("b") || this.w.equals("d") || this.w.equals("s") || this.w.equals("a")) {
         width = Math.max(width, this.d);
      }

      if (this.w.equals(" ") || this.w.equals("") || this.w.equals("f")) {
         width = Math.max(width, this.e);
      }

      if (this.w.equals("c") || this.w.equals("e")) {
         width = Math.max(width, this.g);
      }

      if (this.w.equals("h")) {
         width = Math.max(width, this.f);
      }

      this.a((float)(width + this.S), (float)(this.P + this.ae + this.q * this.T * 2 + this.Q), true);
      if (this.i()) {
         int substack1Height = this.D;
         if (this.m > -1) {
            fm first = (fm)this.s.findViewWithTag(this.m);
            first.setX(this.getX() + (float)this.E);
            first.setY(this.getY() + (float)this.k());
            first.bringToFront();
            first.b();
            substack1Height = first.getHeightSum();
         }

         this.setSubstack1Height(substack1Height);
         int substack2Height = this.D;
         if (this.n > -1) {
            fm first = (fm)this.s.findViewWithTag(this.n);
            first.setX(this.getX() + (float)this.E);
            first.setY(this.getY() + (float)this.l());
            first.bringToFront();
            first.b();
            substack2Height = first.getHeightSum();
            if (first.d().k) {
               substack2Height += this.C;
            }
         }

         this.setSubstack2Height(substack2Height);
         this.layoutElseLabel();
      }

      if (this.l > -1) {
         fm next = (fm)this.s.findViewWithTag(this.l);
         next.setX(this.getX());
         next.setY(this.getY() + (float)this.m());
         next.bringToFront();
         next.b();
      }

   }

   /** put "block" directly ABOVE this block (this becomes its next block) */
   public void b(fm block) {
      block.setX(this.getX());
      block.setY(this.getY() - (float)block.getHeightSum() + (float)this.C);
      block.d().a(this);
   }

   /** root block of the stack/tree this block belongs to */
   public fm c() {
      fm root = this;
      while (root.ac != null) {
         root = root.ac;
      }

      return root;
   }

   /** put this block INSIDE "container" as the first block of its substack 1 */
   public void c(fm container) {
      container.setX(this.getX() - (float)this.E);
      container.setY(this.getY() - (float)this.k());
      this.ac = container;
      container.m = (Integer)this.getTag();
   }

   /** last block of the "next" chain starting at this block */
   public fm d() {
      fm last = this;
      while (last.l != -1) {
         last = (fm)this.s.findViewWithTag(last.l);
      }

      return last;
   }

   /** make "block" the first block of substack 1 (old content goes below it) */
   public void d(fm block) {
      View oldFirst = this.s.findViewWithTag(this.m);
      if (oldFirst != null) {
         ((fm)oldFirst).ac = null;
      }

      block.ac = this;
      this.m = (Integer)block.getTag();
      if (oldFirst != null) {
         block.attachDisplacedBlock((fm)oldFirst);
      }

   }

   /** recompute reporter nesting depth up the parent chain and relayout widths */
   public void e() {
      for (fm current = this; current != null; current = current.ac) {
         int depth = 0;
         Iterator iterator = current.c.iterator();

         while (iterator.hasNext()) {
            View part = (View)iterator.next();
            if (part instanceof fm) {
               fm nested = (fm)part;
               depth = Math.max(depth, nested.q + 1);
            }
         }

         current.q = depth;
         current.f();
         if (!current.j) {
            break;
         }
      }

   }

   /** make "block" the first block of substack 2 (else part) */
   public void e(fm block) {
      View oldFirst = this.s.findViewWithTag(this.n);
      if (oldFirst != null) {
         ((fm)oldFirst).ac = null;
      }

      block.ac = this;
      this.n = (Integer)block.getTag();
      if (oldFirst != null) {
         block.attachDisplacedBlock((fm)oldFirst);
      }

   }

   /** measure only (no child positioning): compute width and height of this block */
   public void f() {
      int cursorX = this.R;

      for (int index = 0; index < this.o.size(); ++index) {
         View part = (View)this.o.get(index);
         int partWidth;
         if (((String)this.p.get(index)).equals("label")) {
            partWidth = this.getTextWidth((TextView)part);
         } else {
            partWidth = 0;
         }

         if (part instanceof fn) {
            partWidth = ((fn)part).getW();
         }

         if (part instanceof fm) {
            partWidth = ((fm)part).getWidthSum();
         }

         cursorX += partWidth + this.h;
      }

      int width = cursorX;
      if (this.w.equals("b") || this.w.equals("d") || this.w.equals("s") || this.w.equals("a")) {
         width = Math.max(width, this.d);
      }

      if (this.w.equals(" ") || this.w.equals("") || this.w.equals("o")) {
         width = Math.max(width, this.e);
      }

      if (this.w.equals("c") || this.w.equals("e")) {
         width = Math.max(width, this.g);
      }

      if (this.w.equals("h")) {
         width = Math.max(width, this.f);
      }

      if (this.elseLabel != null) {
         width = Math.max(width, this.R + this.elseLabel.getWidth() + 2);
      }

      this.a((float)(width + this.S), (float)(this.P + this.ae + this.q * this.T * 2 + this.Q), false);
   }

   /** detach "block" from this block (removes links; restores the empty slot for reporters) */
   public void f(fm block) {
      if (this.l == (Integer)block.getTag()) {
         this.l = -1;
      }

      if (this.m == (Integer)block.getTag()) {
         this.m = -1;
      }

      if (this.n == (Integer)block.getTag()) {
         this.n = -1;
      }

      if (block.j) {
         int index = this.o.indexOf(block);
         if (index < 0) {
            return;
         }

         block.t = "";
         block.u = "";
         View emptySlot = this.createSpecPart((String)this.p.get(index), this.z);
         if (emptySlot instanceof fo) {
            ((fo)emptySlot).ac = this;
         }

         this.o.set(index, emptySlot);
         this.addView(emptySlot);
         this.collectParamViews();
         this.e();
      }

      this.c().b();
   }

   /** re-measure this block and every parent up to the root */
   public void g() {
      fm current = this;

      while (true) {
         current.f();
         if (current.ac == null) {
            return;
         }

         current = current.ac;
      }
   }

   /** this block + all nested reporters + substacks + next blocks (flat list) */
   public ArrayList<fm> getAllChildren() {
      ArrayList<fm> result = new ArrayList();
      fm current = this;

      while (true) {
         result.add(current);
         Iterator iterator = current.o.iterator();

         while (iterator.hasNext()) {
            View part = (View)iterator.next();
            if (part instanceof fm) {
               result.addAll(((fm)part).getAllChildren());
            }
         }

         fm substack;
         if (current.i() && current.m != -1) {
            substack = (fm)this.s.findViewWithTag(current.m);
            result.addAll(substack.getAllChildren());
         }

         if (current.j() && current.n != -1) {
            substack = (fm)this.s.findViewWithTag(current.n);
            result.addAll(substack.getAllChildren());
         }

         if (current.l == -1) {
            return result;
         }

         current = (fm)this.s.findViewWithTag(current.l);
      }
   }

   public BlockBean getBean() {
      Object tagObj = this.getTag();
      String idStr;
      int idInt = -1;

      if (tagObj instanceof Integer) {
         idInt = (Integer) tagObj;
         idStr = String.valueOf(idInt);
      } else {
         idStr = tagObj.toString();
         try {
            idInt = Integer.parseInt(idStr);
         } catch (NumberFormatException e) {
            idInt = -1;
         }
      }

      BlockBean bean = new BlockBean(idStr, this.a, this.w, this.x, this.b);

      bean.color = this.z;

      bean.isCustomBlock = this.isCustomBlock;
      bean.originalId = this.originalId;

      Iterator iterator = this.c.iterator();
      while (iterator.hasNext()) {
         View part = (View)iterator.next();
         if (part instanceof fn) {
            bean.parameters.add(((fn)part).getArgValue().toString());
         } else if (part instanceof fm) {
            ArrayList parameters = bean.parameters;
            StringBuilder reference = new StringBuilder();
            reference.append("@");
            reference.append(part.getTag().toString());
            parameters.add(reference.toString());
         }
      }

      bean.subStack1 = this.m;
      bean.subStack2 = this.n;
      bean.nextBlock = this.l;

      return bean;
   }

   public int getBlockType() {
      return this.r;
   }

   /** how many parents are above this block */
   public int getDepth() {
      int depth = 0;
      for (fm current = this; current.ac != null; current = current.ac) {
         ++depth;
      }

      return depth;
   }

   /** total height of this block + every block stacked below it */
   public int getHeightSum() {
      int sum = 0;
      fm current = this;

      while (true) {
         int base = sum;
         if (sum > 0) {
            base = sum - this.C;
         }

         sum = base + current.getTotalHeight();
         if (current.l == -1) {
            return sum;
         }

         current = (fm)this.s.findViewWithTag(current.l);
      }
   }

   /** widest of this block, its substacks and every block stacked below it */
   public int getWidthSum() {
      int widest = 0;
      fm current = this;

      while (true) {
         widest = Math.max(widest, current.getW());
         if (current.i() && current.m != -1) {
            widest = Math.max(widest, this.E + ((fm)this.s.findViewWithTag(current.m)).getWidthSum());
         }

         if (current.j() && current.n != -1) {
            widest = Math.max(widest, this.E + ((fm)this.s.findViewWithTag(current.n)).getWidthSum());
         }

         if (current.l == -1) {
            return widest;
         }

         current = (fm)this.s.findViewWithTag(current.l);
      }
   }

   public void setBlockType(int type) {
      this.r = type;
   }

   /** set a new spec, rebuild all part views and relayout */
   public void setSpec(String spec) {
      this.a = spec;
      this.removeAllViews();
      this.buildSpecViews(this.a, this.z);
      Iterator iterator = this.o.iterator();

      while (iterator.hasNext()) {
         View part = (View)iterator.next();
         this.addView(part);
      }

      this.collectParamViews();
      if (this.w.equals("e")) {
         this.elseLabel = this.createLabelView(kq.a().a(this.getContext(), "else"));
         this.addView(this.elseLabel);
      }

      this.b();
   }
}
