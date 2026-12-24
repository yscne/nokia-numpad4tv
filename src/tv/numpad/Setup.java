package tv.numpad;
import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public class Setup extends Activity {
    TextView status;
    static int delay(Context context){
        return context.getSharedPreferences("typing",MODE_PRIVATE).getInt("delay",500);
    }
    void chooseDelay(Button button){
        int[] values={200,250,300,350,400,450,500,600,700,850,1000,1200};
        String[] labels=new String[values.length];
        int current=0;
        for(int i=0;i<values.length;i++){
            labels[i]=values[i]+" ms"+(values[i]==500?"   (default)":"");
            if(values[i]==delay(this))current=i;
        }
        new android.app.AlertDialog.Builder(this).setTitle("Pause between letters on the same key")
            .setSingleChoiceItems(labels,current,(dialog,i)->{
                getSharedPreferences("typing",MODE_PRIVATE).edit().putInt("delay",values[i]).apply();
                button.setText("Same-key delay   "+values[i]+" ms");
                dialog.dismiss();
            }).show();
    }
    public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(0xff101c32);
        int pad=(int)(40*getResources().getDisplayMetrics().density);
        page.setPadding(pad,0,pad,0);
        setContentView(page);
        TextView title=new TextView(this);
        title.setText("Nokia Numpad TV");
        title.setTextSize(32);
        title.setTextColor(0xff76f5cd);
        title.setGravity(Gravity.CENTER);
        page.addView(title);
        status=new TextView(this);
        status.setTextSize(17);
        status.setGravity(Gravity.CENTER);
        page.addView(status);
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        page.addView(row);
        Button enable=new Button(this), select=new Button(this);
        row.addView(enable);
        row.addView(select);
        enable.setText("1   Enable keyboard");
        select.setText("2   Choose keyboard");
        enable.setOnClickListener(v -> {
            try {startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));}
            catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
        });
        select.setOnClickListener(v -> ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        Button speed=new Button(this), practice=new Button(this);
        row.addView(speed);
        row.addView(practice);
        speed.setText("Same-key delay   "+delay(this)+" ms");
        speed.setOnClickListener(v->chooseDelay(speed));
        practice.setText("Test typing");
        TextView help=new TextView(this);
        help.setGravity(Gravity.CENTER);
        help.setTextSize(16);
        help.setText("In TV settings, enable Nokia Numpad TV and choose it as the current keyboard.\nTry 2 twice quickly for b, then pause and press 2 for a. Back closes the keyboard.");
        page.addView(help);
        EditText test=new EditText(this);
        test.setSingleLine();
        test.setHint("Practice here   •   Try typing ba");
        test.setMinEms(22);
        test.setSaveEnabled(false);
        test.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        test.setImeOptions(EditorInfo.IME_ACTION_DONE);
        page.addView(test,-2,-2);
        practice.setOnClickListener(v->{
            if(!active()){
                Toast.makeText(this,"Choose Nokia Numpad TV as the current keyboard first",Toast.LENGTH_SHORT).show();
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
                return;
            }
            test.requestFocus();
            test.post(()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(test,0));
        });
        enable.requestFocus();
    }
    public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus) updateStatus();
    }
    final android.database.ContentObserver observer=new android.database.ContentObserver(new android.os.Handler()){
        public void onChange(boolean changed){updateStatus();}
    };
    protected void onResume(){
        super.onResume();
        getContentResolver().registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),false,observer);
        updateStatus();
    }
    protected void onPause(){
        getContentResolver().unregisterContentObserver(observer);
        super.onPause();
    }
    boolean active(){
        String id=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
        return id!=null && new ComponentName(this,Keyboard.class).equals(ComponentName.unflattenFromString(id));
    }
    void updateStatus(){
        status.setText(active() ? "Ready to type" : "Set up your remote");
    }
}
