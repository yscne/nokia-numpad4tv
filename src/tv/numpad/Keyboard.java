package tv.numpad;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

public class Keyboard extends InputMethodService {
    final Handler timer=new Handler();
    final Runnable timeout=this::finish;
    static volatile Dictionary dictionary;
    final String[] modes={"abc","ABC","123","T9"};
    final int[] digits={1,2,3,-1,4,5,6,-1,7,8,9,-1,-1,0,-1,-1,-1,-1,-1,-1};
    final TextView[] tiles=new TextView[20];
    final Set<Integer> held=new HashSet<>();
    TextView header;
    int mode, selected, previous=-1, index;
    String code="";
    boolean secret;
    String action;
    boolean loading, wantPrediction;

    public boolean onEvaluateFullscreenMode(){return false;}
    public boolean onEvaluateInputViewShown(){return true;}
    public void onStartInput(EditorInfo info,boolean restarting){
        super.onStartInput(info,restarting);
        reset();
        wantPrediction=false;
        int type=info.inputType & InputType.TYPE_MASK_CLASS;
        int variant=info.inputType & InputType.TYPE_MASK_VARIATION;
        secret=variant==128 || variant==144 || variant==224 || (type==2 && variant==16);
        mode=(type==InputType.TYPE_CLASS_NUMBER || type==InputType.TYPE_CLASS_PHONE || type==InputType.TYPE_CLASS_DATETIME)?2:0;
        selected=15;
        int id=info.imeOptions & EditorInfo.IME_MASK_ACTION;
        action=id==3?"Search":id==5?"Next":id==4?"Send":id==2?"Go":id==6?"Done":"Enter";
        draw();
    }
    public void onFinishInputView(boolean ending){finish(); super.onFinishInputView(ending);}
    public void onFinishInput(){reset(); held.clear(); super.onFinishInput();}
    void reset(){
        timer.removeCallbacks(timeout);
        previous=-1; index=0; code="";
    }
    void finish(){
        InputConnection ic=getCurrentInputConnection();
        if(ic!=null && (previous>=0 || !code.isEmpty()))ic.finishComposingText();
        reset(); draw();
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    public View onCreateInputView(){
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xff101c32);
        panel.setPadding(dp(36),0,dp(36),dp(8));
        header=new TextView(this);
        header.setGravity(Gravity.CENTER);
        header.setTextColor(0xff76f5cd);
        header.setTextSize(16);
        panel.addView(header,-1,dp(34));
        for(int r=0;r<5;r++){
            LinearLayout row=new LinearLayout(this);
            panel.addView(row,-1,dp(41));
            for(int c=0;c<4;c++){
                final int n=r*4+c;
                TextView t=tiles[n]=new TextView(this);
                t.setGravity(Gravity.CENTER);
                t.setTextSize(17);
                t.setOnClickListener(v->{selected=n; press(n);});
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);
                p.setMargins(dp(3),dp(2),dp(3),dp(2));
                row.addView(t,p);
            }
        }
        draw();
        return panel;
    }
    void draw(){
        if(header==null)return;
        String hint=mode==3?"0 accepts + space    •    Next word cycles choices":"0 space    •    Arrows move    •    OK selects";
        if(!code.isEmpty()){
            List<String> options=dictionary.match(code);
            hint=code+"     "+options.get(index)+"     "+(index+1)+" / "+options.size();
        }
        if(mode<2)hint=Setup.delay(this)+" ms     •     "+hint;
        header.setText("NOKIA NUMPAD TV     /     "+modes[mode]+"         "+hint);
        String[] labels={"","","","Delete","","","","Mode  ›","","","",mode==3?"Next word":"Case","← Cursor","","Cursor →",action,"Select all","Copy","Cut","Paste"};
        for(int i=0;i<20;i++){
            int d=digits[i];
            String s=labels[i];
            if(d>=0){
                String letters=Dictionary.keys[d];
                letters=letters.substring(0,letters.length()-1);
                if(mode!=0)letters=letters.toUpperCase(Locale.US);
                s=d+(mode==2?"":d==0?"   Space":"   "+letters);
            }
            TextView t=tiles[i];
            t.setText(s);
            GradientDrawable bg=new GradientDrawable();
            bg.setCornerRadius(dp(8));
            bg.setColor(i==selected?0xff76f5cd:d>=0 && d==previous?0xff236a65:d<0?0xff354667:0xff21314c);
            t.setBackground(bg);
            t.setTextColor(i==selected?0xff101c32:0xffffffff);
        }
    }
    void predict(InputConnection ic){
        ic.setComposingText(dictionary.match(code).get(index),1);
        draw();
    }
    void digit(int d){
        wantPrediction=false;
        InputConnection ic=getCurrentInputConnection();
        if(ic==null)return;
        if(mode==2 || d==0){
            finish(); ic.commitText(mode==2?String.valueOf(d):" ",1); return;
        }
        if(mode==3 && d>=2){
            if(previous>=0)finish();
            code+=d; index=0; predict(ic); return;
        }
        if(previous!=d)finish();
        String chars=Dictionary.keys[d];
        if(previous==d)index=(index+1)%chars.length();
        previous=d;
        String letter=chars.substring(index,index+1);
        ic.setComposingText(mode==1?letter.toUpperCase(Locale.US):letter,1);
        timer.removeCallbacks(timeout);
        timer.postDelayed(timeout,Setup.delay(this));
        draw();
    }
    void clipboard(InputConnection ic,int n){
        if(n==19){
            ClipboardManager manager=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            ClipData clip=manager.getPrimaryClip();
            CharSequence text=clip==null || clip.getItemCount()==0?null:clip.getItemAt(0).getText();
            if(text==null || text.length()==0)notice("No text on the clipboard");
            else ic.commitText(text.toString(),1);
            return;
        }
        if(n!=16){
            if(secret){notice("Copy and cut are unavailable in password fields");return;}
            CharSequence selection=ic.getSelectedText(0);
            if(selection==null || selection.length()==0){notice("Select text first");return;}
        }
        int command=n==16?android.R.id.selectAll:n==17?android.R.id.copy:android.R.id.cut;
        if(!ic.performContextMenuAction(command))notice("This field does not support that action");
    }
    void notice(String message){
        Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
    }
    void press(int n){
        InputConnection ic=getCurrentInputConnection();
        if(ic==null)return;
        if(digits[n]>=0){digit(digits[n]);return;}
        if(n==3){
            if(!code.isEmpty()){
                code=code.substring(0,code.length()-1); index=0;
                if(!code.isEmpty()){predict(ic);return;}
                ic.commitText("",1);
            }else if(previous>=0)ic.commitText("",1);
            else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
            reset();
        }else if(n==11 && mode==3){
            if(!code.isEmpty()){
                index=(index+1)%dictionary.match(code).size(); predict(ic);
            }
        }else{
            finish();
            if(n>=16){clipboard(ic,n);}
            else if(n==7){
                wantPrediction=false;
                mode=(mode+1)%(secret?3:4);
                if(mode==3 && dictionary==null){
                    mode=0;
                    Toast.makeText(this,"Loading English words…",Toast.LENGTH_SHORT).show();
                    wantPrediction=true;
                    if(loading)return;
                    loading=true;
                    new Thread(()->{
                        try{dictionary=new Dictionary(getAssets().open("words"));
                            timer.post(()->{loading=false;if(wantPrediction && isInputViewShown() && !secret && mode==0 && previous<0){mode=3;draw();}});
                        }catch(Exception e){timer.post(()->loading=false);android.util.Log.e("NokiaNumpadTV","Dictionary unavailable",e);}
                    }).start();
                }
            }else if(n==11)mode=mode==0?1:0;
            else if(n==15){
                if(!sendDefaultEditorAction(true))sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
                if((getCurrentInputEditorInfo().imeOptions & EditorInfo.IME_MASK_ACTION)==6)requestHideSelf(0);
            }else sendDownUpKeyEvents(n==12?21:22);
        }
        draw();
    }
    public boolean onKeyDown(int k,KeyEvent e){
        if(!isInputViewShown())return super.onKeyDown(k,e);
        int d=k>=7 && k<=16?k-7:k>=144 && k<=153?k-144:-1;
        if(d>=0){if(e.getRepeatCount()==0)digit(d);}
        else if(k>=19 && k<=22){
            if(k==19 || k==20)selected=(selected+(k==19?16:4))%20;
            else selected=selected/4*4+(selected+(k==21?3:1))%4;
            draw();
        }else if(k==23 || k==66 || k==160){if(e.getRepeatCount()==0)press(selected);}
        else if(k==67)press(3);
        else if(k==17)press(7);
        else if(k==18)press(11);
        else return super.onKeyDown(k,e);
        held.add(k); return true;
    }
    public boolean onKeyUp(int k,KeyEvent e){return held.remove(k)||super.onKeyUp(k,e);}
}
