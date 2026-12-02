package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Paint.Style;
import android.view.View.MeasureSpec;
import android.widget.RelativeLayout;

/**
 * fo = BASE BLOCK VIEW.
 * Draws the puzzle-block shape (rect / boolean / number / stack / hat / if / if-else / arrow)
 * and holds all size constants. fm (block), fn (argument field) and fp extend it.
 *
 * NOTE: class name and every non-private member name are kept as-is (other classes use them).
 * The meaning of each obfuscated name is documented on the member. Private members and
 * local variables are fully renamed.
 *
 * Shape ids stored in {@link #y}:
 *   1 = rect (string/variable arg)      2 = boolean (hexagon)   3 = number (rounded)
 *   4 = stack block                     5 = stack block w/o bottom notch (f)
 *   7 = hat/header block (h)            9 = dropdown arrow (m)
 *   10 = C-block (v / c)                11 = C-block (p)        12 = if-else block (e)
 */
public class fo extends RelativeLayout {
   /** fill paint of the shape */
   public Paint A;
   /** true = flat style (no shadow / reflection lines) */
   public boolean B;
   /** notch depth */
   public int C;
   /** minimum substack height */
   public int D;
   /** substack indent (x offset of inner blocks) */
   public int E;
   /** corner cut size */
   public int F;
   /** inner corner cut size */
   public int G;
   /** height of the bottom arm (last arm of C blocks) */
   public int H;
   /** height of the middle arm (else arm) */
   public int I;
   /** notch x positions (start of slope / flat start / flat end / end of slope) */
   public int J;
   public int K;
   public int L;
   public int M;
   /** hat curve height */
   protected int N;
   /** hat curve width */
   protected int O;
   /** top padding */
   protected int P;
   /** bottom padding */
   protected int Q;
   /** left padding */
   protected int R;
   /** right padding */
   protected int S;
   /** row spacing */
   protected int T;
   /** shape width (px) */
   protected int U;
   /** shape (first row) height (px) */
   protected int V;
   /** height of substack 1 */
   protected int W;
   /** height of substack 2 */
   protected int aa;
   /** density scale (dp -> px) */
   protected float ab;
   /** parent block (the block this one is plugged into / stacked under) */
   public fm ac;
   /** minimum width */
   public int ad;
   /** content height */
   public int ae;
   /** extra width used by dropdown arrow shape */
   public int af;
   /** dropdown arrow size */
   public int ag;
   /** dropdown arrow margin */
   public int ah;
   /** paint used for dropdown arrow */
   public Paint ai;
   /** paint used for dark edge lines (shadow) */
   public Paint aj;
   /** paint used for light edge lines (reflection) */
   public Paint ak;
   private boolean drawShadows;
   private boolean drawReflections;
   private int shadowStrokeWidth;
   private int reflectionStrokeWidth;
   private int defaultColor;
   private hc classInfo;
   /** context */
   protected Context v;
   /** block TYPE string: " ", b, d, n, s, c, e, f, h, m, p, v, l, a ... */
   public String w;
   /** menu / parameter name (text before the first '.') */
   public String x;
   /** shape id (see class doc) */
   public int y;
   /** current fill colour */
   public int z;

   public fo(Context context, String type, String menuName, boolean flat) {
      super(context);
      this.C = 3;
      this.D = 12;
      this.E = 15;
      this.F = 3;
      this.G = 2;
      this.H = 15;
      this.I = 15;
      this.J = 15;
      this.K = this.J + this.C;
      this.L = this.K + 10;
      this.M = this.L + this.C;
      this.N = 6;
      this.O = 60;
      this.P = 2;
      this.Q = 2;
      this.R = 3;
      this.S = 0;
      this.T = 2;
      this.W = this.D;
      this.aa = this.D;
      this.ac = null;
      this.ad = 100;
      this.ae = 14;
      this.af = 15;
      this.ag = 6;
      this.ah = 4;
      this.drawShadows = false;
      this.drawReflections = false;
      this.shadowStrokeWidth = 1;
      this.reflectionStrokeWidth = 1;
      this.defaultColor = 805306368;
      this.classInfo = null;
      this.v = context;
      this.w = type;
      if (menuName != null && menuName.indexOf(".") > 0) {
         this.x = menuName.substring(0, menuName.indexOf("."));
      } else {
         this.x = menuName;
      }

      this.h();

      switch (this.w) {
      case " ":
         this.P = 4;
         this.y = 4;
         break;
      case "b":
         this.R = 8;
         this.S = 5;
         this.y = 2;
         break;
      case "d":
         this.y = 3;
         this.R = 4;
         break;
      case "n":
         this.y = 3;
         break;
      case "c":
         this.P = 4;
         this.y = 10;
         break;
      case "e":
         this.P = 4;
         this.y = 12;
         break;
      case "f":
         this.P = 4;
         this.y = 5;
         break;
      case "h":
         this.P = 8;
         this.y = 7;
         break;
      case "m":
         this.y = 9;
         break;
      case "s":
      case "v":
      case "p":
      case "l":
      case "a":
         this.y = 1;
         break;
      default:
         break;
      }

      this.z = this.defaultColor;
      this.B = flat;
      this.setWillNotDraw(false);
      this.initMetrics(context);
   }

   public fo(Context context, String type, boolean flat) {
      this(context, type, "", flat);
   }

   /** scale every dp constant by screen density and create the paints */
   private void initMetrics(Context context) {
      this.ab = kp.a(context, 1.0F);
      this.C = (int)((float)this.C * this.ab);
      this.D = (int)((float)this.D * this.ab);
      this.E = (int)((float)this.E * this.ab);
      this.H = (int)((float)this.H * this.ab);
      this.I = (int)((float)this.I * this.ab);
      this.F = (int)((float)this.F * this.ab);
      this.G = (int)((float)this.G * this.ab);
      this.J = (int)((float)this.J * this.ab);
      this.K = (int)((float)this.K * this.ab);
      this.L = (int)((float)this.L * this.ab);
      this.M = (int)((float)this.M * this.ab);
      this.N = (int)((float)this.N * this.ab);
      this.O = (int)((float)this.O * this.ab);
      this.W = (int)((float)this.W * this.ab);
      this.aa = (int)((float)this.aa * this.ab);
      this.R = (int)((float)this.R * this.ab);
      this.P = (int)((float)this.P * this.ab);
      this.S = (int)((float)this.S * this.ab);
      this.Q = (int)((float)this.Q * this.ab);
      this.T = (int)((float)this.T * this.ab);
      this.ad = (int)((float)this.ad * this.ab);
      this.ae = (int)((float)this.ae * this.ab);
      this.ag = (int)((float)this.ag * this.ab);
      this.ah = (int)((float)this.ah * this.ab);
      this.af = (int)((float)this.af * this.ab);
      this.shadowStrokeWidth = (int)((float)this.shadowStrokeWidth * this.ab);
      this.reflectionStrokeWidth = (int)((float)this.reflectionStrokeWidth * this.ab);
      if (this.shadowStrokeWidth < 2) {
         this.shadowStrokeWidth = 2;
      }

      if (this.reflectionStrokeWidth < 2) {
         this.reflectionStrokeWidth = 2;
      }

      this.A = new Paint();
      if (!this.B) {
         this.drawShadows = true;
         this.drawReflections = true;
      }

      this.ai = new Paint();
      this.ai.setColor(-536870912);
      this.ai.setStrokeWidth((float)this.shadowStrokeWidth);
      this.aj = new Paint();
      this.aj.setColor(-1610612736);
      this.aj.setStyle(Style.STROKE);
      this.aj.setStrokeWidth((float)this.shadowStrokeWidth);
      this.ak = new Paint();
      this.ak.setColor(-1593835521);
      this.ak.setStyle(Style.STROKE);
      this.ak.setStrokeWidth((float)this.reflectionStrokeWidth);
      this.setLayerType(1, (Paint)null);
      this.a((float)this.ad, (float)(this.ae + this.P + this.Q), false);
   }

   // ============================== shape drawing ==============================

   /** shape 1: plain rectangle */
   private void drawRectShape(Canvas canvas) {
      canvas.drawRect(new Rect(0, 0, this.U, this.V), this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getRectShadows(), this.aj);
      }

      if (this.drawReflections) {
         canvas.drawLines(this.getRectReflections(), this.ak);
      }

   }

   /** top edge of a stack-like block (with the top notch) */
   private void buildTopEdge(Path path) {
      path.moveTo(0.0F, (float)this.F);
      path.lineTo((float)this.F, 0.0F);
      path.lineTo((float)this.J, 0.0F);
      path.lineTo((float)this.K, (float)this.C);
      path.lineTo((float)this.L, (float)this.C);
      path.lineTo((float)this.M, 0.0F);
      path.lineTo((float)(this.U - this.F), 0.0F);
      path.lineTo((float)this.U, (float)this.F);
   }

   /** inner (substack) top edge of a C block arm at height y */
   private void buildSubstackEdge(Path path, int y) {
      path.lineTo((float)this.E, (float)(y - this.G));
      float x = (float)(this.E + this.G);
      float yf = (float)y;
      path.lineTo(x, yf);
      path.lineTo((float)(this.U - this.F), yf);
      path.lineTo((float)this.U, (float)(y + this.F));
   }

   /** bottom edge at height y; withNotch adds the bottom notch, offset shifts it (substack indent) */
   private void buildBottomEdge(Path path, int y, boolean withNotch, int offset) {
      path.lineTo((float)this.U, (float)(y - this.F));
      float rightX = (float)(this.U - this.F);
      float yf = (float)y;
      path.lineTo(rightX, yf);
      if (withNotch) {
         path.lineTo((float)(this.M + offset), yf);
         path.lineTo((float)(this.L + offset), (float)(this.C + y));
         path.lineTo((float)(this.K + offset), (float)(this.C + y));
         path.lineTo((float)(this.J + offset), yf);
      }

      if (offset > 0) {
         path.lineTo((float)(this.G + offset), yf);
         path.lineTo((float)offset, (float)(y + this.G));
      } else {
         path.lineTo((float)(offset + this.F), yf);
         path.lineTo(0.0F, (float)(y - this.F));
      }

   }

   /** light lines along the top of a stack-like block */
   private float[] getStackReflections(int height) {
      float half = (float)(this.shadowStrokeWidth / 2);
      return new float[]{
         half, (float)(height - this.F),
         half, (float)this.F,
         half, (float)this.F,
         (float)this.F, half,
         (float)this.F, half,
         (float)this.J, half,
         (float)this.K, (float)(this.C + this.shadowStrokeWidth / 2),
         (float)this.L, (float)(this.C + this.shadowStrokeWidth / 2),
         (float)this.L, (float)(this.C + this.shadowStrokeWidth / 2),
         (float)this.M, half,
         (float)this.M, half,
         (float)(this.U - this.F), half
      };
   }

   /** dark lines for the inner corner of a C arm */
   private float[] getSubstackShadows(int y, int endY) {
      return new float[]{
         (float)(this.E + this.G), (float)(y - this.shadowStrokeWidth / 2),
         (float)(this.E - this.shadowStrokeWidth / 2), (float)(this.G + y),
         (float)(this.E - this.shadowStrokeWidth / 2), (float)(y + this.G),
         (float)(this.E - this.shadowStrokeWidth / 2), (float)(endY - this.G)
      };
   }

   /** dark lines along the bottom edge (optionally with notch) */
   private float[] getBottomShadows(int y, boolean withNotch, int offset) {
      int half = this.shadowStrokeWidth / 2;
      float[] lines;
      if (withNotch) {
         lines = new float[24];
      } else {
         lines = new float[8];
      }

      lines[0] = (float)this.U;
      lines[1] = (float)(y - this.F - half);
      lines[2] = (float)(this.U - this.F);
      lines[3] = (float)(y - half);
      if (withNotch) {
         lines[4] = (float)(this.U - this.F);
         lines[5] = (float)(y - half);
         lines[6] = (float)(this.M + offset);
         lines[7] = (float)(y - half);
         lines[8] = (float)(this.M + offset);
         lines[9] = (float)(y - half);
         lines[10] = (float)(this.L + offset);
         lines[11] = (float)(this.C + y - half);
         lines[12] = (float)(this.L + offset);
         lines[13] = (float)(this.C + y - half);
         lines[14] = (float)(this.K + offset);
         lines[15] = (float)(this.C + y - half);
         lines[16] = (float)(this.K + offset);
         lines[17] = (float)(this.C + y - half);
         lines[18] = (float)(this.J + offset);
         lines[19] = (float)(y - half);
         if (offset > 0) {
            lines[20] = (float)(this.J + offset);
            lines[21] = (float)(y - half);
            lines[22] = (float)(offset + this.G);
            lines[23] = (float)(y - half);
         } else {
            lines[20] = (float)(this.J + offset);
            lines[21] = (float)(y - half);
            lines[22] = (float)(offset + this.F);
            lines[23] = (float)(y - half);
         }
      } else if (offset > 0) {
         lines[4] = (float)(this.U - this.F);
         lines[5] = (float)(y - half);
         lines[6] = (float)(offset + this.G);
         lines[7] = (float)(y - half);
      } else {
         lines[4] = (float)(this.U - this.F);
         lines[5] = (float)(y - half);
         lines[6] = (float)(offset + this.F);
         lines[7] = (float)(y - half);
      }

      return lines;
   }

   /** shape 9: dropdown arrow block */
   private void drawArrowShape(Canvas canvas) {
      canvas.drawRect(new Rect(0, 0, this.U, this.V), this.A);
      Path arrow = new Path();
      arrow.moveTo((float)(this.U - this.ah), (float)this.ah);
      arrow.lineTo((float)(this.U - this.ah - this.ag / 2), (float)(this.ah + this.ag));
      arrow.lineTo((float)(this.U - this.ah - this.ag), (float)this.ah);
      canvas.drawPath(arrow, this.ai);
   }

   /** dark line on the right edge between two y positions */
   private float[] getRightEdgeShadows(int startY, int endY) {
      return new float[]{
         (float)(this.U - this.shadowStrokeWidth / 2), (float)(startY + this.F),
         (float)(this.U - this.shadowStrokeWidth / 2), (float)(endY - this.F)
      };
   }

   /** light line along the inside of a C arm */
   private float[] getSubstackReflections(int y, int armHeight) {
      return new float[]{
         (float)(armHeight + this.G), (float)(this.shadowStrokeWidth / 2 + y),
         (float)(this.U - this.F), (float)(y + this.shadowStrokeWidth / 2)
      };
   }

   /** shape 2: boolean hexagon */
   private void drawBooleanShape(Canvas canvas) {
      Path path = new Path();
      int halfHeight = this.V / 2;
      float mid = (float)halfHeight;
      path.moveTo(mid, (float)this.V);
      path.lineTo(0.0F, mid);
      path.lineTo(mid, 0.0F);
      path.lineTo((float)(this.U - halfHeight), 0.0F);
      path.lineTo((float)this.U, mid);
      path.lineTo((float)(this.U - halfHeight), (float)this.V);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getBooleanShadows(), this.aj);
      }

      if (this.drawReflections) {
         canvas.drawLines(this.getBooleanReflections(), this.ak);
      }

   }

   /** shape 3: rounded number block */
   private void drawNumberShape(Canvas canvas) {
      Path path = new Path();
      int halfHeight = this.V / 2;
      path.moveTo((float)halfHeight, (float)this.V);
      path.arcTo(new RectF(0.0F, 0.0F, (float)this.V, (float)this.V), 90.0F, 180.0F);
      path.lineTo((float)(this.U - halfHeight), 0.0F);
      path.arcTo(new RectF((float)(this.U - this.V), 0.0F, (float)this.U, (float)this.V), 270.0F, 180.0F);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawArc(new RectF((float)(this.U - this.V), 0.0F, (float)(this.U - this.shadowStrokeWidth / 2), (float)(this.V - this.shadowStrokeWidth / 2)), 330.0F, 120.0F, false, this.aj);
         canvas.drawLines(this.getNumberBottomShadows(), this.aj);
         canvas.drawArc(new RectF((float)(this.shadowStrokeWidth / 2 + 0), 0.0F, (float)this.V, (float)(this.V - this.shadowStrokeWidth / 2)), 90.0F, 30.0F, false, this.aj);
      }

      if (this.drawReflections) {
         canvas.drawArc(new RectF((float)(this.shadowStrokeWidth / 2 + 0), (float)(this.shadowStrokeWidth / 2 + 0), (float)this.V, (float)this.V), 150.0F, 120.0F, false, this.ak);
         canvas.drawLines(this.getNumberTopReflections(), this.ak);
         canvas.drawArc(new RectF((float)(this.U - this.V), (float)(this.shadowStrokeWidth / 2 + 0), (float)(this.U - this.shadowStrokeWidth / 2), (float)this.V), 270.0F, 30.0F, false, this.ak);
      }

   }

   /** shapes 4 / 5: stack block (5 = without bottom notch) */
   private void drawStackShape(Canvas canvas) {
      Path path = new Path();
      this.buildTopEdge(path);
      boolean hasBottomNotch = this.y != 5;
      this.buildBottomEdge(path, this.V, hasBottomNotch, 0);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getRightEdgeShadows(0, this.V), this.aj);
         canvas.drawLines(this.getBottomShadows(this.V, hasBottomNotch, 0), this.aj);
      }

      if (this.drawReflections) {
         canvas.drawLines(this.getStackReflections(this.V), this.ak);
      }

   }

   /** shape 7: hat / header block */
   private void drawHatShape(Canvas canvas) {
      Path path = new Path();
      path.moveTo(0.0F, (float)this.N);
      path.arcTo(new RectF(0.0F, 0.0F, (float)this.O, (float)(this.N * 2)), 180.0F, 180.0F);
      path.lineTo((float)(this.U - this.F), (float)this.N);
      path.lineTo((float)this.U, (float)(this.N + this.F));
      this.buildBottomEdge(path, this.V, true, 0);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getRightEdgeShadows(this.N, this.V), this.aj);
         canvas.drawLines(this.getBottomShadows(this.V, true, 0), this.aj);
      }

   }

   /** shapes 10 / 11: C block (one substack) */
   private void drawCShape(Canvas canvas) {
      Path path = new Path();
      int armY = this.V + this.W - this.C;
      this.buildTopEdge(path);
      this.buildBottomEdge(path, this.V, true, this.E);
      this.buildSubstackEdge(path, armY);
      boolean bottomNotch = this.y == 10;
      this.buildBottomEdge(path, this.H + armY, bottomNotch, 0);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getRightEdgeShadows(0, this.V), this.aj);
         canvas.drawLines(this.getBottomShadows(this.V, true, this.E), this.aj);
         canvas.drawLines(this.getSubstackShadows(this.V, armY), this.aj);
         canvas.drawLines(this.getRightEdgeShadows(armY, this.H + armY), this.aj);
         canvas.drawLines(this.getBottomShadows(this.H + armY, bottomNotch, 0), this.aj);
      }

      if (this.drawReflections) {
         canvas.drawLines(this.getStackReflections(this.H + armY), this.ak);
         canvas.drawLines(this.getSubstackReflections(armY, this.E), this.ak);
      }

   }

   private float[] getBooleanReflections() {
      int halfHeight = this.V / 2;
      float half = (float)(this.shadowStrokeWidth / 2 + 0);
      float mid = (float)halfHeight;
      return new float[]{half, mid, mid, half, mid, half, (float)(this.U - halfHeight), half};
   }

   private float[] getBooleanShadows() {
      int halfHeight = this.V / 2;
      float mid = (float)halfHeight;
      float bottom = (float)(this.V - this.shadowStrokeWidth / 2);
      return new float[]{
         (float)(this.U - this.shadowStrokeWidth / 2), mid,
         (float)(this.U - halfHeight), bottom,
         (float)(this.U - halfHeight), bottom,
         mid, bottom
      };
   }

   private float[] getNumberBottomShadows() {
      int halfHeight = this.V / 2;
      float bottom = (float)(this.V - this.shadowStrokeWidth / 2);
      return new float[]{(float)(this.U - halfHeight), bottom, (float)halfHeight, bottom};
   }

   private float[] getNumberTopReflections() {
      int halfHeight = this.V / 2;
      float half = (float)(this.shadowStrokeWidth / 2 + 0);
      return new float[]{(float)halfHeight, half, (float)(this.U - halfHeight), half};
   }

   private float[] getRectReflections() {
      float half = (float)(this.shadowStrokeWidth / 2 + 0);
      return new float[]{0.0F, half, (float)(this.U - this.shadowStrokeWidth / 2), half, half, 0.0F, half, (float)(this.V - this.shadowStrokeWidth / 2)};
   }

   private float[] getRectShadows() {
      float right = (float)(this.U - this.shadowStrokeWidth / 2);
      float bottom = (float)(this.V - this.shadowStrokeWidth / 2);
      return new float[]{right, 0.0F, right, bottom, right, bottom, 0.0F, bottom};
   }

   /** shape 12: if-else block (two substacks) */
   private void drawIfElseShape(Canvas canvas) {
      Path path = new Path();
      int arm1Y = this.V + this.W - this.C;
      int arm2Y = this.I + arm1Y + this.aa - this.C;
      this.buildTopEdge(path);
      this.buildBottomEdge(path, this.V, true, this.E);
      this.buildSubstackEdge(path, arm1Y);
      this.buildBottomEdge(path, this.I + arm1Y, true, this.E);
      this.buildSubstackEdge(path, arm2Y);
      this.buildBottomEdge(path, this.H + arm2Y, true, 0);
      canvas.drawPath(path, this.A);
      if (this.drawShadows) {
         canvas.drawLines(this.getRightEdgeShadows(0, this.V), this.aj);
         canvas.drawLines(this.getBottomShadows(this.V, true, this.E), this.aj);
         canvas.drawLines(this.getSubstackShadows(this.V, arm1Y), this.aj);
         canvas.drawLines(this.getRightEdgeShadows(arm1Y, this.I + arm1Y), this.aj);
         canvas.drawLines(this.getBottomShadows(this.I + arm1Y, true, this.E), this.aj);
         canvas.drawLines(this.getSubstackShadows(this.I + arm1Y, arm2Y), this.aj);
         canvas.drawLines(this.getRightEdgeShadows(arm2Y, this.H + arm2Y), this.aj);
         canvas.drawLines(this.getBottomShadows(this.H + arm2Y, true, 0), this.aj);
      }

      if (this.drawReflections) {
         canvas.drawLines(this.getStackReflections(this.H + arm2Y), this.ak);
         canvas.drawLines(this.getSubstackReflections(arm1Y, this.E), this.ak);
         canvas.drawLines(this.getSubstackReflections(arm2Y, this.E), this.ak);
      }

   }

   // ============================== sizing / state ==============================

   /** set width / height of the shape; relayout when requestLayout is true */
   public void a(float width, float height, boolean requestLayout) {
      if (this.y == 9) {
         this.U = (int)width + this.af;
      } else {
         this.U = (int)width;
      }

      this.V = (int)height;
      if (requestLayout) {
         this.n();
      }

   }

   /** copy shape / size from another view (used for the drag ghost shadow) */
   public void a(fo source, boolean keepSubstacks, boolean asThinBar, int dropHeight) {
      this.z = -16777216;
      this.y = source.y;
      this.U = source.U;
      this.V = source.V;
      this.W = source.W;
      this.aa = source.aa;
      if (!keepSubstacks) {
         if (asThinBar) {
            this.y = 4;
            this.V = (int)(this.ab * 6.0F);
         } else if (dropHeight > 0) {
            this.W = dropHeight - this.C;
         }
      }

      this.n();
   }

   public hc getClassInfo() {
      if (this.classInfo == null) {
         this.h();
      }

      return this.classInfo;
   }

   /** height of the first row */
   public int getTopH() {
      return this.V;
   }

   public int getTotalHeight() {
      int total = this.V;
      if (this.i()) {
         total += this.I + this.W - this.C;
      }

      if (this.j()) {
         total += this.H + this.aa - this.C;
      }

      if (this.y == 4 || this.y == 7 || this.y == 10 || this.y == 12) {
         total += this.C;
      }

      return total;
   }

   public int getTotalWidth() {
      return this.U;
   }

   public int getW() {
      return this.U;
   }

   /** resolve class info (block metadata) for current type + menu name */
   protected void h() {
      this.classInfo = ev.a(this.w, this.x);
   }

   /** true when the block has a first substack (shapes 10, 11, 12) */
   public boolean i() {
      return this.y >= 10;
   }

   /** true when the block has a second substack (if-else, shape 12) */
   public boolean j() {
      return this.y == 12;
   }

   /** y position where substack 1 starts (= first row height) */
   public int k() {
      return this.V;
   }

   /** y position where substack 2 starts */
   public int l() {
      return this.V + this.W + this.I - this.C;
   }

   /** y position where the next (stacked) block starts */
   public int m() {
      return this.getTotalHeight() - this.C;
   }

   /** request relayout */
   public void n() {
      this.requestLayout();
   }

   protected void onDraw(Canvas canvas) {
      this.A.setColor(this.z);
      switch (this.y) {
      case 1:
         this.drawRectShape(canvas);
         break;
      case 2:
         this.drawBooleanShape(canvas);
         break;
      case 3:
         this.drawNumberShape(canvas);
         break;
      case 4:
      case 5:
         this.drawStackShape(canvas);
         break;
      case 7:
         this.drawHatShape(canvas);
         break;
      case 9:
         this.drawArrowShape(canvas);
         break;
      case 10:
      case 11:
         this.drawCShape(canvas);
         break;
      case 12:
         this.drawIfElseShape(canvas);
         break;
      default:
         break;
      }

      super.onDraw(canvas);
   }

   protected void onMeasure(int widthSpec, int heightSpec) {
      int exactWidth = MeasureSpec.makeMeasureSpec(this.getTotalWidth(), 1073741824);
      int exactHeight = MeasureSpec.makeMeasureSpec(this.getTotalHeight(), 1073741824);
      super.onMeasure(exactWidth, exactHeight);
   }

   public void setSubstack1Height(int height) {
      height = Math.max(height, this.D);
      if (height != this.W) {
         this.W = height;
      }

   }

   public void setSubstack2Height(int height) {
      height = Math.max(height, this.D);
      if (height != this.aa) {
         this.aa = height;
      }

   }
}
