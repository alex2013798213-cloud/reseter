package com.example.a17reset;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private DevicePolicyManager dpm;
    private ComponentName admin;
    private TextView status;
    private Button activateButton;
    private Button resetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        admin = new ComponentName(this, ResetAdminReceiver.class);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("A17 초기화");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView warn = new TextView(this);
        warn.setText("\n이 폰의 모든 데이터(앱, 사진, 계정, 내부 저장소)가 삭제됩니다.\n"
                + "백업을 먼저 하세요. 삭제 후에는 되돌릴 수 없습니다.\n");
        warn.setGravity(Gravity.CENTER);
        root.addView(warn);

        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        activateButton = new Button(this);
        activateButton.setText("1. 기기 관리자 권한 켜기");
        activateButton.setOnClickListener(v -> {
            Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
            i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "초기화 기능을 사용하려면 이 권한이 필요합니다.");
            startActivity(i);
        });
        root.addView(activateButton);

        resetButton = new Button(this);
        resetButton.setText("2. 공장 초기화 실행");
        resetButton.setOnClickListener(v -> confirmAndWipe());
        root.addView(resetButton);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean active = dpm.isAdminActive(admin);
        status.setText(active ? "기기 관리자: 켜짐" : "기기 관리자: 꺼짐");
        activateButton.setEnabled(!active);
        resetButton.setEnabled(active);
    }

    private void confirmAndWipe() {
        EditText input = new EditText(this);
        input.setHint("RESET");
        new AlertDialog.Builder(this)
                .setTitle("정말 초기화할까요?")
                .setMessage("계속하려면 RESET 을 입력하세요.\n입력 즉시 모든 데이터가 삭제되고 재부팅됩니다.")
                .setView(input)
                .setNegativeButton("취소", null)
                .setPositiveButton("초기화", (d, w) -> {
                    if (!"RESET".equals(input.getText().toString().trim())) {
                        Toast.makeText(this, "취소되었습니다.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        dpm.wipeData(DevicePolicyManager.WIPE_EXTERNAL_STORAGE);
                    } catch (SecurityException e) {
                        Toast.makeText(this, "권한 오류: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}
