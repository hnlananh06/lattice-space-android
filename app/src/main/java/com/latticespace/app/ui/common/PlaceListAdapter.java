package com.latticespace.app.ui.common;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.google.android.material.button.MaterialButton;
import com.latticespace.app.R;
import com.latticespace.app.application.state.EventUiState;
import com.latticespace.app.domain.model.spatial.Place;
import java.util.*;
import java.util.function.Consumer;

/** Presentation rows retain immutable model references only; all changes are dispatched by the host. */
public final class PlaceListAdapter extends androidx.recyclerview.widget.ListAdapter<Place,PlaceListAdapter.Holder>{
 private java.util.function.BiConsumer<View,Place> more;
 public void setMoreActions(java.util.function.BiConsumer<View,Place> value){more=value;}
 private EventUiState state;private final Consumer<Place> open,locate;
 public PlaceListAdapter(Consumer<Place> open,Consumer<Place> locate){super(new DiffUtil.ItemCallback<Place>(){public boolean areItemsTheSame(Place a,Place b){return a.getId().equals(b.getId());}public boolean areContentsTheSame(Place a,Place b){return a.equals(b);}});this.open=open;this.locate=locate;}
 public void render(EventUiState s,List<Place> items){boolean status=state!=null&&state.getVisitor()!=s.getVisitor();state=s;if(getCurrentList().equals(items)){if(status)notifyItemRangeChanged(0,getItemCount(),"status");}else submitList(new ArrayList<>(items),()->{if(status)notifyItemRangeChanged(0,getItemCount(),"status");});}
 static final class Holder extends RecyclerView.ViewHolder{final android.widget.FrameLayout symbol;final TextView title,meta,status;final MaterialButton locate;Holder(LinearLayout root,android.widget.FrameLayout symbol,TextView t,TextView m,TextView s,MaterialButton l){super(root);this.symbol=symbol;title=t;meta=m;status=s;locate=l;}}
 @NonNull public Holder onCreateViewHolder(@NonNull ViewGroup parent,int type){android.content.Context c=parent.getContext();LinearLayout row=UiKit.row(c);row.setPadding(UiKit.dp(c,4),UiKit.dp(c,8),0,UiKit.dp(c,8));row.setMinimumHeight(UiKit.dp(c,80));row.setBackgroundResource(android.R.drawable.list_selector_background);row.setFocusable(true);android.widget.FrameLayout symbol=new android.widget.FrameLayout(c);row.addView(symbol,new LinearLayout.LayoutParams(UiKit.dp(c,40),UiKit.dp(c,48)));LinearLayout labels=UiKit.column(c);TextView title=UiKit.text(c,"",R.style.TextAppearance_LatticeSpace_TitleMedium),meta=UiKit.text(c,"",R.style.TextAppearance_LatticeSpace_Caption),status=UiKit.text(c,"",R.style.TextAppearance_LatticeSpace_Caption);labels.addView(title);labels.addView(meta);labels.addView(status);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));MaterialButton locate=UiKit.icon(c,R.drawable.ui_locate,c.getString(R.string.ui_locate),()->{});row.addView(locate,new LinearLayout.LayoutParams(UiKit.dp(c,48),UiKit.dp(c,48)));row.setLayoutParams(new RecyclerView.LayoutParams(-1,-2));return new Holder(row,symbol,title,meta,status,locate);}
 public void onBindViewHolder(@NonNull Holder h,int position){Place p=getItem(position);h.symbol.removeAllViews();android.view.View glyph=new com.latticespace.app.ui.map.LegendSymbolView(h.itemView.getContext(),state.getEventData(),"function",new com.latticespace.app.application.projection.StateProjection().visual(state,p.getId()),p,0,state.getPresentation().getDisplayMode(),0,0,null);android.widget.FrameLayout.LayoutParams gp=new android.widget.FrameLayout.LayoutParams(UiKit.dp(h.itemView.getContext(),24),UiKit.dp(h.itemView.getContext(),28),android.view.Gravity.CENTER);h.symbol.addView(glyph,gp);h.title.setText(p.getDisplayName());h.meta.setText(UiKit.meta(h.itemView.getContext(),p));h.status.setText(UiKit.status(h.itemView.getContext(),state,p));h.itemView.setOnClickListener(v->open.accept(p));h.locate.setOnClickListener(v->{if(more!=null)more.accept(v,p);else locate.accept(p);});h.locate.setIconResource(more==null?R.drawable.ui_locate:R.drawable.ui_chevron);h.locate.setContentDescription((more==null?h.itemView.getContext().getString(R.string.ui_locate):h.itemView.getContext().getString(R.string.ui_details))+" "+p.getDisplayName());}
}
