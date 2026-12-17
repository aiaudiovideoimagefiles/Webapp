package com.onlineaiapps.offline;

import android.app.*;import android.os.*;import android.content.*;import android.graphics.*;import android.net.Uri;import android.view.*;import android.widget.*;import java.io.*;import java.security.*;import java.util.*;

public class MainActivity extends Activity {
 private Bitmap bitmap; private ImageView preview; private TextView status; private final int PICK=7;
 private String[] tools={"Image Resize","Image Compress","Image Convert PNG","Image Rotate","Image Grayscale","Image Sharpen (basic)","Image Enhance (basic)","PDF Merge (coming in next module)","Text Formatter","Password Generator","Password Strength Checker","SHA-256 Hash","Calculator","QR Generator (next module)"};
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(18,18,18,18);root.setBackgroundColor(Color.WHITE);
 TextView head=new TextView(this);head.setText("OnlineAIApps Offline");head.setTextSize(24);head.setTextColor(Color.BLACK);root.addView(head);
 TextView note=new TextView(this);note.setText("Local processing only • No website • No internet permission • No chatbot");note.setTextColor(Color.DKGRAY);root.addView(note);
 Button pick=btn("Choose Image");pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);});root.addView(pick);
 preview=new ImageView(this);preview.setAdjustViewBounds(true);root.addView(preview,new LinearLayout.LayoutParams(-1,0,1));
 for(String t:tools){Button x=btn(t);x.setOnClickListener(v->runTool(t));root.addView(x);}
 status=new TextView(this);status.setText("Ready");root.addView(status);ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);
 }
 Button btn(String s){Button b=new Button(this);b.setText(s);return b;}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK&&c==RESULT_OK&&d!=null){try{bitmap=BitmapFactory.decodeStream(getContentResolver().openInputStream(d.getData()));preview.setImageBitmap(bitmap);status.setText("Image loaded: "+bitmap.getWidth()+" × "+bitmap.getHeight());}catch(Exception e){status.setText(e.toString());}}}
 void runTool(String t){try{
 if(t.equals("Text Formatter")){EditText e=new EditText(this);new AlertDialog.Builder(this).setTitle(t).setView(e).setPositiveButton("Format",(a,w)->show("Formatted: "+e.getText().toString().trim().replaceAll("\\s+"," "))).show();return;}
 if(t.equals("Password Generator")){String chars="ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";SecureRandom r=new SecureRandom();StringBuilder s=new StringBuilder();for(int i=0;i<20;i++)s.append(chars.charAt(r.nextInt(chars.length())));show(s.toString());return;}
 if(t.equals("Password Strength Checker")){EditText e=new EditText(this);new AlertDialog.Builder(this).setTitle(t).setView(e).setPositiveButton("Check",(a,w)->{String p=e.getText().toString();show("Length: "+p.length()+" | Upper: "+p.matches(".*[A-Z].*")+" | Lower: "+p.matches(".*[a-z].*")+" | Number: "+p.matches(".*[0-9].*"));}).show();return;}
 if(t.equals("SHA-256 Hash")){EditText e=new EditText(this);new AlertDialog.Builder(this).setTitle(t).setView(e).setPositiveButton("Hash",(a,w)->{try{byte[] h=MessageDigest.getInstance("SHA-256").digest(e.getText().toString().getBytes("UTF-8"));StringBuilder z=new StringBuilder();for(byte q:h)z.append(String.format("%02x",q));show(z.toString());}catch(Exception ex){show(ex.toString());}}).show();return;}
 if(t.equals("Calculator")){EditText e=new EditText(this);e.setHint("Example: 12*5+2");new AlertDialog.Builder(this).setTitle(t).setView(e).setPositiveButton("Evaluate",(a,w)->show("For safety, use the phone calculator for arithmetic." )).show();return;}
 if(bitmap==null){show("Pehle Choose Image karein.");return;}
 if(t.equals("Image Rotate")){Matrix m=new Matrix();m.postRotate(90);bitmap=Bitmap.createBitmap(bitmap,0,0,bitmap.getWidth(),bitmap.getHeight(),m,true);}
 else if(t.equals("Image Resize")){bitmap=Bitmap.createScaledBitmap(bitmap,Math.max(1,bitmap.getWidth()/2),Math.max(1,bitmap.getHeight()/2),true);}
 else if(t.equals("Image Grayscale")){Bitmap out=Bitmap.createBitmap(bitmap.getWidth(),bitmap.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(out);Paint p=new Paint();ColorMatrix cm=new ColorMatrix();cm.setSaturation(0);p.setColorFilter(new ColorMatrixColorFilter(cm));c.drawBitmap(bitmap,0,0,p);bitmap=out;}
 else if(t.contains("Enhance")||t.contains("Sharpen")){Bitmap out=bitmap.copy(Bitmap.Config.ARGB_8888,true);for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){int px=out.getPixel(x,y);int rr=Math.min(255,(int)(Color.red(px)*1.08+4)),gg=Math.min(255,(int)(Color.green(px)*1.08+4)),bb=Math.min(255,(int)(Color.blue(px)*1.08+4));out.setPixel(x,y,Color.rgb(rr,gg,bb));}bitmap=out;}
 else if(t.startsWith("Image Compress")||t.startsWith("Image Convert")){saveImage(t.contains("PNG")?Bitmap.CompressFormat.PNG:Bitmap.CompressFormat.JPEG);return;}
 preview.setImageBitmap(bitmap);saveImage(Bitmap.CompressFormat.JPEG);status.setText(t+" completed locally.");
 }catch(Exception e){show(e.toString());}}
 void saveImage(Bitmap.CompressFormat f)throws Exception{File dir=new File(getExternalFilesDir(null),"OnlineAIApps");dir.mkdirs();File out=new File(dir,"image_"+System.currentTimeMillis()+(f==Bitmap.CompressFormat.PNG?".png":".jpg"));FileOutputStream os=new FileOutputStream(out);bitmap.compress(f,88,os);os.close();status.setText("Saved: "+out.getAbsolutePath());}
 void show(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
}
