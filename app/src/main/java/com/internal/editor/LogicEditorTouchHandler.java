package com.nexusteam.internal.editor;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.FullStorage;
import com.nexusteam.blacklogics.editor.layout.parser.ViewParser;
import com.nexusteam.internal.manager.ComponentManager;
import com.nexusteam.internal.ei;
import com.nexusteam.internal.ej;
import com.nexusteam.internal.es;
import com.nexusteam.internal.hb;
import com.nexusteam.internal.ek;
import com.nexusteam.internal.el;
import com.nexusteam.internal.em;
import com.nexusteam.internal.et;
import com.nexusteam.internal.fa;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.ff;
import com.nexusteam.internal.fm;
import com.nexusteam.internal.fn;
import com.nexusteam.internal.fo;
import com.nexusteam.internal.fp;
import com.nexusteam.internal.fq;
import com.nexusteam.internal.fr;
import com.nexusteam.internal.hc;
import com.nexusteam.internal.hl;
import com.nexusteam.internal.jg;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.CustomAlertDialog;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ViewHelper;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.blacklogics.logic.ProjectLogicRepository;
import com.nexusteam.internal.kv;
import com.nexusteam.internal.kx;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lf;
import com.nexusteam.internal.lr;
import com.nexusteam.internal.lu;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.mb;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.internal.model.ComponentData;
import com.nexusteam.internal.model.VariableData;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.media.AudioAttributes.Builder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.os.Build.VERSION;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.ActionBar;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.*;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.color.MaterialColors;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout.LayoutParams;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.BlockCollectionBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.HistoryBlockBean;
import com.nexusteam.internal.beans.MoreBlockCollectionBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.component.ComponentAddActivity;
import com.nexusteam.internal.editor.logic.LogicTopMenu;
import com.nexusteam.internal.editor.logic.PaletteBlock;
import com.nexusteam.internal.editor.logic.PaletteSelector;
import com.nexusteam.internal.editor.makeblock.MakeBlockActivity;
import com.nexusteam.blacklogics.development.Complex;

import com.nexusteam.internal.editor.view.ViewDummy;
import com.nexusteam.internal.editor.view.ViewLogicEditor;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

import com.nexusteam.internal.editor.blockparser.CodeToBlockDialog;
import com.nexusteam.internal.editor.blockparser.CodeToBlockManager;
import com.nexusteam.internal.beans.BlockBean;
import java.util.List;

//import com.bumptech.glide.DrawableRequestBuilder;
//import com.bumptech.glide.DrawableTypeRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
//import com.fasterxml.jackson.core.util.MinimalPrettyPrinter;

import java.util.Map;
import java.io.File;
import java.io.FileInputStream;
import java.io.DataInputStream;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.Iterator;

/**
 * LogicEditorTouchHandler
 * onTouch drag & drop logic for blocks.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorTouchHandler extends LogicEditorBlockCallbacks {
	public boolean onTouch(View view, MotionEvent motionEvent) {
		BlockBean blockBean;
		BlockBean blockBean2;
		View view2 = view;
		int actionMasked = motionEvent.getActionMasked();
		if (motionEvent.getPointerId(motionEvent.getActionIndex()) > 0) {
			return true;
		}
		if (actionMasked == 0) {
			this.x = false;
			this.U.postDelayed(this.V, (long) (ViewConfiguration.getLongPressTimeout() / 2));
			int[] iArr = new int[2];
			view2.getLocationOnScreen(iArr);
			this.v = (float) iArr[0];
			this.w = (float) iArr[1];
			this.t = motionEvent.getRawX();
			this.u = motionEvent.getRawY();
			this.p = view2;
			Log.d("BLOCK_TOUCH", "ACTION_DOWN block=" + view2);
			return true;
		}
		BlockBean blockBean3 = null;
		if (actionMasked == 2) {
			if (this.x) {
				this.U.removeCallbacks(this.V);
				this.s.a(view2, motionEvent.getRawX() - this.v, motionEvent.getRawY() - this.w, this.t - this.v, this.u - this.w, (float) this.I, (float) this.P);
				if (a(motionEvent.getRawX(), motionEvent.getRawY())) {
					this.s.setAllow(true);
					d(true);
					e(false);
					f(false);
					g(false);
					return true;
				}
				d(false);
				if (b(motionEvent.getRawX(), motionEvent.getRawY())) {
					this.s.setAllow(true);
					e(true);
					f(false);
					g(false);
					return true;
				}
				e(false);
				if (c(motionEvent.getRawX(), motionEvent.getRawY())) {
					this.s.setAllow(true);
					f(true);
					g(false);
					return true;
				}
				f(false);
				if (d(motionEvent.getRawX(), motionEvent.getRawY())) {
					this.s.setAllow(true);
					g(true);
					return true;
				}
				g(false);
				this.s.a(this.y);
				if (this.d.a((float) this.y[0], (float) this.y[1])) {
					this.s.setAllow(true);
					this.e.a((fm) view2, this.y[0], this.y[1]);
				} else {
					this.s.setAllow(false);
					this.e.a();
				}
				return true;
			} else if (Math.abs((this.t - this.v) - motionEvent.getX()) < ((float) this.D) && Math.abs((this.u - this.w) - motionEvent.getY()) < ((float) this.D)) {
				return false;
			} else {
				this.p = null;
				this.U.removeCallbacks(this.V);
				return false;
			}
		} else if (actionMasked == 1) {
			/* HitBuilders.EventBuilder eventBuilder = new HitBuilders.EventBuilder();
eventBuilder.setCategory("editor");
eventBuilder.setAction("block");
eventBuilder.setLabel("Block drop");
this.J.send(eventBuilder.build());*/			
			Log.d("BLOCK_TOUCH", "ACTION_UP drop detected");
			this.p = null;
			this.U.removeCallbacks(this.V);
			if (!this.x) {
				if (view2 instanceof fm) {
					fm fmVar = (fm) view2;
					if (fmVar.getBlockType() == 0) {
						a(fmVar, motionEvent.getX(), motionEvent.getY());
					}
				}
				return false;
			}
			this.c.setDragEnabled(true);
			this.d.setScrollEnabled(true);
			this.o.setDragEnabled(true);
			this.s.setDummyVisibility(8);
			if (!this.s.getAllow()) {
				fm fmVar2 = (fm) view2;
				if (fmVar2.getBlockType() == 0) {
					this.e.a(fmVar2, 0);
					if (this.z != null) {
						if (this.A == 0) {
							this.z.l = ((Integer) view.getTag()).intValue();
						}
						if (this.A == 2) {
							this.z.m = ((Integer) view.getTag()).intValue();
						}
						if (this.A == 3) {
							this.z.n = ((Integer) view.getTag()).intValue();
						}
						if (this.A == 5) {
							// 🔥 FIX: value-socket connect hone par BlockBean.parameters
							// mein "@blockId" reference save karo — pehle sirf visual
							// swap (this.z.a) hota tha, model update nahi hota tha,
							// isliye header-spec event variable chips (data/fromUser
							// wagera) codegen ke time empty/default nikalte the.
							int intValue = Integer.valueOf(fmVar2.getBean().id).intValue();
							this.z.getBean().parameters.set(this.B, "@" + intValue);
							
							this.z.a((fo) this.z.c.get(this.B), fmVar2);
						}
						fmVar2.ac = this.z;
						this.z.c().b();
					} else {
						fmVar2.c().b();
					}
				}
				c();
			} else if (this.n.a()) {
				fm fmVar3 = (fm) view2;
				if (fmVar3.getBlockType() == 2) {
					h(true);
					f(fmVar3.a);
				} else {
					d(false);
					int intValue = Integer.valueOf(fmVar3.getBean().id).intValue();
					fm fmVar4 = this.z;
					if (fmVar4 != null) {
						BlockBean clone = fmVar4.getBean().clone();
						if (this.A == 0) {
							clone.nextBlock = intValue;
						} else if (this.A == 2) {
							clone.subStack1 = intValue;
						} else if (this.A == 3) {
							clone.subStack2 = intValue;
						} else if (this.A == 5) {
							clone.parameters.set(this.B, "@" + intValue);
						}
						blockBean2 = clone;
					} else {
						blockBean2 = null;
					}
					ArrayList<fm> allChildren = fmVar3.getAllChildren();
					ArrayList arrayList = new ArrayList();
					Iterator<fm> it = allChildren.iterator();
					while (it.hasNext()) {
						arrayList.add(it.next().getBean().clone());
					}
					a(fmVar3);
					if (fmVar4 != null) {
						blockBean3 = fmVar4.getBean().clone();
					}
					int[] iArr2 = new int[2];
					this.e.getLocationOnScreen(iArr2);
					lu.a(this.f).b(h(), arrayList, ((int) this.v) - iArr2[0], ((int) this.w) - iArr2[1], blockBean2, blockBean3);
					a();
				}
			} else if (this.n.c()) {
				f(false);
				fm fmVar5 = (fm) view2;
				this.e.a(fmVar5, 0);
				if (this.z != null) {
					if (this.A == 0) {
						this.z.l = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 2) {
						this.z.m = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 3) {
						this.z.n = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 5) {
						this.z.a((fo) this.z.c.get(this.B), fmVar5);
					}
					fmVar5.ac = this.z;
					this.z.c().b();
				} else {
					fmVar5.c().b();
				}
				c(fmVar5);
			} else if (this.n.d()) {
				g(false);
				if (view2 instanceof fp) {
					a(((fp) view2).a);
				}
			} else if (this.n.b()) {
				e(false);
				fm fmVar6 = (fm) view2;
				this.e.a(fmVar6, 0);
				if (this.z != null) {
					if (this.A == 0) {
						this.z.l = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 2) {
						this.z.m = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 3) {
						this.z.n = ((Integer) view.getTag()).intValue();
					}
					if (this.A == 5) {
						this.z.a((fo) this.z.c.get(this.B), fmVar6);
					}
					fmVar6.ac = this.z;
					this.z.c().b();
				} else {
					fmVar6.c().b();
				}
				ArrayList<fm> allChildren2 = fmVar6.getAllChildren();
				ArrayList arrayList2 = new ArrayList();
				Iterator<fm> it2 = allChildren2.iterator();
				while (it2.hasNext()) {
					BlockBean clone2 = it2.next().getBean().clone();
					clone2.id = String.valueOf(Integer.valueOf(clone2.id).intValue() + 99000000);
					if (clone2.nextBlock > 0) {
						clone2.nextBlock += 99000000;
					}
					if (clone2.subStack1 > 0) {
						clone2.subStack1 += 99000000;
					}
					if (clone2.subStack2 > 0) {
						clone2.subStack2 += 99000000;
					}
					for (int i2 = 0; i2 < clone2.parameters.size(); i2++) {
						String str = clone2.parameters.get(i2);
						if (str != null && str.length() > 0 && str.charAt(0) == '@') {
							String substring = str.substring(1);
							clone2.parameters.set(i2, "@" + String.valueOf(Integer.valueOf(substring).intValue() + 99000000));
						}
					}
					arrayList2.add(clone2);
				}
				int[] iArr3 = new int[2];
				this.d.getLocationOnScreen(iArr3);
				int width = iArr3[0] + (this.d.getWidth() / 2);
				int a2 = iArr3[1] + ((int) ViewHelper.a(getApplicationContext(), 4.0f));
				ArrayList<BlockBean> a3 = a((ArrayList<BlockBean>) arrayList2, width, a2, true);
				int[] iArr4 = new int[2];
				this.e.getLocationOnScreen(iArr4);
				lu.a(this.f).a(h(), a3, width - iArr4[0], a2 - iArr4[1], (BlockBean) null, (BlockBean) null);
				a();
			} else if (view2 instanceof fm) {
				this.s.a(this.y);
				fm fmVar7 = (fm) view2;
				if (fmVar7.getBlockType() == 1) {
					int addTargetId = this.e.getAddTargetId();
					BlockBean clone3 = addTargetId >= 0 ? this.e.a(addTargetId).getBean().clone() : null;
					fm a4 = a(fmVar7, this.y[0], this.y[1], false);
					if (addTargetId >= 0) {
						blockBean3 = this.e.a(addTargetId).getBean().clone();
					}
					int[] iArr5 = new int[2];
					this.e.getLocationOnScreen(iArr5);
					lu.a(this.f).a(h(), a4.getBean().clone(), this.y[0] - iArr5[0], this.y[1] - iArr5[1], clone3, blockBean3);
					if (clone3 != null) {
						clone3.print();
					}
					if (blockBean3 != null) {
						blockBean3.print();
					}
					a();
				} else if (fmVar7.getBlockType() == 2) {
					int addTargetId2 = this.e.getAddTargetId();
					BlockBean clone4 = addTargetId2 >= 0 ? this.e.a(addTargetId2).getBean().clone() : null;
					ArrayList<BlockBean> a5 = a(((fp) view2).getData(), this.y[0], this.y[1], true);
					Log.d("BLOCK_TOUCH", "Generated beans size=" + a5.size());
					if (a5.size() > 0) {
						Log.d("BLOCK_TOUCH", "Block list empty!");
						a(this.e.c(a5.get(0).id), this.y[0], this.y[1], true);
						if (addTargetId2 >= 0) {
							blockBean3 = this.e.a(addTargetId2).getBean().clone();
						}
						int[] iArr6 = new int[2];
						this.e.getLocationOnScreen(iArr6);
						Log.d("BLOCK_TOUCH", "Adding block to workspace");
						lu.a(this.f).a(h(), a5, this.y[0] - iArr6[0], this.y[1] - iArr6[1], clone4, blockBean3);
						a();
					}
					Log.d("BLOCK_TOUCH", "CUSTOM BLOCK DROP type2 detected");
				} else {
					this.e.a(fmVar7, 0);
					int intValue2 = Integer.valueOf(fmVar7.getBean().id).intValue();
					fm fmVar8 = this.z;
					if (fmVar8 != null) {
						blockBean = fmVar8.getBean().clone();
						if (this.A == 0) {
							blockBean.nextBlock = intValue2;
						} else if (this.A == 2) {
							blockBean.subStack1 = intValue2;
						} else if (this.A == 3) {
							blockBean.subStack2 = intValue2;
						} else if (this.A == 5) {
							blockBean.parameters.set(this.B, "@" + intValue2);
						}
					} else {
						blockBean = null;
					}
					fm a6 = this.e.a(this.e.getAddTargetId());
					BlockBean clone5 = a6 != null ? a6.getBean().clone() : null;
					ArrayList<fm> allChildren3 = fmVar7.getAllChildren();
					ArrayList arrayList3 = new ArrayList();
					Iterator<fm> it3 = allChildren3.iterator();
					while (it3.hasNext()) {
						arrayList3.add(it3.next().getBean().clone());
					}
					a(fmVar7, this.y[0], this.y[1], true);
					ArrayList arrayList4 = new ArrayList();
					Iterator<fm> it4 = allChildren3.iterator();
					while (it4.hasNext()) {
						arrayList4.add(it4.next().getBean().clone());
					}
					BlockBean clone6 = fmVar8 != null ? fmVar8.getBean().clone() : null;
					if (a6 != null) {
						blockBean3 = a6.getBean().clone();
					}
					BlockBean blockBean4 = blockBean3;
					if (blockBean == null || clone6 == null || !blockBean.isEqual(clone6)) {
						int[] iArr7 = new int[2];
						this.e.getLocationOnScreen(iArr7);
						lu.a(this.f).a(h(), arrayList3, arrayList4, ((int) this.v) - iArr7[0], ((int) this.w) - iArr7[1], this.y[0] - iArr7[0], this.y[1] - iArr7[1], blockBean, clone6, clone5, blockBean4);
						a();
					}
				}
				this.e.b();
			}
			this.s.setAllow(false);
			b(false);
			this.x = false;
			return true;
		} else if (actionMasked == 3) {
			this.U.removeCallbacks(this.V);
			this.x = false;
			return false;
		} else if (actionMasked != 8) {
			return true;
		} else {
			this.U.removeCallbacks(this.V);
			this.x = false;
			return false;
		}
	}
}
