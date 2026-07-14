package com.example.financeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private TextInputLayout tilPassword;
    private CheckBox cbRemember;
    private Button btnLogin;
    private TextView tvRegister;
    private ImageView ivTogglePwd;
    private boolean pwdVisible = false;

    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userDao = new UserDao(this);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        tilPassword = findViewById(R.id.til_password);
        cbRemember = findViewById(R.id.cb_remember);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        ivTogglePwd = findViewById(R.id.iv_toggle_pwd);

        // 恢复保存的密码
        restoreCredentials();

        // 密码可见切换
        ivTogglePwd.setOnClickListener(v -> {
            pwdVisible = !pwdVisible;
            if (pwdVisible) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                ivTogglePwd.setImageResource(android.R.drawable.ic_lock_silent_mode);
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                ivTogglePwd.setImageResource(android.R.drawable.ic_lock_lock);
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // 登录
        btnLogin.setOnClickListener(v -> login());

        // 注册
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("请输入用户名");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("请输入密码");
            return;
        }

        int userId = userDao.login(username, password);
        if (userId != -1) {
            // 记住密码
            if (cbRemember.isChecked()) {
                PreferenceUtil.saveCredentials(this, username, password);
                PreferenceUtil.saveRememberState(this, true);
            } else {
                PreferenceUtil.clearCredentials(this);
            }
            PreferenceUtil.saveUserId(this, userId);

            Toast.makeText(this, "登录成功，欢迎回来！", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }
    }

    private void restoreCredentials() {
        if (PreferenceUtil.loadRememberState(this)) {
            etUsername.setText(PreferenceUtil.loadUsername(this));
            etPassword.setText(PreferenceUtil.loadPassword(this));
            cbRemember.setChecked(true);
        }
    }
}
