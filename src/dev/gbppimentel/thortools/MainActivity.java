package dev.gbppimentel.thortools;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.graphics.Color;import android.view.*;import android.widget.*;
public class MainActivity extends Activity {
 LinearLayout page; final int ink=0xffe8eef5; int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff101722);getWindow().setNavigationBarColor(0xff101722);showHome();}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);t.setPadding(dp(8),dp(7),dp(8),dp(7));return t;}
 void base(String title){ScrollView scroll=new ScrollView(this);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(14),dp(10),dp(14),dp(14));page.setBackgroundColor(0xff101722);scroll.addView(page);setContentView(scroll);page.addView(label(title,25));}
 Button button(String name,Runnable r){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(ink);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff24364b));b.setOnClickListener(v->r.run());return b;}
 void row(String a,Runnable ar,String b,Runnable br){LinearLayout row=new LinearLayout(this);for(Button v:new Button[]{button(a,ar),button(b,br)}){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(56),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(v,p);}page.addView(row);}
 void open(String pkg,int display){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i==null){Toast.makeText(this,"App unavailable",0).show();return;}ActivityOptions o=ActivityOptions.makeBasic();o.setLaunchDisplayId(display);startActivity(i,o.toBundle());}
 void focus(int value){open("dev.gbppimentel.controllerfocus",value==1?0:4);}
 boolean full(){try{getPackageManager().getServiceInfo(new ComponentName(this,CompactKeyboard.class),0);return true;}catch(Exception e){return false;}}
 void showHome(){base("Thor Tools");page.addView(label("Guides, controls, audio, and screen tools",14));
  row("Walkthroughs",()->open("dev.gbppimentel.guides",4),"Hotkey Reference",()->showReference());
  row("Audio / JamesDSP",()->open("james.dsp",4),"AYN Panel Settings",()->open("com.stormpanda.betterdualscreenassistant",0));
  row("Wayfinder",()->open("app.wayfinder",0),"Keyboard Settings",()->showKeyboard());
  row("Focus Top Screen",()->focus(1),"Focus Bottom Screen",()->focus(2));
  row("Wi-Fi Settings",()->startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)),"Android Settings",()->startActivity(new Intent(Settings.ACTION_SETTINGS)));
  page.addView(label("Home + A opens Thor Tools. Home + B opens Walkthroughs.",13));
  if(full()){Switch border=new Switch(this);border.setText("Blue Focus Border");border.setTextColor(ink);border.setTextSize(15);border.setPadding(dp(8),dp(12),dp(8),dp(8));border.setChecked(getSharedPreferences("tools",0).getBoolean("focus_border_pulse",true));border.setOnCheckedChangeListener((v,on)->{getSharedPreferences("tools",0).edit().putBoolean("focus_border_pulse",on).apply();GuideFocusService.refresh();});page.addView(border);}
  if(full()){
   int radius=getSharedPreferences("tools",0).getInt("focus_bottom_radius",12);
   TextView curve=label("Lower-screen corner curve · "+radius+" dp",14);page.addView(curve);
   SeekBar corner=new SeekBar(this);corner.setMax(32);corner.setProgress(radius);corner.setContentDescription("Lower-screen corner curve");page.addView(corner);
   page.addView(label("Adjust until the two lower marks follow the screen’s rounded edge. 0 keeps them square.",12));
   corner.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int value,boolean user){if(user){getSharedPreferences("tools",0).edit().putInt("focus_bottom_radius",value).apply();curve.setText("Lower-screen corner curve · "+value+" dp");GuideFocusService.refresh();}}});
  }
  if(full()){Switch sw=new Switch(this);sw.setText("Pause RetroArch While Reading a Guide");sw.setTextColor(ink);sw.setTextSize(15);sw.setPadding(dp(8),dp(12),dp(8),dp(8));sw.setChecked(getSharedPreferences("tools",0).getBoolean("auto_pause",false));sw.setOnCheckedChangeListener((v,on)->{getSharedPreferences("tools",0).edit().putBoolean("auto_pause",on).apply();GuideFocusService.refresh();});page.addView(sw);page.addView(label("Return controller focus to the top screen to resume. The helper uses window focus and never freezes the emulator process.",13));}
 }
 void showKeyboard(){base("Keyboard & Trackpad");page.addView(label(full()?"A shorter QWERTY keyboard that opens on the opposite screen from your text field. Home + Y opens Wayfinder’s separate trackpad deck.":"Home + Y opens Wayfinder’s keyboard / trackpad deck.",15));
  row("Use Compact Keyboard",()->{try{((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();}catch(Exception e){}},"Back to Tools",()->showHome());
  if(full()){page.addView(label("Keyboard Height (Bottom Screen Minimum: 60%)",16));SeekBar bar=new SeekBar(this);bar.setMax(100);bar.setProgress(getSharedPreferences("tools",0).getInt("keyboard_height",230)-180);page.addView(bar);TextView size=label((bar.getProgress()+180)+" dp",14);page.addView(size);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){getSharedPreferences("tools",0).edit().putInt("keyboard_height",s.getProgress()+180).apply();}public void onProgressChanged(SeekBar s,int p,boolean user){size.setText((p+180)+" dp");}});}
  EditText test=new EditText(this);test.setTextColor(ink);test.setHintTextColor(0xff9caabe);test.setHint("Tap here to preview the keyboard");test.setSingleLine();test.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);page.addView(test);
 }
 void showReference(){base("Hotkey Reference");page.addView(button("Back to Tools",()->showHome()));String[][] sections={
  {"Thor / Wayfinder","Hold Back  ·  Move or Swap Apps\nDouble-press Back  ·  Recent Apps\nHome + L1  ·  Controller to Top Screen\nHome + R1  ·  Controller to Bottom Screen\nHome + R3  ·  Toggle Focus Lock\nHome + Y  ·  Keyboard / Trackpad Deck\nHome + X  ·  Screenshot\nHome + A  ·  Thor Tools on Bottom Screen\nHome + B  ·  Walkthroughs on Bottom Screen\nHold Home  ·  Show Wayfinder’s Shortcut Sheet\nAYN Button  ·  Customizable AYN Panel"},
  {"Compact Keyboard","Arrows / Stick  ·  Select a Key\nA  ·  Type the Highlighted Key\nB  ·  Hide Keyboard\nX  ·  Delete\nY  ·  Shift (Hold for Caps Lock)\nL1  ·  Letters / Symbols\nR1  ·  Swap Keyboard Screen\nStart  ·  Enter / Submit\nR3  ·  Space\nL3  ·  Paste\nHeight  ·  Adjustable in Keyboard Settings"},
  {"Controller Focus","A blue border briefly highlights the controller screen, then fades away.\nHome + L1  ·  Lock Controller to Top Screen\nHome + R1  ·  Lock Controller to Bottom Screen\nHome + R3  ·  Locked / Touch-switchable Focus\nThese shortcuts use silent helpers rather than Wayfinder’s text popup.\nPathfinder’s old Back + Select shortcut is inactive; its settings are retained."},
  {"Guide Focus Pause","With RetroArch on top and a guide below:\nHome + R1  ·  Read / Control the Guide, Pause Game\nHome + L1  ·  Return to Game, Resume\nIn touch-switchable mode, tap the pause badge to resume. Scope: RetroArch only."},
  {"Nintendo DS / WatermelonDS","L3 Hold  ·  Fast-forward While Held\nR3 Click  ·  Toggle Fast-forward\nA / B / X / Y  ·  DS Face Buttons\nL1 / R1  ·  DS L / R\nStart / Select  ·  DS Start / Select\nMODE Button  ·  Pause / Emulator Menu\nHolding L3 after enabling R3 may follow the emulator’s combined behavior; use R3 again to clear a latched toggle."},
  {"GBA / RetroArch mGBA","R2 Hold  ·  Fast-forward\nL2 Hold  ·  Slow-motion\nStart + Select  ·  RetroArch Menu\nX / Y  ·  No Turbo Assigned\nA / B  ·  GBA Face Buttons\nL1 / R1  ·  GBA Shoulders"},
  {"Walkthrough Companion","D-pad Up / Down  ·  Short Scroll Steps\nHold D-pad  ·  Smooth Continuous Scroll\nAnalog Stick  ·  Proportional Smooth Scroll\nRelease Stick / D-pad  ·  Stop Scrolling\nD-pad Left / Right  ·  Larger Scroll Steps\nTouch Links  ·  Open Chapters / Sections\nReading Position  ·  Saved Automatically"},
  {"RetroArch Keyboard Shortcuts","P  ·  Pause / Resume\nF1  ·  Menu\nF2  ·  Save State\nF4  ·  Load State (Replaces Current Progress)\nF6 / F7  ·  Previous / Next State Slot\nSpace  ·  Toggle Fast-forward\nL Hold  ·  Fast-forward\nE Hold  ·  Slow-motion"},
  {"Other Systems","PSP, PS1, PS2, GameCube, Wii, and Vita mappings have not been configured or verified here. This reference lists the emulators currently installed and checked."}
 };for(String[] s:sections){page.addView(label(s[0],19));page.addView(label(s[1],15));}}
}
