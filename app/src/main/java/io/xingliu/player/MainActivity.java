package io.xingliu.player;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private final List<Source> items=new ArrayList<>();
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    private final String[] tabs={"直播","电影","电视剧","短剧"};
    private final String[] headings={"电视直播","电影","电视剧","短剧"};
    private boolean manage=false;
    private int category=0, importCategory=0;
    private static final int BASE=0xff10172a, PANEL=0xff202c45, INK=0xffedf5ff, DIM=0xffb8c8e2, ACC=0xff83daff;
    private static final int PICK=601;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BASE);
        getWindow().setNavigationBarColor(BASE);
        if(b!=null){category=validCategory(b.getInt("category"));importCategory=validCategory(b.getInt("importCategory"));manage=b.getBoolean("manage");}
        restore(); render();
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putInt("category",category);b.putInt("importCategory",importCategory);b.putBoolean("manage",manage);super.onSaveInstanceState(b);}
    @Override protected void onDestroy(){io.shutdownNow();super.onDestroy();}
    private int validCategory(int c){return c>=0&&c<tabs.length?c:0;}
    private void restore(){
        try {
            JSONArray a=new JSONArray(getPreferences(0).getString("sources","[]"));
            for(int i=0;i<a.length() && i<Source.MAX_ITEMS;i++){
                JSONObject j=a.getJSONObject(i);
                if(Source.safeUrl(j.getString("url"))) items.add(new Source(j.getString("name"),j.getString("url"),j.getInt("cat"),false));
            }
        } catch(JSONException ignored){}
    }
    private void save(){
        JSONArray a=new JSONArray();
        for(Source s:items) {
            try {a.put(new JSONObject().put("name",s.name).put("url",s.url).put("cat",s.category));}
            catch(JSONException ignored){}
        }
        getPreferences(0).edit().putString("sources",a.toString()).apply();
    }
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String t,int size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }
    private TextView action(String name,boolean primary,Runnable click){
        TextView v=label(name,14,primary?BASE:INK,true); v.setGravity(Gravity.CENTER);
        v.setMinimumHeight(dp(48)); v.setPadding(dp(8),dp(5),dp(8),dp(5)); v.setBackground(bg(primary?ACC:PANEL,12));
        v.setFocusable(true); v.setOnClickListener(x->click.run());return v;
    }
    private void addWeighted(LinearLayout r,View v){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        if(r.getChildCount()>0)p.setMarginStart(dp(8));r.addView(v,p);
    }
    private void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BASE);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(20),dp(26),dp(20),dp(28));
        scroll.addView(root);
        root.addView(label("星流 · 即看",30,INK,true));
        TextView desc=label("电视直播、电影、电视剧、短剧，无需导入",14,DIM,false);
        desc.setPadding(0,dp(4),0,dp(20));root.addView(desc);
        LinearLayout t=new LinearLayout(this);
        for(int i=0;i<tabs.length;i++){final int k=i;addWeighted(t,action(tabs[i],i==category,()->{category=k;manage=false;render();}));}
        root.addView(t);
        TextView h=label(headings[category]+"精选",21,INK,true);h.setPadding(0,dp(22),0,0);root.addView(h);
        for(Catalog.Entry entry:Catalog.ENTRIES)if(entry.source.category==category)showRow(root,entry.source,entry.detail,true);

        TextView cap=label("官方内容以平台和所在地的播放规则为准。",13,DIM,false);
        cap.setPadding(0,dp(15),0,dp(16));root.addView(cap);
        boolean hasSaved=false;
        for(Source s:items)if(s.category==category){if(!hasSaved)root.addView(label("我的片源",17,INK,true));
            hasSaved=true;showRow(root,s,"应用内播放 · 长按移除",false);}
        root.addView(action(manage?"收起片源管理":"片源管理",false,()->{manage=!manage;render();}));
        if(manage){
            LinearLayout b=new LinearLayout(this);b.setPadding(0,dp(12),0,0);
            addWeighted(b,action("＋ 添加链接",false,this::addDialog));addWeighted(b,action("导入 M3U",false,this::pick));root.addView(b);
        }
        setContentView(scroll);
        if(manage)scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    private void showRow(LinearLayout list,Source s,String detail,boolean builtIn){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(14),dp(12),dp(14),dp(12));box.setBackground(bg(PANEL,12));
        box.addView(label(s.name,17,INK,true));
        box.addView(label(detail,13,DIM,false));box.setFocusable(true);box.setOnClickListener(v->play(s));
        if(!builtIn)box.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("移除片源？").setMessage(s.name)
            .setNegativeButton("取消",null).setPositiveButton("移除",(a,b)->{items.remove(s);save();render();}).show();return true;});
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);list.addView(box,p);
    }
    private void play(Source s){
        try {
            if(s.web)startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(s.url)));
            else startActivity(new Intent(this,PlayerActivity.class).putExtra("title",s.name).putExtra("url",s.url).putExtra("live",s.category==0));
        } catch(ActivityNotFoundException e){notice("没有可打开此链接的应用。");}
    }
    private void addDialog(){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),0,dp(20),0);
        EditText name=new EditText(this);name.setSingleLine();name.setHint("名称");name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
        EditText url=new EditText(this);url.setSingleLine();url.setHint("https://…（HLS 或 MP4）");url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        form.addView(name);form.addView(url);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("添加到"+tabs[category]).setView(form).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(s->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String n=name.getText().toString().trim(),u=url.getText().toString().trim();
            if(n.isEmpty()){name.setError("请输入名称");return;}
            if(!Source.safeUrl(u)){url.setError("请输入有效的 HTTPS 地址");return;}
            int added=append(Collections.singletonList(new Source(n,u,category,false)));
            if(added==0){url.setError("链接已存在，或列表已满");return;}
            dialog.dismiss();render();
        }));dialog.show();
    }
    private int append(List<Source> entries){
        int count=0;Set<String> seen=new HashSet<>();for(Source s:items)seen.add(s.category+" "+s.url);
        for(Source s:entries){if(items.size()>=Source.MAX_ITEMS)break;if(seen.add(s.category+" "+s.url)){items.add(s);count++;}}
        save();return count;
    }
    private void pick(){
        importCategory=category;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);
        try {startActivityForResult(i,PICK);}catch(ActivityNotFoundException e){notice("设备没有文件选择器。");}
    }
    @Override protected void onActivityResult(int request,int result,Intent intent){
        super.onActivityResult(request,result,intent);
        if(request!=PICK || result!=RESULT_OK || intent==null || intent.getData()==null)return;
        Uri file=intent.getData();final int c=importCategory;
        io.submit(()->{
            try(InputStream in=getContentResolver().openInputStream(file)){
                if(in==null)throw new IOException("读不到文件");
                List<Source> list=Source.playlist(in,c);
                runOnUiThread(()->{if(isFinishing()||isDestroyed())return;int n=append(list); render();notice(n>0?"已导入 "+n+" 条":"没有可导入的新 HTTPS 链接");});
            }catch(IOException|SecurityException e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())notice("导入失败："+e.getMessage());});}
        });
    }
    private void notice(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
