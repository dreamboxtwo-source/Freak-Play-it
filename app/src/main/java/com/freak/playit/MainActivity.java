package com.freak.playit;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import android.text.*;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;
public class MainActivity extends Activity {
 private ExoPlayer player;
 private PlayerView video;
 private EditText url,search;
 private ArrayAdapter<String> adapter;
 private final ArrayList<Channel> channels=new ArrayList<>(),visible=new ArrayList<>();
 private final HashSet<String> favorites=new HashSet<>();
 private boolean onlyFavorites;
 private Channel selected;
 private int generation;
 static class Channel {String name,url;Channel(String n,String u){name=n;url=u;}}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,16,16,16);
 TextView title=new TextView(this);title.setText("Freak Play it · 0.1");title.setTextSize(24);root.addView(title);
 url=new EditText(this);url.setSingleLine(true);url.setHint("HTTPS Stream- oder M3U-URL");root.addView(url);
 LinearLayout row=new LinearLayout(this);root.addView(row);
 button(row,"Abspielen",()->play(url.getText().toString().trim()));
 button(row,"M3U URL",()->importUrl());
 button(row,"M3U Datei",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 LinearLayout actions=new LinearLayout(this);root.addView(actions);
 button(actions,"Favoriten",()->{onlyFavorites=!onlyFavorites;refresh();});
 button(actions,"★ Merken",()->{if(selected==null)return;if(!favorites.add(selected.url))favorites.remove(selected.url);save();refresh();});
 search=new EditText(this);search.setSingleLine(true);search.setHint("Sender suchen");root.addView(search);
 LinearLayout content=new LinearLayout(this);root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
 ListView list=new ListView(this);adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,new ArrayList<String>());list.setAdapter(adapter);
 content.addView(list,new LinearLayout.LayoutParams(0,-1,1));video=new PlayerView(this);content.addView(video,new LinearLayout.LayoutParams(0,-1,2));
 list.setOnItemClickListener((p,v,pos,id)->{selected=visible.get(pos);play(selected.url);});
 search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh();}public void afterTextChanged(Editable e){}});
 setContentView(root);load();refresh();
 }
 private void button(LinearLayout row,String label,Runnable action){Button b=new Button(this);b.setText(label);row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->action.run());}
 private void play(String address){if(!address.startsWith("https://")){toast("Nur HTTPS-Adressen werden unterstützt");return;}if(player==null){player=new ExoPlayer.Builder(this).build();video.setPlayer(player);}player.setMediaItem(MediaItem.fromUri(address));player.prepare();player.play();}
 private void importUrl(){String address=url.getText().toString().trim();if(!address.startsWith("https://")){toast("HTTPS-Adresse eingeben");return;}final int token=++generation;new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(20000);try(InputStream in=c.getInputStream()){accept(parse(in),token);}finally{c.disconnect();}}catch(Exception e){runOnUiThread(()->toast("M3U konnte nicht geladen werden"));}}).start();}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=1||result!=RESULT_OK||data==null||data.getData()==null)return;final int token=++generation;new Thread(()->{try(InputStream in=getContentResolver().openInputStream(data.getData())){accept(parse(in),token);}catch(Exception e){runOnUiThread(()->toast("Datei konnte nicht gelesen werden"));}}).start();}
 private ArrayList<Channel> parse(InputStream in)throws IOException{ArrayList<Channel> out=new ArrayList<>();String name=null,line;int count=0;try(BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))){while((line=r.readLine())!=null){if(++count>300000)throw new IOException("Playlist too large");line=line.trim();if(line.startsWith("#EXTINF:")){int comma=line.indexOf(',');name=comma>=0?line.substring(comma+1).trim():null;}else if(line.startsWith("https://")){out.add(new Channel(name==null||name.isEmpty()?"Sender "+(out.size()+1):name,line));name=null;}}}return out;}
 private void accept(ArrayList<Channel> items,int token){runOnUiThread(()->{if(isDestroyed()||token!=generation)return;if(items.isEmpty()){toast("Keine HTTPS-Sender gefunden");return;}channels.clear();channels.addAll(items);selected=null;onlyFavorites=false;save();refresh();toast(items.size()+" Sender geladen");});}
 private void refresh(){visible.clear();adapter.setNotifyOnChange(false);adapter.clear();String q=search.getText().toString().toLowerCase(Locale.ROOT);for(Channel c:channels){boolean f=favorites.contains(c.url);if((!onlyFavorites||f)&&c.name.toLowerCase(Locale.ROOT).contains(q)){visible.add(c);adapter.add((f?"★ ":"")+c.name);}}adapter.notifyDataSetChanged();}
 private void save(){try{JSONArray a=new JSONArray();for(Channel c:channels){JSONObject o=new JSONObject();o.put("name",c.name);o.put("url",c.url);a.put(o);}getSharedPreferences("channels",0).edit().putString("list",a.toString()).putStringSet("favorites",new HashSet<>(favorites)).apply();}catch(JSONException e){toast("Speichern fehlgeschlagen");}}
 private void load(){android.content.SharedPreferences p=getSharedPreferences("channels",0);favorites.addAll(p.getStringSet("favorites",Collections.emptySet()));try{JSONArray a=new JSONArray(p.getString("list","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);channels.add(new Channel(o.getString("name"),o.getString("url")));}}catch(JSONException e){toast("Gespeicherte Liste ungültig");}}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 @Override protected void onStop(){super.onStop();if(player!=null){video.setPlayer(null);player.release();player=null;}}
}
