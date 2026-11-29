package com.latticespace.app.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.TextViewCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.latticespace.app.R;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.ui.explore.PlaceExplorerSheet;

/** Shared native typography/spacing, with no writable business state. */
public final class UiKit {
 private UiKit(){}
 public static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 public static LinearLayout column(Context c){LinearLayout v=new LinearLayout(c);v.setOrientation(LinearLayout.VERTICAL);return v;}
 public static LinearLayout row(Context c){LinearLayout v=new LinearLayout(c);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
 public static GradientDrawable surface(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(c.getColor(color));d.setCornerRadius(dp(c,radius));d.setStroke(dp(c,.5f),c.getColor(R.color.brand_neutral));return d;}
 public static TextView text(Context c,String value,int style){TextView t=new TextView(c);TextViewCompat.setTextAppearance(t,style);t.setText(value);t.setTextColor(c.getColor(R.color.brand_primary));t.setPadding(0,dp(c,4),0,dp(c,4));return t;}
 public static TextView body(LinearLayout p,String value){TextView t=text(p.getContext(),value,R.style.TextAppearance_LatticeSpace_BodyMedium);p.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 public static TextView title(LinearLayout p,String value){TextView t=text(p.getContext(),value,R.style.TextAppearance_LatticeSpace_TitleLarge);t.setPadding(0,dp(p.getContext(),12),0,dp(p.getContext(),8));p.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 public static TextView section(LinearLayout p,String value){TextView t=text(p.getContext(),value,R.style.TextAppearance_LatticeSpace_TitleMedium);t.setPadding(0,dp(p.getContext(),16),0,dp(p.getContext(),8));p.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 public static MaterialButton button(Context c,String label,boolean primary,Runnable click){MaterialButton b=new MaterialButton(c,null,primary?com.google.android.material.R.attr.materialButtonStyle:androidx.appcompat.R.attr.borderlessButtonStyle);b.setText(label);b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));b.setCornerRadius(dp(c,4));b.setTextSize(14);b.setOnClickListener(v->click.run());return b;}
 public static MaterialButton action(LinearLayout p,String text,boolean primary,Runnable click){MaterialButton b=button(p.getContext(),text,primary,click);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(p.getContext(),8);p.addView(b,lp);return b;}
 public static MaterialButton icon(Context c,int drawable,String description,Runnable click){MaterialButton b=button(c,"",false,click);b.setIconResource(drawable);b.setIconTint(ColorStateList.valueOf(c.getColor(R.color.brand_primary)));b.setIconSize(dp(c,20));b.setIconPadding(0);b.setPadding(dp(c,12),0,dp(c,12),0);b.setContentDescription(description);b.setMinWidth(dp(c,48));b.setMinimumWidth(dp(c,48));return b;}
 public static EditText input(Context c,String hint){EditText e=new EditText(c);e.setTextSize(14);e.setSingleLine(true);e.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI|android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN);e.setTextColor(c.getColor(R.color.brand_primary));e.setHintTextColor(c.getColor(R.color.brand_secondary));e.setTypeface(ResourcesCompat.getFont(c,R.font.plus_jakarta_sans_regular));e.setHint(hint);e.setContentDescription(hint);e.setMinHeight(dp(c,48));e.setBackgroundTintList(ColorStateList.valueOf(c.getColor(R.color.brand_neutral)));return e;}
 public static void watch(EditText e,java.util.function.Consumer<String> changed){e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int n,int f){}public void onTextChanged(CharSequence s,int a,int b,int n){changed.accept(s.toString());}public void afterTextChanged(Editable e){}});}
 public static Chip chip(Context c,String label,boolean checked,Runnable click){Chip v=new Chip(c);v.setText(label);v.setCheckable(true);v.setChecked(checked);v.setEnsureMinTouchTargetSize(true);v.setMinHeight(dp(c,48));v.setChipCornerRadius(dp(c,4));v.setChipBackgroundColor(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{c.getColor(R.color.map_selected),c.getColor(R.color.surface)}));v.setChipStrokeColor(ColorStateList.valueOf(c.getColor(R.color.brand_primary)));v.setChipStrokeWidth(dp(c,.5f));v.setTextSize(14);v.setTextColor(c.getColor(R.color.brand_primary));v.setTypeface(ResourcesCompat.getFont(c,R.font.plus_jakarta_sans_medium));v.setOnClickListener(w->click.run());return v;}
 public static void divider(LinearLayout p){View v=new View(p.getContext());v.setBackgroundColor(p.getContext().getColor(R.color.brand_neutral));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(p.getContext(),1));lp.topMargin=lp.bottomMargin=dp(p.getContext(),8);p.addView(v,lp);}
 public static String type(Context c,Place p){int id;switch(p.getType()){case BOOTH:id=R.string.selection_booth;break;case CONFERENCE:id=R.string.selection_conference;break;case MEETING:id=R.string.selection_meeting;break;case DEMONSTRATION:id=R.string.selection_demo;break;default:id=R.string.selection_facility;}return c.getString(id);}
 public static String meta(Context c,Place p){return PlaceExplorerSheet.compactCode(p)+" · "+type(c,p)+" · Khu "+p.getZoneId().substring(5).toUpperCase(java.util.Locale.ROOT);}
 public static String status(Context c,EventUiState s,Place p){int id;switch(new StateProjection().visual(s,p.getId())){case SELECTED:id=R.string.selection_selected;break;case REGISTERED:id=R.string.selection_registered;break;case UNAVAILABLE:id=R.string.selection_unavailable;break;case NOT_APPLICABLE:id=R.string.selection_facility;break;default:id=R.string.selection_available;}return c.getString(id);}
}
