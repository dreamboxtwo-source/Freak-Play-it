package com.freak.playit;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.ViewGroup;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {
 private ExoPlayer player;
 private PlayerView video;
 private EditText url;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  LinearLayout root = new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setPadding(24,24,24,24);
  TextView title = new TextView(this);
  title.setText("Freak Play it · 0.1");
  title.setTextSize(24);
  root.addView(title);
  url = new EditText(this);
  url.setSingleLine(true);
  url.setHint("HTTPS Stream-URL");
  root.addView(url);
  Button play = new Button(this);
  play.setText("Abspielen");
  root.addView(play);
  video = new PlayerView(this);
  root.addView(video,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
  play.setOnClickListener(v -> {
   String address = url.getText().toString().trim();
   if (!address.startsWith("https://")) { url.setError("HTTPS-Adresse eingeben"); return; }
   if (player == null) { player = new ExoPlayer.Builder(this).build(); video.setPlayer(player); }
   player.setMediaItem(MediaItem.fromUri(address));
   player.prepare();
   player.play();
  });
  setContentView(root);
 }
 @Override protected void onStop() {
  super.onStop();
  if (player != null) { video.setPlayer(null); player.release(); player = null; }
 }
}
