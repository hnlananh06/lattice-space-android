package com.latticespace.app.ui.personal;
import android.widget.*;
import com.latticespace.app.R;
import com.latticespace.app.ui.common.UiKit;
import com.latticespace.app.application.state.EventUiState;
public final class AboutFragment extends PageFragment {
 protected int title(){return R.string.ui_about;}
 protected void content(EventUiState s){LinearLayout card=card(body);ImageView logo=new ImageView(requireContext());logo.setImageResource(R.drawable.ic_brand_mark);logo.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);card.addView(logo,new LinearLayout.LayoutParams(UiKit.dp(requireContext(),72),UiKit.dp(requireContext(),72)));UiKit.title(card,getString(R.string.app_name));UiKit.body(card,getString(R.string.brand_tagline));try{UiKit.body(card,requireContext().getPackageManager().getPackageInfo(requireContext().getPackageName(),0).versionName);}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}UiKit.body(card,t(R.string.ui_about_description));UiKit.body(card,t(R.string.ui_mock_notice));UiKit.body(card,t(R.string.ui_session_notice));}
}
