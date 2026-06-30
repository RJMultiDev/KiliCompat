package rj.kilicompat.activity;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import rj.kilicompat.R;
import rj.kilicompat.activity.base.InstanceActivity;

/** 崩溃显示页 */
public class CatchActivity extends InstanceActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catch);

        String msg = getIntent().getStringExtra("msg");
        String stack = getIntent().getStringExtra("stack");
        if (msg == null) msg = "";
        if (stack == null) stack = "";

        TextView tvMsg = (TextView) findViewById(R.id.tv_crash_msg);
        TextView tvStack = (TextView) findViewById(R.id.tv_crash_stack);
        if (tvMsg != null) tvMsg.setText(msg);
        if (tvStack != null) tvStack.setText(stack);

        final String msg2 = msg;
        final String stack2 = stack;
        setOnClick(R.id.btn_copy, new View.OnClickListener() {
            @Override public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("kilicompat-crash",
                            (msg2 == null ? "" : msg2) + "\n\n" + (stack2 == null ? "" : stack2)));
                }
            }
        });
        setOnClick(R.id.btn_restart, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent i = new Intent(CatchActivity.this, MenuActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();
            }
        });
        setOnClick(R.id.btn_exit, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
    }
}
