package com.onlineaiapps.offline;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 101;
    private static final int SAVE_IMAGE = 102;
    private static final int SAVE_TEXT = 103;
    private static final int PICK_SAVED = 104;

    private Bitmap image;
    private ImageView preview;
    private TextView status;
    private Bitmap pendingImage;
    private String pendingText;
    private String pendingMime = "image/jpeg";
    private String pendingName = "OnlineAIApps-output.jpg";
    private int pendingQuality = 92;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        root.setBackgroundColor(Color.rgb(247, 249, 252));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("OnlineAIApps Offline");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(25, 45, 75));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(5));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Offline tools • No website • No account • Files stay on your device");
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextSize(12);
        root.addView(subtitle);

        addButton(root, "Choose Image", v -> chooseImage());
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(210));
        pp.setMargins(0, dp(10), 0, dp(10));
        root.addView(preview, pp);

        section(root, "IMAGE TOOLS");
        addButton(root, "Resize Image (set width & height)", v -> imageResize());
        addButton(root, "Compress Image (choose quality)", v -> compressOptions());
        addButton(root, "Convert Image to PNG", v -> saveImage(Bitmap.CompressFormat.PNG, 100, "converted.png"));
        addButton(root, "Rotate Image (choose angle)", v -> rotateOptions());
        addButton(root, "Grayscale Image", v -> grayscaleImage());
        addButton(root, "Sharpen Image (basic)", v -> adjustImage(true));
        addButton(root, "Enhance Image (choose strength)", v -> enhanceOptions());
        addButton(root, "Save / Export Image (choose storage location)", v -> exportOptions());

        section(root, "TEXT & SECURITY TOOLS");
        addButton(root, "Text Formatter", v -> textFormatter());
        addButton(root, "Password Generator", v -> passwordGenerator());
        addButton(root, "Password Strength Checker", v -> passwordChecker());
        addButton(root, "SHA-256 Hash Generator", v -> hashGenerator());
        addButton(root, "Text Case Converter", v -> caseConverter());
        addButton(root, "Remove Extra Spaces", v -> removeSpaces());
        addButton(root, "Word & Character Counter", v -> wordCounter());
        addButton(root, "Calculator", v -> calculator());

        section(root, "YOUR FILES");
        addButton(root, "Open / View a Saved File", v -> openSavedFile());

        status = new TextView(this);
        status.setText("Ready. Choose an image or select a tool.");
        status.setTextColor(Color.rgb(50, 75, 100));
        status.setPadding(dp(5), dp(12), dp(5), dp(5));
        root.addView(status);
        setContentView(scroll);
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private void section(LinearLayout root, String text) {
        TextView t = new TextView(this); t.setText(text); t.setTextSize(13); t.setTextColor(Color.rgb(25, 100, 150));
        t.setPadding(dp(4), dp(18), dp(4), dp(5)); root.addView(t);
    }
    private void addButton(LinearLayout root, String text, View.OnClickListener listener) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false); b.setOnClickListener(listener);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, dp(3), 0, dp(3)); root.addView(b, p);
    }
    private void setStatus(String s) { if (status != null) status.setText(s); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private void chooseImage() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, PICK_IMAGE);
    }
    private void openSavedFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, PICK_SAVED);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (request == PICK_IMAGE) {
                try (InputStream in = getContentResolver().openInputStream(uri)) { image = BitmapFactory.decodeStream(in); }
                if (image == null) throw new Exception("Unsupported or invalid image.");
                preview.setImageBitmap(image);
                setStatus("Image loaded: " + image.getWidth() + " × " + image.getHeight());
            } else if (request == PICK_SAVED) {
                Intent view = new Intent(Intent.ACTION_VIEW); view.setDataAndType(uri, getContentResolver().getType(uri));
                view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { startActivity(view); } catch (Exception e) { toast("No app found to open this file."); }
            } else if (request == SAVE_IMAGE) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null || pendingImage == null) throw new Exception("Could not save file.");
                    pendingImage.compress(pendingMime.equals("image/png") ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, pendingQuality, out);
                }
                setStatus("Saved successfully: " + uri);
                toast("Image saved successfully."); pendingImage = null;
            } else if (request == SAVE_TEXT) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new Exception("Could not save file.");
                    out.write((pendingText == null ? "" : pendingText).getBytes("UTF-8"));
                }
                setStatus("Saved successfully: " + uri); toast("Text file saved."); pendingText = null;
            }
        } catch (Exception e) { setStatus("Error: " + e.getMessage()); }
    }

    private boolean needImage() { if (image == null) { toast("Pehle Choose Image karein."); return false; } return true; }
    private void rotateImage() {
        if (!needImage()) return; Matrix m = new Matrix(); m.postRotate(90);
        image = Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), m, true); preview.setImageBitmap(image); setStatus("Image rotated. Save it to keep the changes.");
    }
    private void imageResize() {
        if (!needImage()) return;
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12), dp(4), dp(12), 0);
        EditText width = editor("Width in pixels (current: " + image.getWidth() + ")", false);
        EditText height = editor("Height in pixels (current: " + image.getHeight() + ")", false);
        width.setInputType(2); height.setInputType(2);
        width.setText(String.valueOf(Math.max(1, image.getWidth()/2))); height.setText(String.valueOf(Math.max(1, image.getHeight()/2)));
        box.addView(width); box.addView(height);
        new AlertDialog.Builder(this).setTitle("Resize Image — dimensions in pixels").setView(box)
            .setNegativeButton("Cancel", null).setPositiveButton("Resize", (d,w) -> {
                try { int nw=Integer.parseInt(width.getText().toString().trim()); int nh=Integer.parseInt(height.getText().toString().trim());
                    if(nw<1||nh<1||nw>12000||nh>12000) throw new IllegalArgumentException();
                    image=Bitmap.createScaledBitmap(image,nw,nh,true); preview.setImageBitmap(image);
                    setStatus("Resized to "+nw+" × "+nh+". Use Save / Export to choose where to store it.");
                } catch(Exception ex) { toast("Enter valid dimensions from 1 to 12000 pixels."); }
            }).show();
    }

    private void compressOptions() {
        if (!needImage()) return;
        EditText q=editor("JPEG quality 1–100 (recommended 70)",false); q.setInputType(2); q.setText("70");
        new AlertDialog.Builder(this).setTitle("Compress Image Options").setMessage("Choose JPEG quality. Lower quality usually creates a smaller file.").setView(q)
            .setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->{try{int quality=Integer.parseInt(q.getText().toString());if(quality<1||quality>100)throw new Exception();saveImage(Bitmap.CompressFormat.JPEG,quality,"compressed-image.jpg");}catch(Exception ex){toast("Quality must be between 1 and 100.");}}).show();
    }

    private void rotateOptions() {
        if (!needImage()) return;
        final String[] angles={"90° clockwise","180°","270° clockwise","90° counter-clockwise"};
        new AlertDialog.Builder(this).setTitle("Choose rotation angle").setItems(angles,(d,which)->{
            int angle=which==0?90:which==1?180:which==2?270:-90; Matrix m=new Matrix();m.postRotate(angle);
            image=Bitmap.createBitmap(image,0,0,image.getWidth(),image.getHeight(),m,true);preview.setImageBitmap(image);
            setStatus("Image rotated "+angles[which]+". Use Save / Export to choose storage location.");
        }).show();
    }

    private void enhanceOptions() {
        if (!needImage()) return;
        EditText amount=editor("Brightness increase in percent (0–100)",false);amount.setInputType(2);amount.setText("12");
        new AlertDialog.Builder(this).setTitle("Basic Enhancement Options").setMessage("Offline brightness adjustment; this is not neural-network AI.").setView(amount)
            .setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->{try{int n=Integer.parseInt(amount.getText().toString());if(n<0||n>100)throw new Exception();applyBrightness(n);}catch(Exception ex){toast("Enter a value from 0 to 100.");}}).show();
    }
    private void applyBrightness(int percent) {
        if(!needImage())return; Bitmap out=image.copy(Bitmap.Config.ARGB_8888,true);int w=out.getWidth(),h=out.getHeight();int[] px=new int[w*h];out.getPixels(px,0,w,0,0,w,h);
        for(int i=0;i<px.length;i++){int c=px[i];px[i]=Color.argb(Color.alpha(c),clamp((int)(Color.red(c)*(1+percent/100.0))),clamp((int)(Color.green(c)*(1+percent/100.0))),clamp((int)(Color.blue(c)*(1+percent/100.0))));}
        out.setPixels(px,0,w,0,0,w,h);image=out;preview.setImageBitmap(image);setStatus("Brightness increased by "+percent+"%. Use Save / Export to choose storage location.");
    }

    private void exportOptions() {
        if(!needImage())return;
        final String[] formats={"JPEG (choose quality)","PNG (lossless)"};
        new AlertDialog.Builder(this).setTitle("Export Image").setItems(formats,(d,which)->{
            if(which==0)compressOptions();else saveImage(Bitmap.CompressFormat.PNG,100,"exported-image.png");
        }).show();
    }
    private void grayscaleImage() {
        if (!needImage()) return; Bitmap out = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); ColorMatrix cm = new ColorMatrix(); cm.setSaturation(0); p.setColorFilter(new ColorMatrixColorFilter(cm)); c.drawBitmap(image, 0, 0, p);
        image = out; preview.setImageBitmap(image); setStatus("Grayscale applied. Save it to keep the changes.");
    }
    private void adjustImage(boolean sharpen) {
        if (!needImage()) return;
        Bitmap out = image.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth(), h = out.getHeight();
        if (sharpen && w > 2 && h > 2) {
            int[] src = new int[w*h]; image.getPixels(src, 0, w, 0, 0, w, h); int[] dst = src.clone();
            for (int y=1;y<h-1;y++) for(int x=1;x<w-1;x++) {
                int i=y*w+x; int center=src[i];
                int r=clamp(5*Color.red(center)-Color.red(src[i-1])-Color.red(src[i+1])-Color.red(src[i-w])-Color.red(src[i+w]));
                int g=clamp(5*Color.green(center)-Color.green(src[i-1])-Color.green(src[i+1])-Color.green(src[i-w])-Color.green(src[i+w]));
                int b=clamp(5*Color.blue(center)-Color.blue(src[i-1])-Color.blue(src[i+1])-Color.blue(src[i-w])-Color.blue(src[i+w]));
                dst[i]=Color.rgb(r,g,b);
            }
            out.setPixels(dst,0,w,0,0,w,h);
        } else {
            int[] px=new int[w*h]; out.getPixels(px,0,w,0,0,w,h);
            for(int i=0;i<px.length;i++){int c=px[i]; px[i]=Color.argb(Color.alpha(c),clamp((int)(Color.red(c)*1.12+5)),clamp((int)(Color.green(c)*1.12+5)),clamp((int)(Color.blue(c)*1.12+5)));}
            out.setPixels(px,0,w,0,0,w,h);
        }
        image=out; preview.setImageBitmap(image); setStatus((sharpen?"Basic sharpening":"Basic brightness/contrast enhancement")+" applied. This is not neural-network AI. Save to keep it.");
    }
    private int clamp(int x) { return Math.max(0, Math.min(255,x)); }
    private void saveImage(Bitmap.CompressFormat format, int quality, String name) {
        if (!needImage()) return;
        pendingQuality = quality;
        pendingImage = image; pendingMime = format == Bitmap.CompressFormat.PNG ? "image/png" : "image/jpeg";
        pendingName = name;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType(pendingMime); i.putExtra(Intent.EXTRA_TITLE, name);
        setStatus("Choose a folder or storage location in the Android Save dialog.");
        startActivityForResult(i, SAVE_IMAGE);
    }
    private void saveText(String text, String name) {
        pendingText=text; Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TITLE,name); setStatus("Choose a folder or storage location in the Android Save dialog."); startActivityForResult(i,SAVE_TEXT);
    }
    private EditText editor(String hint, boolean multi) {
        EditText e=new EditText(this); e.setHint(hint); if(multi){e.setMinLines(4);e.setGravity(Gravity.TOP|Gravity.START);} return e;
    }
    private void textFormatter() {
        EditText e=editor("Paste or type text",true);
        new AlertDialog.Builder(this).setTitle("Text Formatter").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Format & Save",(d,w)->{
            String result=e.getText().toString().trim().replaceAll("[\\t ]+"," ").replaceAll("\\n{3,}","\n\n"); showTextResult("Formatted Text",result,"formatted-text.txt");
        }).setNeutralButton("Show",(d,w)->showMessage(e.getText().toString().trim().replaceAll("[\\t ]+"," "))).show();
    }
    private void showTextResult(String title,String value,String filename) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(value).setPositiveButton("Save TXT",(d,w)->saveText(value,filename)).setNegativeButton("Close",null).show();
    }
    private void passwordGenerator() {
        String chars="ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*"; SecureRandom random=new SecureRandom(); StringBuilder s=new StringBuilder();
        for(int i=0;i<20;i++) s.append(chars.charAt(random.nextInt(chars.length())));
        showTextResult("Generated 20-character password",s.toString(),"generated-password.txt");
    }
    private void passwordChecker() {
        EditText e=editor("Enter password",false); e.setInputType(129);
        new AlertDialog.Builder(this).setTitle("Password Strength Checker").setView(e).setPositiveButton("Check",(d,w)->{
            String p=e.getText().toString(); int score=0; if(p.length()>=12)score++; if(p.matches(".*[a-z].*"))score++; if(p.matches(".*[A-Z].*"))score++; if(p.matches(".*[0-9].*"))score++; if(p.matches(".*[^A-Za-z0-9].*"))score++;
            String level=score<=2?"Weak":score<=3?"Medium":"Strong"; showMessage("Length: "+p.length()+"\nStrength: "+level+"\nLowercase: "+p.matches(".*[a-z].*")+"\nUppercase: "+p.matches(".*[A-Z].*")+"\nNumbers: "+p.matches(".*[0-9].*")+"\nSymbols: "+p.matches(".*[^A-Za-z0-9].*"));
        }).setNegativeButton("Cancel",null).show();
    }
    private void hashGenerator() {
        EditText e=editor("Enter text to hash",true);
        new AlertDialog.Builder(this).setTitle("SHA-256 Hash").setView(e).setPositiveButton("Generate",(d,w)->{try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(e.getText().toString().getBytes("UTF-8"));StringBuilder hex=new StringBuilder();for(byte b:bytes)hex.append(String.format(Locale.US,"%02x",b));showTextResult("SHA-256",hex.toString(),"sha256.txt");}catch(Exception ex){showMessage(ex.toString());}}).setNegativeButton("Cancel",null).show();
    }
    private void caseConverter() {
        EditText e=editor("Enter text",true);
        new AlertDialog.Builder(this).setTitle("Text Case Converter").setView(e).setPositiveButton("UPPERCASE",(d,w)->showTextResult("Uppercase",e.getText().toString().toUpperCase(Locale.ROOT),"uppercase.txt")).setNeutralButton("lowercase",(d,w)->showTextResult("Lowercase",e.getText().toString().toLowerCase(Locale.ROOT),"lowercase.txt")).setNegativeButton("Cancel",null).show();
    }
    private void removeSpaces() {
        EditText e=editor("Enter text",true);
        new AlertDialog.Builder(this).setTitle("Remove Extra Spaces").setView(e).setPositiveButton("Process",(d,w)->{String s=e.getText().toString().replaceAll("[\\t ]+"," ").replaceAll(" *\\n *","\n").trim();showTextResult("Clean Text",s,"clean-text.txt");}).setNegativeButton("Cancel",null).show();
    }
    private void wordCounter() {
        EditText e=editor("Enter text",true);
        new AlertDialog.Builder(this).setTitle("Word & Character Counter").setView(e).setPositiveButton("Count",(d,w)->{String s=e.getText().toString();int words=s.trim().isEmpty()?0:s.trim().split("\\s+").length;showMessage("Words: "+words+"\nCharacters (with spaces): "+s.length()+"\nCharacters (without spaces): "+s.replaceAll("\\s","").length()+"\nLines: "+(s.isEmpty()?0:s.split("\\n",-1).length));}).setNegativeButton("Cancel",null).show();
    }
    private void calculator() {
        EditText e=editor("Example: (12+5)*3/2",false);
        new AlertDialog.Builder(this).setTitle("Calculator").setView(e).setPositiveButton("Calculate",(d,w)->{try{double v=new ExpressionParser(e.getText().toString()).parse();showMessage("Result: "+v);}catch(Exception ex){showMessage("Invalid expression. Use numbers, + - * / and parentheses.");}}).setNegativeButton("Cancel",null).show();
    }
    private void showMessage(String s) { new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show(); }

    // Small arithmetic parser; no script evaluation or network access.
    private static class ExpressionParser {
        private final String s; private int p=0;
        ExpressionParser(String s){this.s=s;}
        double parse(){double v=expr();ws();if(p!=s.length())throw new IllegalArgumentException();return v;}
        void ws(){while(p<s.length()&&Character.isWhitespace(s.charAt(p)))p++;}
        boolean eat(char c){ws();if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
        double expr(){double v=term();while(true){if(eat('+'))v+=term();else if(eat('-'))v-=term();else return v;}}
        double term(){double v=factor();while(true){if(eat('*'))v*=factor();else if(eat('/')){double d=factor();if(d==0)throw new ArithmeticException();v/=d;}else return v;}}
        double factor(){ws();if(eat('+'))return factor();if(eat('-'))return -factor();if(eat('(')){double v=expr();if(!eat(')'))throw new IllegalArgumentException();return v;}int start=p;while(p<s.length()&&(Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;if(start==p)throw new IllegalArgumentException();return Double.parseDouble(s.substring(start,p));}
    }
}
