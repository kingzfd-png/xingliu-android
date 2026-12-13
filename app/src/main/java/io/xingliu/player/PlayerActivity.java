package io.xingliu.player;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

public class PlayerActivity extends Activity {
    private VideoView video; private MediaController controller; private TextView status;
    private String url;
    private boolean live, loaded;
    private int position;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        url=getIntent().getStringExtra("url");live=getIntent().getBooleanExtra("live",false);
        if(!Source.safeUrl(url)){finish();return;}
        position=b==null?0:b.getInt("position",0);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.BLACK);
        Button back=new Button(this);back.setText("‹ 返回");back.setOnClickListener(v->finish());root.addView(back,-2,-2);
        TextView title=new TextView(this);title.setText(getIntent().getStringExtra("title"));title.setTextColor(Color.WHITE);title.setTextSize(19);title.setGravity(Gravity.CENTER);root.addView(title,-1,-2);
        FrameLayout area=new FrameLayout(this);
        video=new VideoView(this);area.addView(video,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        status=new TextView(this);status.setGravity(Gravity.CENTER);status.setTextColor(Color.WHITE);status.setPadding(20,20,20,20);status.setBackgroundColor(0xcc182033);
        area.addView(status,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));root.addView(area,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        controller=new MediaController(this);controller.setAnchorView(video);video.setMediaController(controller);
        video.setOnPreparedListener(p->{loaded=true;if(!live&&position>0)video.seekTo(position);status.setVisibility(View.GONE);video.start();});
        video.setOnErrorListener((p,a,e)->{loaded=false;showStatus("无法播放。请检查链接、权限或网络，点此重试。",true);return true;});
        video.setOnCompletionListener(p->{position=0;showStatus(live?"直播已结束，点此重连":"播放结束，点此重播",true);});
    }
    @Override protected void onStart(){super.onStart();if(video!=null)load();}
    private void load(){
        loaded=false;showStatus("正在加载…",false);
        try{video.setVideoURI(Uri.parse(url));video.requestFocus();video.start();}
        catch(RuntimeException e){showStatus("无法打开此视频，点此重试。",true);}
    }
    private void showStatus(String s,boolean retry){status.setText(s);status.setVisibility(View.VISIBLE);status.setOnClickListener(retry?v->load():null);}
    private void capture(){if(video!=null && loaded && !live)position=Math.max(0,video.getCurrentPosition());}
    @Override protected void onStop(){capture();if(controller!=null)controller.hide();if(video!=null)video.stopPlayback();loaded=false;super.onStop();}
    @Override protected void onSaveInstanceState(Bundle b){capture();b.putInt("position",position);super.onSaveInstanceState(b);}
}
